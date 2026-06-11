package com.example.dacn1.viewmodel.doctor_viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.AppointmentModel
import com.example.dacn1.repository.AppointmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AppointmentDoctorVM(val repo: AppointmentRepository): ViewModel()
{
    private val _appointments = MutableStateFlow<List<AppointmentModel>>(emptyList())
    val appointments: StateFlow<List<AppointmentModel>> = _appointments

    private val _loading = MutableStateFlow<Boolean>(true)
    val loading: StateFlow<Boolean> = _loading

    var status by mutableStateOf("Chờ duyệt")
        private set

    fun loadAppointments() {
        viewModelScope.launch {
            _loading.value = true
            _appointments.value = repo.getAppointmentsByDoctorAndStatus(status)
            _loading.value = false
        }
    }

    fun updateStatus(id: String, statusInPut: String) {
        viewModelScope.launch {
            repo.updateStatus(id, statusInPut)
            loadAppointments()
        }
    }

    fun resetList(){
        _appointments.value = emptyList<AppointmentModel>()
    }

    fun onStatusChange(value: String) {
        status = value
    }


}