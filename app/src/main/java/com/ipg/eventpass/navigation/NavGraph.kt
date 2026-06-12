package com.ipg.eventpass.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ipg.eventpass.data.AppDatabase
import com.ipg.eventpass.ui.EventListScreen
import com.ipg.eventpass.ui.EventDetailScreen
import com.ipg.eventpass.ui.PurchaseScreen
import com.ipg.eventpass.ui.MyTicketsScreen
import com.ipg.eventpass.ui.TicketScreen

sealed class Screen(val route: String) {
    object EventList : Screen("event_list")
    object EventDetail : Screen("event_detail/{eventId}") {
        fun createRoute(eventId: Int) = "event_detail/$eventId"
    }
    object Purchase : Screen("purchase/{eventId}") {
        fun createRoute(eventId: Int) = "purchase/$eventId"
    }
    object MyTickets : Screen("my_tickets")
    object TicketDetail : Screen("ticket/{ticketId}") {
        fun createRoute(ticketId: Int) = "ticket/$ticketId"
    }
}

@Composable
fun NavGraph(navController: NavHostController, db: AppDatabase) {
    NavHost(navController = navController, startDestination = Screen.EventList.route) {
        composable(Screen.EventList.route) {
            EventListScreen(navController = navController, db = db)
        }
        composable(Screen.EventDetail.route) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId")?.toIntOrNull() ?: return@composable
            EventDetailScreen(navController = navController, db = db, eventId = eventId)
        }
        composable(Screen.Purchase.route) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId")?.toIntOrNull() ?: return@composable
            PurchaseScreen(navController = navController, db = db, eventId = eventId)
        }
        composable(Screen.MyTickets.route) {
            MyTicketsScreen(navController = navController, db = db)
        }
        composable(Screen.TicketDetail.route) { backStackEntry ->
            val ticketId = backStackEntry.arguments?.getString("ticketId")?.toIntOrNull() ?: return@composable
            TicketScreen(navController = navController, db = db, ticketId = ticketId)
        }
    }
}