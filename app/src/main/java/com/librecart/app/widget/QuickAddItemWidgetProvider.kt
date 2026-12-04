package com.librecart.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.librecart.app.R

class QuickAddItemWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    companion object {
        fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            for (widgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_quick_add_item)
                views.setOnClickPendingIntent(
                    R.id.widget_quick_add_root,
                    WidgetIntents.launchActivityPendingIntent(
                        context = context,
                        requestCode = 1000 + widgetId,
                        action = WidgetIntents.ACTION_NEW_ITEM
                    )
                )
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
