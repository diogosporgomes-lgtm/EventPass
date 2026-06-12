package com.ipg.eventpass.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.ipg.eventpass.data.AppDatabase
import com.ipg.eventpass.data.Event
import com.ipg.eventpass.navigation.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(navController: NavHostController, db: AppDatabase) {
    val eventsFlow = db.eventDao().getAllEvents()
    val events by eventsFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (events.isEmpty()) {
            scope.launch {
                db.eventDao().insertEvent(Event(title = "Concerto de Verão", description = "O melhor concerto do ano com bandas ao vivo.", date = "20 Jul 2025", location = "Praça Central, Porto", price = 15.0, availableTickets = 100))
                db.eventDao().insertEvent(Event(title = "Festival de Cinema", description = "Sessões de cinema ao ar livre durante 3 dias.", date = "5 Ago 2025", location = "Parque da Cidade, Lisboa", price = 8.0, availableTickets = 200))
                db.eventDao().insertEvent(Event(title = "Feira Medieval", description = "Mercado temático com animação e gastronomia.", date = "12 Set 2025", location = "Castelo de Guimarães", price = 5.0, availableTickets = 500))
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EventPass", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.MyTickets.route) }) {
                        Icon(Icons.Default.ConfirmationNumber, contentDescription = "Os meus bilhetes")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(contentPadding = padding, modifier = Modifier.fillMaxSize()) {
            items(events) { event ->
                EventCard(event = event, onClick = {
                    navController.navigate(Screen.EventDetail.createRoute(event.id))
                })
            }
        }
    }
}

@Composable
fun EventCard(event: Event, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = event.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = event.date, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Text(text = event.location, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "€%.2f".format(event.price), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}