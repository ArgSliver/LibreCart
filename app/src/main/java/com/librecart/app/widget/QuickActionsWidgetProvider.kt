package com.librecart.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.librecart.app.LibreCartApplication
import com.librecart.app.R
import com.librecart.app.data.repository.GroceryRunAnalyzer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class QuickActionsWidgetProvider : AppWidgetProvider() {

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

    companion object {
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

            val statusText = when {
                cart.isEmpty() -> "No active run"
                remaining == 0 -> "Run complete!"
                summaries.isNotEmpty() -> {
                    val storesStr = summaries.take(2).joinToString(", ") { it.displayName }
                    val more = if (summaries.size > 2) " +${summaries.size - 2}" else ""
                    "$remaining left • $storesStr$more"
                }
                else -> "$remaining left in run"
            }

            for (widgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_quick_actions)
                views.setTextViewText(R.id.widget_qa_status, statusText)
                views.setTextViewText(
                    R.id.widget_qa_create_run,
                    if (cart.isEmpty()) "Start Run" else "Run ($remaining)"
                )

                views.setOnClickPendingIntent(
                    R.id.widget_qa_header,
                    WidgetIntents.launchActivityPendingIntent(
                        context, 2000 + widgetId, WidgetIntents.ACTION_OPEN_RUN
                    )
                )
                views.setOnClickPendingIntent(
                    R.id.widget_qa_new_item,
                    WidgetIntents.launchActivityPendingIntent(
                        context, 2100 + widgetId, WidgetIntents.ACTION_NEW_ITEM
                    )
                )
                views.setOnClickPendingIntent(
                    R.id.widget_qa_create_run,
                    WidgetIntents.launchActivityPendingIntent(
                        context,
                        2200 + widgetId,
                        if (cart.isEmpty()) WidgetIntents.ACTION_CREATE_RUN else WidgetIntents.ACTION_OPEN_RUN
                    )
                )
                views.setOnClickPendingIntent(
                    R.id.widget_qa_lists,
                    WidgetIntents.launchActivityPendingIntent(
                        context, 2300 + widgetId, WidgetIntents.ACTION_OPEN_LIST
                    )
                )
                views.setOnClickPendingIntent(
                    R.id.widget_qa_all_items,
                    WidgetIntents.launchActivityPendingIntent(
                        context, 2400 + widgetId, WidgetIntents.ACTION_OPEN_ALL_ITEMS
                    )
                )
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
