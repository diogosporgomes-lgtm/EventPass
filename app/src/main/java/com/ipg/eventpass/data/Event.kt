package com.ipg.eventpass.data

data class Event(
    val id: Int = 0,
    val title: String,
    val description: String,
    val date: String,
    val location: String,
    val price: Double,
    val availableTickets: Int,
    val imageUrl: String = ""
)