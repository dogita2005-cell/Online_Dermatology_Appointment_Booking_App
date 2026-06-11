package com.example.dacn1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacn1.model.User
import com.example.dacn1.repository.AuthReposity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class SessionManager(
    private val authReposity: AuthReposity
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    fun loadCurrentUser() {
        viewModelScope.launch {
            val uid = authReposity.getUserId()
            if (uid != null) {
                val user = authReposity.getUser(uid)
                _currentUser.value = user
            }
        }
    }
}