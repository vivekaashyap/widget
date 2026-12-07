package com.example.todowidget

import android.content.Intent
import android.widget.RemoteViewsService

class TodoWidgetRemoteViewsService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return TodoWidgetRemoteViewsFactory(applicationContext, intent)
    }
}
