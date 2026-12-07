package com.example.todowidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews

class TodoWidgetProvider : AppWidgetProvider() {

    const val ACTION_TOGGLE = "com.example.todowidget.action.TOGGLE"
    const val ACTION_REFRESH = "com.example.todowidget.action.REFRESH"
    const val EXTRA_POSITION = "position"

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        TodoRepository.init(context)
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        when (action) {
            ACTION_TOGGLE -> {
                TodoRepository.init(context)
                val position = intent.getIntExtra(EXTRA_POSITION, -1)
                if (position >= 0) {
                    TodoRepository.toggle(position)
                    notifyWidgets(context)
                }
            }
            ACTION_REFRESH -> {
                TodoRepository.init(context)
                notifyWidgets(context)
            }
        }
    }

    fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_layout).apply {
            val addIntent = Intent(context, AddTaskActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            setOnClickPendingIntent(R.id.add_button, activityPendingIntent(context, 0, addIntent))

            val serviceIntent = Intent(context, TodoWidgetRemoteViewsService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                data = android.net.Uri.parse("todo-widget://$appWidgetId")
            }
            setRemoteAdapter(R.id.list, serviceIntent)
        }
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    fun notifyWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, TodoWidgetProvider::class.java)
        val ids = manager.getAppWidgetIds(component)
        if (ids.isNotEmpty()) {
            manager.notifyAppWidgetViewDataChanged(ids, R.id.list)
        }
    }

    private fun pendingIntent(
        context: Context,
        requestCode: Int,
        intent: Intent
    ): android.app.PendingIntent {
        val flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT or
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                android.app.PendingIntent.FLAG_IMMUTABLE
            else 0)
        return android.app.PendingIntent.getBroadcast(
            context, requestCode, intent, flags
        )
    }

    private fun activityPendingIntent(
        context: Context,
        requestCode: Int,
        intent: Intent
    ): android.app.PendingIntent {
        val flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT or
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                android.app.PendingIntent.FLAG_IMMUTABLE
            else 0)
        return android.app.PendingIntent.getActivity(
            context, requestCode, intent, flags
        )
    }
}
