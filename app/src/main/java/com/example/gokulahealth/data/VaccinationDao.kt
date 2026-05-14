package com.example.gokulahealth.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VaccinationDao {
    // This query uses 'vaccination_table' and 'cattleId' - they must match the Entity
    @Query("SELECT * FROM vaccination_table WHERE cattleId = :id")
    fun getVaccinationsForCattle(id: Int): Flow<List<Vaccination>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaccination(vaccination: Vaccination)

    @Delete
    suspend fun deleteVaccination(vaccination: Vaccination)
}