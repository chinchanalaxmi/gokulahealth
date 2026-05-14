package com.example.gokulahealth.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CattleDao {
    @Query("SELECT * FROM cattle_table")
    fun getAllCattle(): Flow<List<Cattle>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCattle(cattle: Cattle)

    @Delete
    suspend fun deleteCattle(cattle: Cattle)
}