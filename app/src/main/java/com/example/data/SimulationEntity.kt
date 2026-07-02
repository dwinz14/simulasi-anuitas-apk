package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "credit_simulations")
data class SimulationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nominalPinjaman: Double,
    val tenorBulan: Int,
    val flatBungaTahunan: Double,
    val timestamp: Long = System.currentTimeMillis()
)
