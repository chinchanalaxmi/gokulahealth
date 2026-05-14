package com.example.gokulahealth.uiscreens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gokulahealth.data.Cattle

// 1. HOME SCREEN - Digital Health Card [cite: 25]
@Composable
fun HomeScreen(
    cattleList: List<Cattle>,
    onNavigate: (String, Int) -> Unit,
    onViewHistory: Function<Unit>,
    onNavigateToVaccine: Function<Unit>
) {
    Scaffold(
        topBar = {
            // Requirement: Title should reflect the project name [cite: 25]
            Text("Gokula Health 🐄", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.headlineSmall)
        },
        floatingActionButton = {
            // Requirement: Register cattle with Ear Tag [cite: 25]
            Button(onClick = { onNavigate("AddCattle", 0) }) { Text("Register Cattle") }
        }
    ) { padding ->
        if (cattleList.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No cattle registered yet.")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(cattleList) { cattle ->
                    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // FIXED: Changed earTagId to earTag
                            Text("${cattle.name} (Tag: ${cattle.earTag})", style = MaterialTheme.typography.titleLarge)

                            Row {
                                // Requirement: UI must use icons like Milk and Syringe
                                TextButton(onClick = { onNavigate("MilkEntry", cattle.id) }) { Text("Milk 🥛") }
                                TextButton(onClick = { onNavigate("Vaccine", cattle.id) }) { Text("Vaccine 💉") }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 2. MILK ENTRY SCREEN - Milk Diary [cite: 25]
@Composable
fun MilkEntryScreen(cattleId: Int, onSave: (Int, Float, Float) -> Unit) {
    var morning by remember { mutableStateOf("") }
    var evening by remember { mutableStateOf("") }
    Column(Modifier.padding(16.dp)) {
        Text("Daily Milk Yield 🥛", style = MaterialTheme.typography.headlineMedium)
        // Requirement: Daily entry of morning/evening milk [cite: 25, 11]
        OutlinedTextField(value = morning, onValueChange = { morning = it }, label = { Text("Morning (Liters)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = evening, onValueChange = { evening = it }, label = { Text("Evening (Liters)") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { onSave(cattleId, morning.toFloatOrNull() ?: 0f, evening.toFloatOrNull() ?: 0f) },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Save Daily Record")
        }
    }
}

// 3. VACCINATION SCREEN - Vaccination Alert [cite: 25]
@Composable
fun VaccinationScreen(cattleId: Int, onSave: (Int, String, String) -> Unit) {
    var vaxName by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("2026-05-11") }
    Column(Modifier.padding(16.dp)) {
        Text("Health Records 💉", style = MaterialTheme.typography.headlineMedium)
        // Requirement: Tracking vaccination schedules for FMD etc. [cite: 25]
        OutlinedTextField(value = vaxName, onValueChange = { vaxName = it }, label = { Text("Vaccine Name (e.g. FMD)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { onSave(cattleId, vaxName, date) },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Add Record")
        }
    }
}