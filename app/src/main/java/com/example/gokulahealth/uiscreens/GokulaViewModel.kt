package com.example.gokulahealth.uiscreens

import androidx.lifecycle.*
import com.example.gokulahealth.data.*
import kotlinx.coroutines.launch

class GokulaViewModel(
    private val cattleDao: CattleDao,
    private val milkDao: MilkDao,
    private val vaxDao: VaccinationDao
) : ViewModel() {

    val allCattle: LiveData<List<Cattle>> = cattleDao.getAllCattle().asLiveData()

    fun addCattle(name: String, tag: String, imageUri: String?) {
        viewModelScope.launch {
            cattleDao.insertCattle(Cattle(name = name, earTag = tag, imageUri = imageUri))
        }
    }

    fun deleteCattle(cattle: Cattle) = viewModelScope.launch { cattleDao.deleteCattle(cattle) }

    fun addMilk(cattleId: Int, morning: Float, evening: Float) = viewModelScope.launch {
        milkDao.insertMilk(MilkEntry(cattleId = cattleId, morningMilk = morning, eveningMilk = evening, date = "2026-05-11"))
    }

    fun getMilkHistory(cattleId: Int) = milkDao.getMilkForCattle(cattleId).asLiveData()

    fun addVaccination(cattleId: Int, name: String, date: String) = viewModelScope.launch {
        vaxDao.insertVaccination(Vaccination(cattleId = cattleId, vaccineName = name, date = date))
    }

    fun getVaxHistory(cattleId: Int) = vaxDao.getVaccinationsForCattle(cattleId).asLiveData()

    fun deleteMilkEntry(entry: MilkEntry) = viewModelScope.launch { milkDao.deleteMilk(entry) }
}