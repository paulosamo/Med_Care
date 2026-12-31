package com.paulosa.medcare.notifications

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.paulosa.medcare.data.model.ReminderSpec

class ReminderStore(
    context: Context,
    private val gson: Gson = Gson()
) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(reminders: List<ReminderSpec>) {
        prefs.edit().putString(KEY, gson.toJson(reminders)).apply()
    }

    fun load(): List<ReminderSpec> {
        val json = prefs.getString(KEY, null) ?: return emptyList()
        val type = object : TypeToken<List<ReminderSpec>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun clear() {
        prefs.edit().remove(KEY).apply()
    }

    companion object {
        const val PREFS = "medcare_reminders"
        private const val KEY = "scheduled"
    }
}
