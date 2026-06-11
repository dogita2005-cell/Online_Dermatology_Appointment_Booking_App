package com.example.dacn1.viewmodel.client_viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.DoctorSchedule
import com.example.dacn1.model.DoctorSlot
import com.example.dacn1.repository.ClientRepo.GetScheduleDoctorRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GetScheduleDoctorVM(val repo: GetScheduleDoctorRepo): ViewModel()
{

    private val _schedules = MutableStateFlow<List<DoctorSchedule>>(emptyList())
    val schedules: StateFlow<List<DoctorSchedule>> = _schedules

    private val _selectedSchedule = MutableStateFlow<DoctorSchedule?>(null)
    val selectedSchedule: StateFlow<DoctorSchedule?> = _selectedSchedule

    private val _slots = MutableStateFlow<List<DoctorSlot>>(emptyList())
    val slots: StateFlow<List<DoctorSlot>> = _slots

    private val _isLoading = MutableStateFlow<Boolean?>(null)

    val isLoading: StateFlow<Boolean?> = _isLoading

    // Validator view need
    private val _selectedSlot = MutableStateFlow<DoctorSlot?>(null)
    val selectedSlot: StateFlow<DoctorSlot?> = _selectedSlot


    fun selectSchedule(schedule: DoctorSchedule) {
        _selectedSchedule.value = schedule
        loadSlots(schedule.idDoc)
    }

    fun selectSlot(input: DoctorSlot?) {
        _selectedSlot.value = input
    }
    fun getSchedules(idDoctor:String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.getSchedulesByDoctor(idDoctor)
            _isLoading.value = false

            _schedules.value = result

            val first = result.firstOrNull()
            _selectedSchedule.value = first

            if (first != null) {
                loadSlots(first.idDoc)
            } else {
                _slots.value = emptyList()
            }
        }
    }

    private fun loadSlots(scheduleId: String?) {
        viewModelScope.launch {
            scheduleId?.let {
                val result = repo.getSlotsBySchedule(it)
                _slots.value = result
            }
        }
    }

    fun getSlotById(slotId: String) {
        viewModelScope.launch {
            _isLoading.value = true

            val result = repo.getSlotById(slotId)
            _selectedSlot.value = result

            _isLoading.value = false
        }
    }


    fun updateSlotStatus(slotId: String, newStatus: String) {
        viewModelScope.launch {

            val result = repo.updateSlotStatus(slotId, newStatus)

            if (result) {
                _selectedSchedule.value?.idDoc?.let {
                    loadSlots(it)
                }
            }
        }
    }

}