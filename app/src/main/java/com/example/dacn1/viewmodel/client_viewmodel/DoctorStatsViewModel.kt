package com.example.dacn1.viewmodel.client_viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.DoctorStats
import com.example.dacn1.repository.DoctorStatsRepository
import kotlinx.coroutines.launch

class DoctorStatsViewModel(
    private val repository: DoctorStatsRepository = DoctorStatsRepository()
) : ViewModel() {
    var stats by mutableStateOf<DoctorStats?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun loadStats(doctorId: String) {
        viewModelScope.launch {
            isLoading = true

            repository.createIfNotExists(doctorId)
            stats = repository.getStats(doctorId)

            isLoading = false
        }
    }

    fun updateRating(doctorId: String, star: Int) {
        viewModelScope.launch {
            repository.updateRating(doctorId, star)
            loadStats(doctorId)
        }
    }

    fun updateAppointment(doctorId: String, delta: Int) {
        viewModelScope.launch {
            repository.updateField(doctorId,"appointment", delta)
            loadStats(doctorId)
        }
    }

    fun updateCall(doctorId: String, delta: Int) {
        viewModelScope.launch {
            repository.updateField(doctorId,"call", delta)
            loadStats(doctorId)
        }
    }

    fun updateConsult(doctorId: String, delta: Int) {
        viewModelScope.launch {
            repository.updateField(doctorId,"consult", delta)
            loadStats(doctorId)
        }
    }
}