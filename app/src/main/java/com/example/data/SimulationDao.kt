package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SimulationDao {
    @Query("SELECT * FROM credit_simulations ORDER BY timestamp DESC")
    fun getAllSimulations(): Flow<List<SimulationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimulation(entity: SimulationEntity): Long

    @Query("DELETE FROM credit_simulations WHERE id = :id")
    suspend fun deleteSimulationById(id: Long)

    @Query("DELETE FROM credit_simulations")
    suspend fun clearAllSimulations()
}
