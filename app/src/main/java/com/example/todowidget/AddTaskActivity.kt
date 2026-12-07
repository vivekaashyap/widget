package com.example.todowidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText

class AddTaskActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TodoRepository.init(this)
        setContentView(R.layout.activity_add_task)

        val input = findViewById<EditText>(R.id.task_input)
        val addButton = findViewById<Button>(R.id.add_button)

        addButton.setOnClickListener {
            val name = input.text.toString().trim()
            if (name.isNotEmpty()) {
                TodoRepository.add(name)
                refreshWidgets()
            }
            finish()
        }
    }

    private fun refreshWidgets() {
        val manager = AppWidgetManager.getInstance(this)
        val component = ComponentName(this, TodoWidgetProvider::class.java)
        val ids = manager.getAppWidgetIds(component)
        if (ids.isNotEmpty()) {
            manager.notifyAppWidgetViewDataChanged(ids, R.id.list)
        }
    }
}
