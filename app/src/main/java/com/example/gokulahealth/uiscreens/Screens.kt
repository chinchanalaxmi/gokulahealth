package com.example.gokulahealth.uiscreens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.rememberAsyncImagePainter
import com.example.gokulahealth.data.*
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.components.XAxis

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    cattleList: List<Cattle>,
    onNavigateToAdd: () -> Unit,
    onNavigateToMilk: (Int) -> Unit,
    onNavigateToVaccine: (Int) -> Unit,
    onViewHistory: (Int) -> Unit,
    onDeleteCattle: (Cattle) -> Unit
) {
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Gokula Health 🐄") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd, containerColor = Color(0xFFF3EFFF)) {
                Icon(Icons.Default.Add, null)
            }
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize()) {
            items(cattleList) { cattle ->
                Card(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F8FF)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = rememberAsyncImagePainter(cattle.imageUri),
                                contentDescription = null,
                                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(Modifier.padding(start = 16.dp).weight(1f)) {
                                Text(cattle.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Text("Tag: ${cattle.earTag}", color = Color.Gray)
                            }
                            IconButton(onClick = { onDeleteCattle(cattle) }) {
                                Icon(Icons.Default.Delete, null, tint = Color.Red)
                            }
                        }
                        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(onClick = { onNavigateToMilk(cattle.id) }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFFF3EFFF))) {
                                Icon(Icons.Default.Opacity, null, Modifier.size(16.dp)); Text("Milk", fontSize = 12.sp)
                            }
                            FilledTonalButton(onClick = { onNavigateToVaccine(cattle.id) }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFFF3EFFF))) {
                                Icon(Icons.Default.Vaccines, null, Modifier.size(16.dp)); Text("Vax", fontSize = 12.sp)
                            }
                            FilledTonalButton(onClick = { onViewHistory(cattle.id) }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFFF3EFFF))) {
                                Icon(Icons.Default.History, null, Modifier.size(16.dp)); Text("History", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilkEntryScreen(cattleId: Int, onBack: () -> Unit, onSave: (Int, Float, Float) -> Unit) {
    var m by remember { mutableStateOf("") }
    var e by remember { mutableStateOf("") }
    Scaffold(topBar = { TopAppBar(title = { Text("Milk Production") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { padding ->
        Column(Modifier.padding(padding).padding(24.dp)) {
            OutlinedTextField(value = m, onValueChange = { m = it }, label = { Text("Morning (L)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = e, onValueChange = { e = it }, label = { Text("Evening (L)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(32.dp))
            Button(onClick = { onSave(cattleId, m.toFloatOrNull() ?: 0f, e.toFloatOrNull() ?: 0f) }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))) {
                Text("Save Production Record")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaccinationScreen(cattleId: Int, onBack: () -> Unit, onSave: (Int, String, String) -> Unit) {
    var vName by remember { mutableStateOf("") }
    var vDate by remember { mutableStateOf("2026-05-11") }
    Scaffold(topBar = { TopAppBar(title = { Text("Vaccination") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { padding ->
        Column(Modifier.padding(padding).padding(24.dp)) {
            OutlinedTextField(value = vName, onValueChange = { vName = it }, label = { Text("Vaccine Name (e.g. FMD)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = vDate, onValueChange = { vDate = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(32.dp))
            Button(onClick = { onSave(cattleId, vName, vDate) }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))) {
                Text("Add Record & Set Reminder")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    milkHistory: List<MilkEntry>,
    vaxHistory: List<Vaccination>,
    onBack: () -> Unit,
    onDeleteMilk: (MilkEntry) -> Unit
) {
    // Requirements: Automatically calculate Monthly Average Yield
    val totalYield = milkHistory.sumOf { (it.morningMilk + it.eveningMilk).toDouble() }
    val avgYield = if (milkHistory.isNotEmpty()) totalYield / milkHistory.size else 0.0

    Scaffold(topBar = { TopAppBar(title = { Text("Health Passport") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            item {
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EFFF)), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Monthly Average Yield", color = Color(0xFF4E36E2), fontWeight = FontWeight.Bold)
                        Text("${String.format("%.2f", avgYield)} L / day", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text("Total: ${String.format("%.1f", totalYield)} L", fontSize = 14.sp, color = Color.Gray)
                    }
                }
            }
            item {
                Text("Yield Trend (30 Days)", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 8.dp))
                MilkYieldChart(milkHistory)
                Spacer(Modifier.height(24.dp))
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Vaccinations ", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("💉", fontSize = 18.sp)
                }
            }
            items(vaxHistory) { vax ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F8FF))) {
                    Column(Modifier.padding(12.dp)) {
                        Text(vax.vaccineName, fontWeight = FontWeight.Medium)
                        Text(vax.date, fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
            item {
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Milk Logs ", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("🥛", fontSize = 18.sp)
                }
            }
            items(milkHistory) { milk ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${milk.morningMilk + milk.eveningMilk}L on ${milk.date}")
                    IconButton(onClick = { onDeleteMilk(milk) }) { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                }
            }
        }
    }
}

@Composable
fun MilkYieldChart(milkHistory: List<MilkEntry>) {
    // Requirements: Plot over 30 days
    val entries = milkHistory.takeLast(30).mapIndexed { i, e -> Entry(i.toFloat(), e.morningMilk + e.eveningMilk) }
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(200.dp).background(Color(0xFFF9F8FF), RoundedCornerShape(12.dp)).padding(8.dp),
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false; xAxis.position = XAxis.XAxisPosition.BOTTOM; axisRight.isEnabled = false; legend.isEnabled = false
            }
        },
        update = { chart ->
            val set = LineDataSet(entries, "Yield").apply {
                color = android.graphics.Color.parseColor("#4E36E2"); setDrawFilled(true); fillAlpha = 35; mode = LineDataSet.Mode.CUBIC_BEZIER
            }
            chart.data = LineData(set); chart.invalidate()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCattleScreen(onBack: () -> Unit, onSave: (String, String, String?) -> Unit) {
    var name by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var uri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri = it }
    Scaffold(topBar = { TopAppBar(title = { Text("Add Cattle") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = tag, onValueChange = { tag = it }, label = { Text("Tag") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { launcher.launch("image/*") }, Modifier.fillMaxWidth().padding(vertical = 8.dp)) { Text("Pick Photo") }
            Button(onClick = { onSave(name, tag, uri?.toString()) }, Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E36E2))) { Text("Save") }
        }
    }
}