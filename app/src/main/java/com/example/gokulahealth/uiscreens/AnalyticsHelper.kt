package com.example.gokulahealth.uiscreens

import com.example.gokulahealth.data.MilkEntry

object AnalyticsHelper {
    fun calculateTotalYield(history: List<MilkEntry>): Float {
        return history.sumOf { (it.morningMilk + it.eveningMilk).toDouble() }.toFloat()
    }

    // New: Explicit Monthly Average Calculation
    fun calculateMonthlyAverage(history: List<MilkEntry>): Float {
        if (history.isEmpty()) return 0f
        val totalYield = calculateTotalYield(history)
        // For project purposes, we divide total yield by the number of unique days recorded
        return totalYield / history.size
    }
}