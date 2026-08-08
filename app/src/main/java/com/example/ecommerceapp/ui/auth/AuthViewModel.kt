package com.example.ecommerceapp.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.data.model.User
import com.example.ecommerceapp.data.repository.FirebaseRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    fun register(email: String, password: String, name: String, role: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.registerUser(email, password, name, role)
            result.onSuccess { _authState.value = AuthState.Success(it) }
            result.onFailure { _authState.value = AuthState.Error(it.message ?: "Registration failed") }
            _loading.value = false
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.loginUser(email, password)
            result.onSuccess { _authState.value = AuthState.Success(it) }
            result.onFailure { _authState.value = AuthState.Error(it.message ?: "Login failed") }
            _loading.value = false
        }
    }

    fun checkCurrentUser() {
        viewModelScope.launch {
            val user = repository.getCurrentUser()
            if (user != null) _authState.value = AuthState.Success(user)
            else _authState.value = AuthState.NotLoggedIn
        }
    }
}

sealed class AuthState {
    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
    object NotLoggedIn : AuthState()
}
