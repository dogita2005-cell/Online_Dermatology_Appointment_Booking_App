package com.example.dacn1.viewmodel.client_viewmodel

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


class AppointmentViewModel(val repo: AppointmentRepository): ViewModel()
{
    private val _appointments = MutableStateFlow<List<AppointmentModel>>(emptyList())
    val appointments: StateFlow<List<AppointmentModel>> = _appointments

    private val _loading = MutableStateFlow<Boolean>(true)
    val loading: StateFlow<Boolean> = _loading


    private val _checkAdd = MutableStateFlow<Boolean?>(null)
    val checkAdd: StateFlow<Boolean?> = _checkAdd


    var status by mutableStateOf("Chờ duyệt")
        private set


    fun createAppointment(appointment: AppointmentModel) {
        viewModelScope.launch {
            _checkAdd.value = repo.createAppointment(appointment)
        }
    }

    fun loadAppointments() {
        viewModelScope.launch {
            _loading.value = true
            _appointments.value = repo.getAppointmentsByUserAndStatus(status)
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



    fun resetCheckAdd(){
        _checkAdd.value = null
    }
}