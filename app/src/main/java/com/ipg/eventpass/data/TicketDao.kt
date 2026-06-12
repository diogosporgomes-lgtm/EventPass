package com.ipg.eventpass.data

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TicketDao(private val prefs: SharedPreferences, private val gson: Gson) {

    private val _tickets = MutableStateFlow<List<Ticket>>(loadTickets())

    private fun loadTickets(): List<Ticket> {
        val json = prefs.getString("tickets", null) ?: return emptyList()
        val type = object : TypeToken<List<Ticket>>() {}.type
        return gson.fromJson(json, type)
    }

    private fun saveTickets(tickets: List<Ticket>) {
        prefs.edit().putString("tickets", gson.toJson(tickets)).apply()
        _tickets.value = tickets
    }

    fun getAllTickets(): Flow<List<Ticket>> = _tickets.asStateFlow()

    suspend fun insertTicket(ticket: Ticket) {
        val current = _tickets.value.toMutableList()
        val newId = if (current.isEmpty()) 1 else current.maxOf { it.id } + 1
        current.add(ticket.copy(id = newId))
        saveTickets(current)
    }
}