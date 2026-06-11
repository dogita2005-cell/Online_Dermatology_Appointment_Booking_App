package com.example.dacn1.viewmodel

import android.R
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.repository.AuthReposity
import com.example.dacn1.until.Resource
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class LoginVM(val authReposity: AuthReposity): ViewModel() {

    private val _email = MutableLiveData("");
    val email: LiveData<String> = _email

    private val _password = MutableLiveData("")
    val password: LiveData<String> = _password


    private val _role = MutableLiveData("Client")
    val role: LiveData<String> = _role

    private val _authState = MutableLiveData<Resource<FirebaseUser>>(Resource.Loading)
    val authState: LiveData<Resource<FirebaseUser>> = _authState


    fun setEmail(input: String){
     _email.value=input
    }

    fun setPassword(input: String){
        _password.value=input
    }

    fun setRole(input: String){
        _role.value=input
    }


    fun login(email: String, password: String, role: String) {
        viewModelScope.launch {
            authReposity.Login(email, password, role).collect { resource ->
                _authState.value = resource
            }
        }
    }

    fun resetAuth(){
        _authState.value=Resource.Loading
    }

    fun resetEmail(){
        _email.value=""
    }

    fun resetPassword(){
        _password.value=""
    }

    fun resetRole(){
        _role.value="Client"
    }

}