package com.example.gokulahealth

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.gokulahealth.data.*
import com.example.gokulahealth.uiscreens.*
import com.example.gokulahealth.utils.ReminderReceiver

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(applicationContext)
        val viewModel = GokulaViewModel(db.cattleDao(), db.milkDao(), db.vaccinationDao())

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var currentScreen by remember { mutableStateOf("Home") }
                    var selectedCattleId by remember { mutableIntStateOf(0) }
                    val cattleList by viewModel.allCattle.observeAsState(initial = emptyList())
                    val context = LocalContext.current

                    when (currentScreen) {
                        "Home" -> HomeScreen(
                            cattleList = cattleList,
                            onNavigateToAdd = { currentScreen = "Add" },
                            onNavigateToMilk = { id: Int -> selectedCattleId = id; currentScreen = "Milk" },
                            onNavigateToVaccine = { id: Int -> selectedCattleId = id; currentScreen = "Vax" },
                            onViewHistory = { id: Int -> selectedCattleId = id; currentScreen = "History" },
                            onDeleteCattle = { cattle: Cattle -> viewModel.deleteCattle(cattle) }
                        )

                        "Add" -> AddCattleScreen(
                            onBack = { currentScreen = "Home" },
                            onSave = { name: String, tag: String, uri: String? ->
                                viewModel.addCattle(name, tag, uri)
                                currentScreen = "Home"
                            }
                        )

                        "Milk" -> MilkEntryScreen(
                            cattleId = selectedCattleId,
                            onBack = { currentScreen = "Home" },
                            onSave = { id: Int, morning: Float, evening: Float ->
                                viewModel.addMilk(id, morning, evening)
                                currentScreen = "Home"
                            }
                        )

                        "Vax" -> VaccinationScreen(
                            cattleId = selectedCattleId,
                            onBack = { currentScreen = "Home" },
                            onSave = { id: Int, vaxName: String, date: String ->
                                viewModel.addVaccination(id, vaxName, date)
                                // Logic for FMD reminder (180 days)
                                val days = if (vaxName.contains("FMD", ignoreCase = true)) 180 else 0
                                if (days > 0) scheduleReminder(context, vaxName, days)
                                currentScreen = "Home"
                            }
                        )

                        "History" -> {
                            val milkData by viewModel.getMilkHistory(selectedCattleId).observeAsState(initial = emptyList())
                            val vaxData by viewModel.getVaxHistory(selectedCattleId).observeAsState(initial = emptyList())
                            HistoryScreen(
                                milkHistory = milkData,
                                vaxHistory = vaxData,
                                onBack = { currentScreen = "Home" },
                                onDeleteMilk = { entry: MilkEntry -> viewModel.deleteMilkEntry(entry) }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun scheduleReminder(context: Context, vaxName: String, daysLater: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("vax_name", vaxName)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, vaxName.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerTime = System.currentTimeMillis() + (daysLater.toLong() * 24 * 60 * 60 * 1000L)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
    }
}