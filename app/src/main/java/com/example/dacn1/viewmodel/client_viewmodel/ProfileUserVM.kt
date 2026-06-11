package com.example.dacn1.viewmodel.client_viewmodel


import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.ProfileUser
import com.example.dacn1.repository.ClientRepo.ProfileUserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileUserVM(private val repo: ProfileUserRepository) : ViewModel() {
    var name by mutableStateOf("")
    var phone by mutableStateOf("")
    var dob by mutableStateOf("")
    var gender by mutableStateOf("Nam")
    var idCard by mutableStateOf("")
    var address by mutableStateOf("")
    var street by mutableStateOf("")
    var ethnic by mutableStateOf("")
    var nationality by mutableStateOf("")
    var job by mutableStateOf("")
    var avatarUrl by mutableStateOf("") // URL từ Firestore

    private var selectedImageUri by mutableStateOf<Uri?>(null)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _updateSuccess = MutableStateFlow<Boolean?>(null)
    val updateSuccess: StateFlow<Boolean?> = _updateSuccess

    fun setAvatarUri(uri: Uri?) { selectedImageUri = uri }

    fun fetchProfile() {
        viewModelScope.launch {
            val profile = repo.getProfile()
            profile?.let {
                name = it.name; phone = it.phone; dob = it.dob; gender = it.gender
                idCard = it.idCard; address = it.address; street = it.street
                ethnic = it.ethnic; nationality = it.nationality; job = it.job
                avatarUrl = it.avatar
            }
        }
    }

    fun saveProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 1. Upload ảnh nếu người dùng có chọn ảnh mới
                val finalUrl = if (selectedImageUri != null) {
                    repo.uploadImage(selectedImageUri!!)
                } else {
                    avatarUrl
                }

                // 2. Lưu profile
                val profile = ProfileUser(
                    name = name, phone = phone, dob = dob, gender = gender,
                    idCard = idCard, address = address, street = street,
                    ethnic = ethnic, nationality = nationality, job = job,
                    avatar = finalUrl
                )
                _updateSuccess.value = repo.updateProfile(profile)
            } catch (e: Exception) {
                _updateSuccess.value = false
            }
            _isLoading.value = false
        }
    }

    fun resetUpdateStatus() { _updateSuccess.value = null }
}