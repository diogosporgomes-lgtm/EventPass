package com.ipg.eventpass.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.ipg.eventpass.data.AppDatabase
import com.ipg.eventpass.data.Ticket
import com.ipg.eventpass.navigation.Screen
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseScreen(navController: NavHostController, db: AppDatabase, eventId: Int) {
    val events by db.eventDao().getAllEvents().collectAsState(initial = emptyList())
    val event = events.find { it.id == eventId } ?: return
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var nameError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Comprar Bilhete") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(text = event.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(text = "${event.date} • ${event.location}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = false },
                label = { Text("Nome completo") },
                isError = nameError,
                modifier = Modifier.fillMaxWidth()
            )
            if (nameError) Text("Nome obrigatório", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; emailError = false },
                label = { Text("Email") },
                isError = emailError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            if (emailError) Text("Email inválido", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = quantity,
                onValueChange = { if (it.toIntOrNull() != null && it.toInt() in 1..10) quantity = it },
                label = { Text("Quantidade (máx. 10)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            val qty = quantity.toIntOrNull() ?: 1
            Text(text = "Total: €%.2f".format(event.price * qty), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    nameError = name.isBlank()
                    emailError = !email.contains("@")
                    if (!nameError && !emailError) {
                        scope.launch {
                            val qrData = "EventPass|${event.id}|${event.title}|${name}|${email}|${qty}|${System.currentTimeMillis()}"
                            val ticket = Ticket(
                                eventId = event.id,
                                eventTitle = event.title,
                                eventDate = event.date,
                                eventLocation = event.location,
                                holderName = name,
                                holderEmail = email,
                                quantity = qty,
                                qrCode = qrData,
                                purchaseDate = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                            )
                            db.ticketDao().insertTicket(ticket)
                            navController.navigate(Screen.MyTickets.route) {
                                popUpTo(Screen.EventList.route)
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Confirmar Compra")
            }
        }
    }
}