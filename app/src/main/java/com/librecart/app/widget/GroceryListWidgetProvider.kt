package com.librecart.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.librecart.app.LibreCartApplication
import com.librecart.app.R
import com.librecart.app.data.repository.EnrichedGroceryItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class GroceryListWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgetsNow(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        for (id in appWidgetIds) {
            prefs.remove(keyForWidget(id))
        }
        prefs.apply()
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        when (action) {
            ACTION_PREV_LIST, ACTION_NEXT_LIST -> {
                val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val app = context.applicationContext as LibreCartApplication
                        val lists = app.repository.getAllListsSnapshot()
                        if (lists.isNotEmpty()) {
                            val currentId = getSelectedListId(context, widgetId)
                            val currentIdx = lists.indexOfFirst { it.id == currentId }.coerceAtLeast(0)
                            val delta = if (action == ACTION_NEXT_LIST) 1 else -1
                            val nextIdx = (currentIdx + delta + lists.size) % lists.size
                            setSelectedListId(context, widgetId, lists[nextIdx].id)
                            val manager = AppWidgetManager.getInstance(context)
                            manager.notifyAppWidgetViewDataChanged(intArrayOf(widgetId), R.id.widget_list_listview)
                            updateWidgetsNow(context, manager, intArrayOf(widgetId))
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            ACTION_TOGGLE_ITEM_IN_RUN -> {
                val itemId = intent.getLongExtra(EXTRA_ITEM_ID, -1L)
                if (itemId <= 0L) return
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val app = context.applicationContext as LibreCartApplication
                        app.repository.toggleItemInCartById(itemId)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "librecart_list_widget_prefs"
        private const val ACTION_PREV_LIST = "com.librecart.app.widget.ACTION_PREV_LIST"
        private const val ACTION_NEXT_LIST = "com.librecart.app.widget.ACTION_NEXT_LIST"
        const val ACTION_TOGGLE_ITEM_IN_RUN = "com.librecart.app.widget.ACTION_TOGGLE_ITEM_IN_RUN"
        const val EXTRA_ITEM_ID = "com.librecart.app.widget.EXTRA_ITEM_ID"

        private fun keyForWidget(widgetId: Int) = "selected_list_$widgetId"

        fun getSelectedListId(context: Context, widgetId: Int): Long {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getLong(keyForWidget(widgetId), -1L)
        }

        private fun setSelectedListId(context: Context, widgetId: Int, listId: Long) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(keyForWidget(widgetId), listId)
                .apply()
        }

        fun updateWidgetsAsync(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            CoroutineScope(Dispatchers.IO).launch {
                updateWidgetsNow(context, appWidgetManager, appWidgetIds)
            }
        }

        private suspend fun updateWidgetsNow(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val app = context.applicationContext as LibreCartApplication
            app.repository.ensureSeeded()
            val lists = app.repository.getAllListsSnapshot()
            val allItems = app.repository.getEnrichedItemsSnapshot()

            for (widgetId in appWidgetIds) {
                val savedId = getSelectedListId(context, widgetId)
                val activeList = lists.firstOrNull { it.id == savedId } ?: lists.firstOrNull()
                if (activeList != null && activeList.id != savedId) {
                    setSelectedListId(context, widgetId, activeList.id)
                }

                val listItemCount = if (activeList != null) {
                    allItems.count { it.item.listId == activeList.id }
                } else {
                    0
                }

                val views = RemoteViews(context.packageName, R.layout.widget_grocery_list)
                views.setTextViewText(R.id.widget_list_title, activeList?.name ?: "LibreCart Lists")
                views.setTextViewText(
                    R.id.widget_list_subtitle,
                    "$listItemCount ${if (listItemCount == 1) "item" else "items"} • Tap item for Run"
                )

                // Wire RemoteViewsService for the scrollable ListView
                val serviceIntent = Intent(context, GroceryListWidgetService::class.java).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    putExtra(WidgetIntents.EXTRA_LIST_ID, activeList?.id ?: -1L)
                    data = Uri.parse("librecart://list_widget/$widgetId/${activeList?.id ?: -1L}")
                }
                @Suppress("DEPRECATION")
                views.setRemoteAdapter(R.id.widget_list_listview, serviceIntent)
                views.setEmptyView(R.id.widget_list_listview, R.id.widget_list_empty)

                // Tap row -> toggle item in Grocery Run
                val rowTemplateIntent = Intent(context, GroceryListWidgetProvider::class.java).apply {
                    action = ACTION_TOGGLE_ITEM_IN_RUN
                }
                val rowTemplatePending = PendingIntent.getBroadcast(
                    context,
                    3000 + widgetId,
                    rowTemplateIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                )
                views.setPendingIntentTemplate(R.id.widget_list_listview, rowTemplatePending)

                // Header taps
                views.setOnClickPendingIntent(
                    R.id.widget_list_title_area,
                    WidgetIntents.launchActivityPendingIntent(
                        context, 3100 + widgetId, WidgetIntents.ACTION_OPEN_LIST, activeList?.id
                    )
                )
                views.setOnClickPendingIntent(
                    R.id.widget_list_logo,
                    WidgetIntents.launchActivityPendingIntent(
                        context, 3150 + widgetId, WidgetIntents.ACTION_OPEN_LIST, activeList?.id
                    )
                )
                views.setOnClickPendingIntent(
                    R.id.widget_list_add,
                    WidgetIntents.launchActivityPendingIntent(
                        context, 3200 + widgetId, WidgetIntents.ACTION_NEW_ITEM, activeList?.id
                    )
                )

                // Prev / Next list switcher
                val prevIntent = Intent(context, GroceryListWidgetProvider::class.java).apply {
                    action = ACTION_PREV_LIST
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                }
                views.setOnClickPendingIntent(
                    R.id.widget_list_prev,
                    PendingIntent.getBroadcast(
                        context,
                        3300 + widgetId,
                        prevIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )

                val nextIntent = Intent(context, GroceryListWidgetProvider::class.java).apply {
                    action = ACTION_NEXT_LIST
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                }
                views.setOnClickPendingIntent(
                    R.id.widget_list_next,
                    PendingIntent.getBroadcast(
                        context,
                        3400 + widgetId,
                        nextIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )

                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}

class GroceryListWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        return GroceryListRemoteViewsFactory(applicationContext, widgetId)
    }
}

private class GroceryListRemoteViewsFactory(
    private val context: Context,
    private val widgetId: Int
) : RemoteViewsService.RemoteViewsFactory {

    private var items: List<EnrichedGroceryItem> = emptyList()

    override fun onCreate() {}

    override fun onDataSetChanged() {
        items = runBlocking(Dispatchers.IO) {
            val app = context.applicationContext as LibreCartApplication
            val lists = app.repository.getAllListsSnapshot()
            val savedId = GroceryListWidgetProvider.getSelectedListId(context, widgetId)
            val activeList = lists.firstOrNull { it.id == savedId } ?: lists.firstOrNull()
            if (activeList == null) {
                emptyList()
            } else {
                app.repository.getEnrichedItemsSnapshot()
                    .filter { it.item.listId == activeList.id }
                    .sortedBy { it.item.name.lowercase() }
            }
        }
    }

    override fun onDestroy() {
        items = emptyList()
    }

    override fun getCount(): Int = items.size

    override fun getViewAt(position: Int): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_grocery_list_row)
        val entry = items.getOrNull(position) ?: return views
        val item = entry.item

        val qtyPrefix = if (item.defaultQuantity > 1 || item.unit.isNotBlank()) {
            val unitPart = if (item.unit.isNotBlank()) " ${item.unit}" else ""
            " (${item.defaultQuantity}$unitPart)"
        } else {
            ""
        }
        views.setTextViewText(R.id.widget_list_row_name, "${item.name}$qtyPrefix")

        val meta = listOfNotNull(
            entry.store?.name,
            entry.category?.name,
            item.brandOrNote.takeIf { it.isNotBlank() }
        ).joinToString(" • ")
        views.setTextViewText(R.id.widget_list_row_meta, meta.ifBlank { "Any Store" })
        views.setTextViewText(R.id.widget_list_row_badge, if (entry.isInCart) "✓ In Run" else "+ Run")

        val fillInIntent = Intent().apply {
            putExtra(GroceryListWidgetProvider.EXTRA_ITEM_ID, item.id)
        }
        views.setOnClickFillInIntent(R.id.widget_list_row_root, fillInIntent)
        return views
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = items.getOrNull(position)?.item?.id ?: position.toLong()
    override fun hasStableIds(): Boolean = true
}
