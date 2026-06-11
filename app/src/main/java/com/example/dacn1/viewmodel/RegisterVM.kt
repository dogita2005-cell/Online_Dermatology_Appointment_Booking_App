package com.example.dacn1.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.User
import com.example.dacn1.repository.AuthReposity
import com.example.dacn1.until.Resource
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class RegisterVM(val authReposity: AuthReposity): ViewModel() {
    private val _authState = MutableLiveData<Resource<FirebaseUser>>(Resource.Loading)
    val authState: LiveData<Resource<FirebaseUser>> = _authState


    fun Register(user: User) {
        viewModelScope.launch {
            authReposity.Register(user).collect { resource ->
                _authState.value = resource
            }
        }
    }

    fun resetAuth(){
        _authState.value=Resource.Loading
    }

}