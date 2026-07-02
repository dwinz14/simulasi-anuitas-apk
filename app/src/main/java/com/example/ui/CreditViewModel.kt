package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator.CreditCalculation
import com.example.calculator.CreditCalculator
import com.example.data.AppDatabase
import com.example.data.SimulationEntity
import com.example.data.SimulationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class CreditViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SimulationRepository
    val historyList: StateFlow<List<SimulationEntity>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SimulationRepository(database.simulationDao())
        historyList = repository.allSimulations.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // Input States
    private val _nominalInput = MutableStateFlow("10.000.000")
    val nominalInput: StateFlow<String> = _nominalInput.asStateFlow()

    private val _tenorInput = MutableStateFlow("12")
    val tenorInput: StateFlow<String> = _tenorInput.asStateFlow()

    private val _bungaInput = MutableStateFlow("15")
    val bungaInput: StateFlow<String> = _bungaInput.asStateFlow()

    // Calculation Result
    private val _calculationResult = MutableStateFlow<CreditCalculation?>(null)
    val calculationResult: StateFlow<CreditCalculation?> = _calculationResult.asStateFlow()

    // Active Amortization Tab (0 for Flat, 1 for Anuitas)
    private val _activeAmortizationTab = MutableStateFlow(0)
    val activeAmortizationTab: StateFlow<Int> = _activeAmortizationTab.asStateFlow()

    private val localeId = Locale("id", "ID")
    private val numberFormatter = NumberFormat.getNumberInstance(localeId).apply {
        maximumFractionDigits = 0
    }

    init {
        // Run initial simulation on startup
        calculateSimulasi(saveToDb = false)
    }

    fun onNominalChanged(newValue: String) {
        // Strip non-digits
        val clean = newValue.replace(Regex("[^0-9]"), "")
        if (clean.isEmpty()) {
            _nominalInput.value = ""
            return
        }
        try {
            val parsed = clean.toLong()
            _nominalInput.value = numberFormatter.format(parsed)
        } catch (e: Exception) {
            // Fallback in case of overflow or errors
            _nominalInput.value = clean
        }
    }

    fun onTenorChanged(newValue: String) {
        val clean = newValue.replace(Regex("[^0-9]"), "")
        _tenorInput.value = clean
    }

    fun onBungaChanged(newValue: String) {
        // Allows float like 10.5 or 15
        val clean = newValue.replace(Regex("[^0-9.]"), "")
        _bungaInput.value = clean
    }

    fun calculateSimulasi(saveToDb: Boolean = true) {
        val rawNominal = _nominalInput.value.replace(Regex("[^0-9]"), "").toDoubleOrNull() ?: 0.0
        val tenor = _tenorInput.value.toIntOrNull() ?: 0
        val bunga = _bungaInput.value.toDoubleOrNull() ?: 0.0

        if (rawNominal <= 0 || tenor <= 0 || bunga <= 0) {
            _calculationResult.value = null
            return
        }

        val result = CreditCalculator.hitungSimulasi(rawNominal, tenor, bunga)
        _calculationResult.value = result

        if (saveToDb) {
            viewModelScope.launch {
                repository.insert(
                    SimulationEntity(
                        nominalPinjaman = rawNominal,
                        tenorBulan = tenor,
                        flatBungaTahunan = bunga
                    )
                )
            }
        }
    }

    fun setAmortizationTab(index: Int) {
        _activeAmortizationTab.value = index
    }

    fun loadFromHistory(entity: SimulationEntity) {
        _nominalInput.value = numberFormatter.format(entity.nominalPinjaman.toLong())
        _tenorInput.value = entity.tenorBulan.toString()
        _bungaInput.value = entity.flatBungaTahunan.toString().removeSuffix(".0")
        calculateSimulasi(saveToDb = false)
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    fun resetInputs() {
        _nominalInput.value = "10.000.000"
        _tenorInput.value = "12"
        _bungaInput.value = "15"
        calculateSimulasi(saveToDb = false)
    }

    // Helper formatting methods for UI
    fun formatRupiah(amount: Double): String {
        return "Rp " + numberFormatter.format(amount.toLong())
    }

    fun formatPersen(rate: Double): String {
        // E.g. 15.0 -> 15% or 12.3456 -> 12,3456%
        return String.format(localeId, "%.2f", rate).replace(",00", "") + "%"
    }

    fun formatPersenBunga(rate: Double): String {
        // Formats percentage precisely
        return String.format(localeId, "%.4f", rate).trimEnd('0').trimEnd('.', ',') + "%"
    }
}
