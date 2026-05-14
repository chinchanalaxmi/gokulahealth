package com.example.gokulahealth.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "milk_table") // Matches 'milk_table'
data class MilkEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // Matches 'id'
    val cattleId: Int, // Matches 'cattleId'
    val morningMilk: Float,
    val eveningMilk: Float,
    val date: String
)