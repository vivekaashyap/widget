package com.example.todowidget

import android.content.Context
import android.content.SharedPreferences

object TodoRepository {
    private const val PREFS = "todo_prefs"
    private const val KEY_TASKS = "tasks"
    private const val SEP_REC = ";;"
    private const val SEP_FIELD = "|"

    private val DEFAULT_TASKS = listOf("Cyber", "DSA", "Fullstack", "GitHub")

    private lateinit var context: Context

    fun init(c: Context) {
        context = c.applicationContext
    }

    private fun prefs(): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getTasks(): List<Task> {
        val raw = prefs().getString(KEY_TASKS, "") ?: ""
        if (raw.isBlank()) {
            val defaults = DEFAULT_TASKS.map { Task(it, false) }
            saveTasks(defaults)
            return defaults
        }
        return raw.split(SEP_REC)
            .filter { it.isNotBlank() }
            .map { part ->
                val pair = part.split(SEP_FIELD)
                Task(pair[0], pair.size > 1 && pair[1] == "true")
            }
    }

    fun saveTasks(tasks: List<Task>) {
        val raw = tasks.joinToString(SEP_REC) {
            "${it.name}${SEP_FIELD}${if (it.completed) "true" else "false"}"
        }
        prefs().edit().putString(KEY_TASKS, raw).apply()
    }

    fun add(name: String) {
        val tasks = getTasks().toMutableList()
        tasks.add(0, Task(name, false))
        saveTasks(tasks)
    }

    fun toggle(position: Int) {
        val tasks = getTasks().toMutableList()
        if (position in tasks.indices) {
            val current = tasks[position]
            tasks[position] = current.copy(completed = !current.completed)
            saveTasks(tasks)
        }
    }
}
