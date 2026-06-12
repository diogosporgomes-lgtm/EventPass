package com.ipg.eventpass.data

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class EventDao(private val prefs: SharedPreferences, private val gson: Gson) {

    private val _events = MutableStateFlow<List<Event>>(loadEvents())

    private fun loadEvents(): List<Event> {
        val json = prefs.getString("events", null) ?: return emptyList()
        val type = object : TypeToken<List<Event>>() {}.type
        return gson.fromJson(json, type)
    }

    private fun saveEvents(events: List<Event>) {
        prefs.edit().putString("events", gson.toJson(events)).apply()
        _events.value = events
    }

    fun getAllEvents(): Flow<List<Event>> = _events.asStateFlow()

    suspend fun insertEvent(event: Event) {
        val current = _events.value.toMutableList()
        val newId = if (current.isEmpty()) 1 else current.maxOf { it.id } + 1
        current.add(event.copy(id = newId))
        saveEvents(current)
    }
}