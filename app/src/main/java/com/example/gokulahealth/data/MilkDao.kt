package com.example.gokulahealth.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MilkDao {
    // The table name and column names here must match MilkEntry.kt exactly
    @Query("SELECT * FROM milk_table WHERE cattleId = :id ORDER BY id DESC")
    fun getMilkForCattle(id: Int): Flow<List<MilkEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilk(milk: MilkEntry)

    @Delete
    suspend fun deleteMilk(milk: MilkEntry)
    @Entity(tableName = "vaccination_table")
    data class Vaccination(
        @PrimaryKey(autoGenerate = true) val id: Int = 0,
        val cattleId: Int,
        val vaccineName: String,
        val date: String
    )
}