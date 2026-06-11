package com.example.dacn1.viewmodel.doctor_viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.ProfileDoctor
import com.example.dacn1.repository.DoctorRepo.ProfileDoctorRepo
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

class ProfileDoctorVM(val profileDoctorRepo: ProfileDoctorRepo): ViewModel()
{

    var name by mutableStateOf("")
        private set

    var phone by mutableStateOf("")
        private set

    var birthday by mutableStateOf("")
        private set

    var gender by mutableStateOf("Nam")
        private set

    var cmnd by mutableStateOf("")
        private set

    var address by mutableStateOf("")
        private set

    var street by mutableStateOf("")
        private set

    var ethnicity by mutableStateOf("")
        private set

    var nationality by mutableStateOf("")
        private set

    var specialty by mutableStateOf("Da liễu")
        private set

    var experience by mutableStateOf("")
        private set

    var workplace by mutableStateOf("")
        private set

    var avatarUri by mutableStateOf<Uri?>(null)
        private set

    fun setAvatar(uri: Uri?) {
        avatarUri = uri
    }

    var avatarUrl by mutableStateOf<String?>(null)
        private set

    fun loadProfile() {
        viewModelScope.launch {
            val doctor = profileDoctorRepo.getProfile()

            doctor?.let {
                name = it.name ?: ""
                phone = it.phone ?: ""
                birthday = it.date ?: ""
                gender = it.gender ?: "Nam"
                cmnd = it.cccd ?: ""
                address = it.address ?: ""
                street = it.street ?: ""
                ethnicity = it.ethnicity ?: ""
                nationality = it.nationality ?: ""
                specialty = it.specialty ?: "Da liễu"
                experience = it.experience ?: ""
                workplace = it.workplace ?: ""


                avatarUrl = it.avatar
            }
        }
    }

    //Update Profile doctor
    fun isFormValid(): Boolean {
        return name.isNotBlank() &&
                phone.isNotBlank() && phone.length == 10 &&
                birthday.isNotBlank() &&
                gender.isNotBlank() &&
                cmnd.isNotBlank() && cmnd.length==12&&
                address.isNotBlank() &&
                street.isNotBlank() &&
                ethnicity.isNotBlank() &&
                nationality.isNotBlank() &&
                specialty.isNotBlank() && experience.isNotBlank()
    }
    private val _checkUpdate = MutableLiveData<Boolean?>()
    val checkUpdate: LiveData<Boolean?> = _checkUpdate

    fun updateProfileDoctor() {
        viewModelScope.launch {
            try {

                val finalAvatar = if (avatarUri != null) {
                    profileDoctorRepo.uploadImage(avatarUri!!)
                } else {
                    avatarUrl
                }

                val profile = ProfileDoctor(
                    id = null,
                    name = name,
                    phone = phone,
                    date = birthday,
                    gender = gender,
                    cccd = cmnd,
                    address = address,
                    street = street,
                    ethnicity = ethnicity,
                    nationality = nationality,
                    specialty = specialty,
                    experience = experience,
                    workplace = workplace,
                    avatar = finalAvatar
                )

                _checkUpdate.value = profileDoctorRepo.Update(profile)

            } catch (e: Exception) {
                _checkUpdate.value = false
            }
        }
    }

    fun resetUpdate()
    {
        _checkUpdate.value = null
    }

    // ===== UPDATE FUNCTIONS =====
    fun onNameChange(value: String) {
        name = value
    }

    fun onWorkplaceChange(value: String) {
        workplace = value
    }

    fun onPhoneChange(value: String) {
        phone = value
    }

    fun onBirthdayChange(value: String) {
        birthday = value
    }

    fun onGenderChange(value: String) {
        gender = value
    }

    fun onChangeExperience(value: String){
        experience = value
    }

    fun onCmndChange(value: String) {
        cmnd = value
    }

    fun onAddressChange(value: String) {
        address = value
    }

    fun onStreetChange(value: String) {
        street = value
    }

    fun onEthnicityChange(value: String) {
        ethnicity = value
    }

    fun onNationalityChange(value: String) {
        nationality = value
    }

    fun onSpecialtyChange(value: String) {
        specialty = value
    }
}