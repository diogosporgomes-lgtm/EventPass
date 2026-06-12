package com.ipg.eventpass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.ipg.eventpass.data.AppDatabase
import com.ipg.eventpass.navigation.NavGraph
import com.ipg.eventpass.ui.theme.EventPassTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = AppDatabase.getDatabase(this)
        setContent {
            EventPassTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController, db = db)
            }
        }
    }
}