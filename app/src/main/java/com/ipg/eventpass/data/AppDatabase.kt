package com.ipg.eventpass.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AppDatabase private constructor(context: Context) {
    private val prefs = context.getSharedPreferences("eventpass_db", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun eventDao() = EventDao(prefs, gson)
    fun ticketDao() = TicketDao(prefs, gson)

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                AppDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}