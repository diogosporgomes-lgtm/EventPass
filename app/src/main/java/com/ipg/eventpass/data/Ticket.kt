package com.ipg.eventpass.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tickets")
data class Ticket(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val eventId: Int,
    val eventTitle: String,
    val eventDate: String,
    val eventLocation: String,
    val holderName: String,
    val holderEmail: String,
    val quantity: Int,
    val qrCode: String,
    val purchaseDate: String
)