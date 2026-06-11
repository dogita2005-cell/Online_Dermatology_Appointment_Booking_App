package com.example.dacn1.viewmodel.client_viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.AppointmentReview
import com.example.dacn1.repository.ClientRepo.AppointmentReviewRepository
import kotlinx.coroutines.launch

class AppointmentReviewViewModel(
    private val repository: AppointmentReviewRepository = AppointmentReviewRepository()
) : ViewModel() {

    var reviews by mutableStateOf<List<AppointmentReview>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSubmitSuccess by mutableStateOf<Boolean?>(null)
        private set

    fun loadReviews(doctorId: String) {
        viewModelScope.launch {
            isLoading = true

            val result = repository.getReviewsByDoctor(doctorId)

            reviews = result
            isLoading = false
        }
    }
    fun submitReview(
        appointmentId: String,
        doctorId: String,
        star: Int,
        comment: String
    ) {
        viewModelScope.launch {

            val success = repository.addOrUpdateReview(
                appointmentId = appointmentId,
                doctorId = doctorId,
                star = star,
                comment = comment
            )

            isSubmitSuccess = success

            if (success) {
                loadReviews(doctorId)
            }
        }
    }


    fun resetSubmitState() {
        isSubmitSuccess = null
    }
}