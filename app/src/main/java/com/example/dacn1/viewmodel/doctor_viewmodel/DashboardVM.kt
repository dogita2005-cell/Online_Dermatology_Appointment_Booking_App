package com.example.dacn1.viewmodel.doctor_viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.DashboardStats
import com.example.dacn1.repository.DoctorRepo.DashboardRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DashboardVM(private val repo: DashboardRepository) : ViewModel() {

    // 🔥 Luồng dữ liệu chính cho UI
    private val _uiState = MutableStateFlow(DashboardStats())
    val uiState = _uiState.asStateFlow()

    // 🔥 Trạng thái loading để hiện CircularProgressIndicator
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun loadData(idDoctor: String) {
        viewModelScope.launch {
            // 1. Bật trạng thái loading
            _isLoading.value = true

            // 2. Gọi Repo lấy stats (Repo đã tự tính doanh thu theo dateDisplay và sắp xếp theo timestamp)
            val stats = repo.getStats(idDoctor)

            // 3. Cập nhật dữ liệu vào UI State
            _uiState.value = stats

            // 4. Tắt loading
            _isLoading.value = false
        }
    }
}