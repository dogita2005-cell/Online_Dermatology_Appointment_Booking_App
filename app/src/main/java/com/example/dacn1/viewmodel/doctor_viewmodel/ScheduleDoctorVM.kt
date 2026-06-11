package com.example.dacn1.viewmodel.doctor_viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.DoctorSchedule
import com.example.dacn1.model.DoctorSlot
import com.example.dacn1.repository.DoctorRepo.ScheduleDoctorRepo
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class ScheduleDoctorVM(
    private val repo: ScheduleDoctorRepo
) : ViewModel() {

    // ======================
    // INPUT STATE (Compose)
    // ======================
    var price by mutableStateOf("")
        private set

    var date by mutableStateOf("")
        private set

    var startTime by mutableStateOf("")
        private set

    var endTime by mutableStateOf("")
        private set

    fun onPriceChange(value: String) { price = value }
    fun onChangeDate(d: String) { date = d }
    fun onChangeStart(start: String) { startTime = start }
    fun onChangeEnd(end: String) { endTime = end }

    // ======================
    // STATEFLOW
    // ======================
    private val _schedules = MutableStateFlow<List<DoctorSchedule>>(emptyList())
    val schedules: StateFlow<List<DoctorSchedule>> = _schedules

    private val _selectedSchedule = MutableStateFlow<DoctorSchedule?>(null)
    val selectedSchedule: StateFlow<DoctorSchedule?> = _selectedSchedule

    private val _slots = MutableStateFlow<List<DoctorSlot>>(emptyList())
    val slots: StateFlow<List<DoctorSlot>> = _slots

    private val _checkAdd = MutableStateFlow<Boolean?>(null)
    val checkAdd: StateFlow<Boolean?> = _checkAdd

    private val _updateState = MutableStateFlow<Boolean?>(null)
    val updateState: StateFlow<Boolean?> = _updateState

    private val _deleteState = MutableStateFlow<Boolean?>(null)
    val deleteState: StateFlow<Boolean?> = _deleteState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // ======================
    // HELPER
    // ======================
    private fun getUid(): String? {
        return FirebaseAuth.getInstance().currentUser?.uid
    }

    // ======================
    // VALIDATE
    // ======================
    fun isValid(): Boolean {
        val priceInt = price.toIntOrNull() ?: return false
        if (priceInt <= 0) return false
        if (date.isBlank() || startTime.isBlank() || endTime.isBlank()) return false

        return try {
            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            val start = LocalTime.parse(startTime, formatter)
            val end = LocalTime.parse(endTime, formatter)
            start.isBefore(end)
        } catch (e: Exception) {
            false
        }
    }

    // ======================
    // ADD
    // ======================
    fun addSchedule() {
        viewModelScope.launch {

            val uid = getUid() ?: return@launch

            val list = _schedules.value
            if (list.any { it.dayOfWeek == date }) {
                _checkAdd.value = false
                return@launch
            }

            val schedule = DoctorSchedule(
                idDoctor = uid,
                dayOfWeek = date,
                startTime = startTime,
                endTime = endTime,
                cost = price.toIntOrNull()
            )

            _isLoading.value = true
            val result = repo.addSchedule(schedule)
            _isLoading.value = false

            if (result) getSchedules()
            _checkAdd.value = result
        }
    }

    fun resetAddState() {
        _checkAdd.value = null
    }

    // ======================
    // GET SCHEDULES
    // ======================
    fun getSchedules() {
        viewModelScope.launch {

            val uid = getUid() ?: return@launch

            _isLoading.value = true
            val result = repo.getSchedulesByDoctor(uid)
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

    // ======================
    // LOAD SLOT
    // ======================
    private fun loadSlots(scheduleId: String?) {
        viewModelScope.launch {
            scheduleId?.let {
                val result = repo.getSlotsBySchedule(it)
                _slots.value = result
            }
        }
    }

    // ======================
    // SELECT
    // ======================
    fun selectSchedule(schedule: DoctorSchedule) {
        _selectedSchedule.value = schedule
        loadSlots(schedule.idDoc)
    }

    // ======================
    // UPDATE
    // ======================
    fun updateSchedule() {
        viewModelScope.launch {

            val current = _selectedSchedule.value ?: return@launch

            val updated = current.copy(
                dayOfWeek = date,
                startTime = startTime,
                endTime = endTime,
                cost = price.toIntOrNull()
            )

            _isLoading.value = true
            val result = repo.updateSchedule(updated)
            _isLoading.value = false

            _updateState.value = result

            if (result) getSchedules()
        }
    }

    fun setEditSchedule(schedule: DoctorSchedule) {
        _selectedSchedule.value = schedule

        price = schedule.cost?.toString() ?: ""
        date = schedule.dayOfWeek ?: ""
        startTime = schedule.startTime ?: ""
        endTime = schedule.endTime ?: ""
    }

    fun resetUpdateState() {
        _updateState.value = null
    }

    // ======================
    // DELETE
    // ======================
    fun deleteSchedule(scheduleId: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                repo.deleteSlotsBySchedule(scheduleId)
                repo.deleteSchedule(scheduleId)

                val newSchedules = _schedules.value.toMutableList()
                newSchedules.removeAll { it.idDoc == scheduleId }
                _schedules.value = newSchedules

                val newFirst = newSchedules.firstOrNull()
                _selectedSchedule.value = newFirst

                if (newFirst != null) {
                    loadSlots(newFirst.idDoc)
                } else {
                    _slots.value = emptyList()
                }

                _deleteState.value = true

            } catch (e: Exception) {
                _deleteState.value = false
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetDeleteState() {
        _deleteState.value = null
    }

    // ======================
    // UPDATE SLOT STATUS
    // ======================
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