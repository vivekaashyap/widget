package com.example.todowidget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import android.widget.RemoteViewsService.RemoteViewsFactory

class TodoWidgetRemoteViewsFactory(
    private val context: Context,
    intent: Intent
) : RemoteViewsFactory {

    private var tasks = emptyList<Task>()

    override fun onCreate() {}
    override fun onDestroy() {}
    override fun getViewTypeCount(): Int = 1
    override fun getItemViewType(position: Int): Int = 0
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = true

    override fun onDataSetChanged() {
        TodoRepository.init(context)
        tasks = TodoRepository.getTasks()
    }

    override fun getCount(): Int = tasks.size

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewAt(position: Int): RemoteViews {
        val task = tasks[position]
        val views = RemoteViews(context.packageName, R.layout.widget_row).apply {
            setTextViewText(R.id.task_text, task.name)
            if (task.completed) {
                setTextViewText(R.id.checkpoint, "\u2705")
                setTextColor(R.id.task_text, 0xFF9FB3C8)
            } else {
                setTextViewText(R.id.checkpoint, "\u2B1C")
                setTextColor(R.id.task_text, 0xFFFFFFFF)
            }

            val toggleIntent = Intent().apply {
                action = TodoWidgetProvider.ACTION_TOGGLE
                putExtra(TodoWidgetProvider.EXTRA_POSITION, position)
                data = android.net.Uri.parse("todo-widget://toggle/$position")
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                    PendingIntent.FLAG_IMMUTABLE
                else 0)
            val pending = PendingIntent.getBroadcast(
                context, position, toggleIntent, flags
            )
            setOnClickFillInIntent(R.id.checkpoint, pending)
        }
        return views
    }
}
