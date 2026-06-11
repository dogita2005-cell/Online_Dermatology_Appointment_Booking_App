package com.example.dacn1.viewmodel.client_viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.DoctorFilter
import com.example.dacn1.model.ProfileDoctor
import com.example.dacn1.repository.ClientRepo.GetProfileDoctorRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GetProfiledoctorVM(val repo: GetProfileDoctorRepo): ViewModel() {

    private val _selectedDoctor = MutableStateFlow<ProfileDoctor?>(null)
    val selectedDoctor: StateFlow<ProfileDoctor?> = _selectedDoctor

    private val _isLoading = MutableStateFlow<Boolean?>(null)
    val isLoading: StateFlow<Boolean?> = _isLoading

    private val _doctorList = MutableLiveData<List<ProfileDoctor>>()
    val doctorList: LiveData<List<ProfileDoctor>> = _doctorList

    private var currentSearchLiveData: LiveData<List<ProfileDoctor>>? = null
    private val searchObserver = Observer<List<ProfileDoctor>> { list ->
        _doctorList.value = list
        _isLoading.value = false
    }

    fun loadDoctors() {
        viewModelScope.launch {
            _isLoading.value = true

            val result = repo.getAllDoctors()
            _doctorList.value = result

            _isLoading.value = false
        }
    }

    fun getDoctorById(id: String) {
        viewModelScope.launch {
            _isLoading.value = true

            val result = repo.getDoctorById(id)
            _selectedDoctor.value = result

            _isLoading.value = false
        }
    }

    fun searchAndFilterDoctors(query: String, filter: DoctorFilter) {
        _isLoading.value = true

        // 1. Gỡ bỏ lắng nghe ở LiveData cũ (nếu có) để tránh gọi UI nhiều lần
        currentSearchLiveData?.removeObserver(searchObserver)

        // 2. Gọi xuống Repo lấy LiveData mới dựa trên query và filter
        currentSearchLiveData = repo.searchAndFilterRealtime(query, filter)

        // 3. Bắt đầu lắng nghe LiveData mới
        currentSearchLiveData?.observeForever(searchObserver)
    }
}