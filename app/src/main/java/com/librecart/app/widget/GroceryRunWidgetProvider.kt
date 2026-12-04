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
import com.librecart.app.data.repository.EnrichedCartItem
import com.librecart.app.data.repository.GroceryRunAnalyzer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class GroceryRunWidgetProvider : AppWidgetProvider() {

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

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE_CART_CHECKED) {
            val cartId = intent.getLongExtra(EXTRA_CART_ID, -1L)
            if (cartId <= 0L) return
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val app = context.applicationContext as LibreCartApplication
                    app.repository.toggleCartCheckedById(cartId)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_CART_CHECKED = "com.librecart.app.widget.ACTION_TOGGLE_CART_CHECKED"
        const val EXTRA_CART_ID = "com.librecart.app.widget.EXTRA_CART_ID"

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
            val cart = app.repository.getEnrichedCartSnapshot()
            val remaining = cart.count { !it.cart.isChecked }
            val summaries = GroceryRunAnalyzer.summarizeStores(cart).filter { it.remainingCount > 0 }

            val subtitle = when {
                cart.isEmpty() -> "Tap Pick to create a Grocery Run"
                remaining == 0 -> "All ${cart.size} items grabbed!"
                summaries.isNotEmpty() -> summaries.joinToString(" • ") {
                    "${it.displayName} (${it.remainingCount})"
                }
                else -> "$remaining left to grab"
            }

            for (widgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_grocery_run)
                views.setTextViewText(
                    R.id.widget_run_title,
                    if (remaining > 0) "Grocery Run ($remaining left)" else "Grocery Run"
                )
                views.setTextViewText(R.id.widget_run_subtitle, subtitle)

                val serviceIntent = Intent(context, GroceryRunWidgetService::class.java).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    data = Uri.parse("librecart://run_widget/$widgetId")
                }
                @Suppress("DEPRECATION")
                views.setRemoteAdapter(R.id.widget_run_listview, serviceIntent)
                views.setEmptyView(R.id.widget_run_listview, R.id.widget_run_empty)

                // Tap row -> check off item right from the home screen!
                val rowTemplateIntent = Intent(context, GroceryRunWidgetProvider::class.java).apply {
                    action = ACTION_TOGGLE_CART_CHECKED
                }
                val rowTemplatePending = PendingIntent.getBroadcast(
                    context,
                    4000 + widgetId,
                    rowTemplateIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                )
                views.setPendingIntentTemplate(R.id.widget_run_listview, rowTemplatePending)

                // Header taps
                views.setOnClickPendingIntent(
                    R.id.widget_run_title_area,
                    WidgetIntents.launchActivityPendingIntent(
                        context, 4100 + widgetId, WidgetIntents.ACTION_OPEN_RUN
                    )
                )
                views.setOnClickPendingIntent(
                    R.id.widget_run_logo,
                    WidgetIntents.launchActivityPendingIntent(
                        context, 4150 + widgetId, WidgetIntents.ACTION_OPEN_RUN
                    )
                )
                views.setOnClickPendingIntent(
                    R.id.widget_run_pick,
                    WidgetIntents.launchActivityPendingIntent(
                        context, 4200 + widgetId, WidgetIntents.ACTION_CREATE_RUN
                    )
                )
                views.setOnClickPendingIntent(
                    R.id.widget_run_add_new,
                    WidgetIntents.launchActivityPendingIntent(
                        context, 4300 + widgetId, WidgetIntents.ACTION_NEW_ITEM
                    )
                )

                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}

class GroceryRunWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return GroceryRunRemoteViewsFactory(applicationContext)
    }
}

private class GroceryRunRemoteViewsFactory(
    private val context: Context
) : RemoteViewsService.RemoteViewsFactory {

    private var items: List<EnrichedCartItem> = emptyList()

    override fun onCreate() {}

    override fun onDataSetChanged() {
        items = runBlocking(Dispatchers.IO) {
            val app = context.applicationContext as LibreCartApplication
            app.repository.getEnrichedCartSnapshot()
                .filter { !it.cart.isChecked }
                .sortedWith(
                    compareBy<EnrichedCartItem>(
                        { it.effectiveStore == null },
                        { it.effectiveStore?.sortOrder ?: Int.MAX_VALUE },
                        { it.effectiveStore?.name?.lowercase() ?: "zzz" },
                        { it.category?.sortOrder ?: Int.MAX_VALUE },
                        { it.item.name.lowercase() }
                    )
                )
        }
    }

    override fun onDestroy() {
        items = emptyList()
    }

    override fun getCount(): Int = items.size

    override fun getViewAt(position: Int): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_grocery_run_row)
        val entry = items.getOrNull(position) ?: return views

        views.setTextViewText(R.id.widget_run_row_check, if (entry.cart.isChecked) "☑" else "☐")
        views.setTextViewText(R.id.widget_run_row_name, entry.item.name)

        val meta = listOfNotNull(
            entry.effectiveStore?.name ?: "Any Store",
            entry.category?.name
        ).joinToString(" • ")
        views.setTextViewText(R.id.widget_run_row_meta, meta)

        val qty = if (entry.cart.unit.isNotBlank()) "${entry.cart.quantity} ${entry.cart.unit}" else "×${entry.cart.quantity}"
        views.setTextViewText(R.id.widget_run_row_qty, qty)

        val fillInIntent = Intent().apply {
            putExtra(GroceryRunWidgetProvider.EXTRA_CART_ID, entry.cart.id)
        }
        views.setOnClickFillInIntent(R.id.widget_run_row_root, fillInIntent)
        return views
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = items.getOrNull(position)?.cart?.id ?: position.toLong()
    override fun hasStableIds(): Boolean = true
}
