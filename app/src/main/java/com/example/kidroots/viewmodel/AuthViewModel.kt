package com.example.kidroots.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kidroots.data.AuthRepository
import com.example.kidroots.domain.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    init {
        checkCurrentUser()
    }
    
    private fun checkCurrentUser() {
        viewModelScope.launch {
            val user = repository.currentUser
            if (user != null) {
                _authState.value = AuthState.Loading
                val result = repository.fetchUserProfile(user.uid)
                result.onSuccess {
                    _authState.value = AuthState.Success(it)
                }.onFailure {
                    _authState.value = AuthState.Idle
                }
            }
        }
    }

    fun signup(email: String, password: String, displayName: String, role: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.signup(email.trim(), password.trim(), displayName.trim(), role)
            result.onSuccess {
                _authState.value = AuthState.Success(it)
            }.onFailure {
                _authState.value = AuthState.Error(it.message ?: "Signup Failed")
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.login(email.trim(), password.trim())
            result.onSuccess {
                _authState.value = AuthState.Success(it)
            }.onFailure {
                val msg = it.message ?: "Login Failed"
                _authState.value = AuthState.Error(msg)
            }
        }
    }
    
    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
