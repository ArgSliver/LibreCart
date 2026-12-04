package com.librecart.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.librecart.app.MainActivity
import com.librecart.app.R

object WidgetIntents {
    const val EXTRA_WIDGET_ACTION = "com.librecart.app.EXTRA_WIDGET_ACTION"
    const val EXTRA_LIST_ID = "com.librecart.app.EXTRA_LIST_ID"

    const val ACTION_NEW_ITEM = "new_item"
    const val ACTION_OPEN_LIST = "open_list"
    const val ACTION_OPEN_RUN = "open_run"
    const val ACTION_CREATE_RUN = "create_run"
    const val ACTION_OPEN_ALL_ITEMS = "open_all_items"

    fun launchActivityIntent(
        context: Context,
        action: String,
        listId: Long? = null
    ): Intent {
        return Intent(context, MainActivity::class.java).apply {
            this.action = "com.librecart.app.WIDGET_${action.uppercase()}"
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_WIDGET_ACTION, action)
            if (listId != null && listId > 0L) {
                putExtra(EXTRA_LIST_ID, listId)
            }
        }
    }

    fun launchActivityPendingIntent(
        context: Context,
        requestCode: Int,
        action: String,
        listId: Long? = null
    ): PendingIntent {
        val intent = launchActivityIntent(context, action, listId)
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

object LibreCartWidgetUpdater {
    fun refreshAll(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)

        // 1. Quick Add Item widget
        val quickAddIds = manager.getAppWidgetIds(
            ComponentName(appContext, QuickAddItemWidgetProvider::class.java)
        )
        if (quickAddIds.isNotEmpty()) {
            QuickAddItemWidgetProvider.updateWidgets(appContext, manager, quickAddIds)
        }

        // 2. Quick Actions & Run Launcher widget
        val quickActionsIds = manager.getAppWidgetIds(
            ComponentName(appContext, QuickActionsWidgetProvider::class.java)
        )
        if (quickActionsIds.isNotEmpty()) {
            QuickActionsWidgetProvider.updateWidgetsAsync(appContext, manager, quickActionsIds)
        }

        // 3. Grocery List widget
        val listIds = manager.getAppWidgetIds(
            ComponentName(appContext, GroceryListWidgetProvider::class.java)
        )
        if (listIds.isNotEmpty()) {
            manager.notifyAppWidgetViewDataChanged(listIds, R.id.widget_list_listview)
            GroceryListWidgetProvider.updateWidgetsAsync(appContext, manager, listIds)
        }

        // 4. Grocery Run (Cart) widget
        val runIds = manager.getAppWidgetIds(
            ComponentName(appContext, GroceryRunWidgetProvider::class.java)
        )
        if (runIds.isNotEmpty()) {
            manager.notifyAppWidgetViewDataChanged(runIds, R.id.widget_run_listview)
            GroceryRunWidgetProvider.updateWidgetsAsync(appContext, manager, runIds)
        }
    }
}
