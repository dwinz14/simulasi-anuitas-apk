package com.example.data

import kotlinx.coroutines.flow.Flow

class SimulationRepository(private val dao: SimulationDao) {
    val allSimulations: Flow<List<SimulationEntity>> = dao.getAllSimulations()

    suspend fun insert(entity: SimulationEntity): Long {
        return dao.insertSimulation(entity)
    }

    suspend fun deleteById(id: Long) {
        dao.deleteSimulationById(id)
    }

    suspend fun clearAll() {
        dao.clearAllSimulations()
    }
}
