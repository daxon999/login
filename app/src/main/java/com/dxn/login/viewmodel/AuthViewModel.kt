package com.dxn.login.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: FirebaseUser?) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                // Optimization: Perform Firebase calls on IO thread and await
                withContext(Dispatchers.IO) {
                    auth.signInWithEmailAndPassword(email, pass).await()
                }
                _authState.value = AuthState.Success(auth.currentUser)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(mapFirebaseError(e))
            }
        }
    }

    fun signUp(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = withContext(Dispatchers.IO) {
                    auth.createUserWithEmailAndPassword(email, pass).await()
                }
                val user = result.user
                
                // Use a fire-and-forget approach for verification email to speed up the registration flow
                // but keep it on IO thread
                withContext(Dispatchers.IO) {
                    user?.sendEmailVerification()?.await()
                }
                
                _authState.value = AuthState.Success(user)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(mapFirebaseError(e))
            }
        }
    }

    fun resetPassword(email: String, onComplete: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    auth.sendPasswordResetEmail(email).await()
                }
                onComplete(true, null)
            } catch (e: Exception) {
                onComplete(false, mapFirebaseError(e))
            }
        }
    }

    fun logout() {
        auth.signOut()
        _authState.value = AuthState.Idle
    }
    
    fun resetState() {
        _authState.value = AuthState.Idle
    }

    private fun mapFirebaseError(e: Exception): String {
        return when (e.localizedMessage?.contains("network", ignoreCase = true)) {
            true -> "Error de red. Verifica tu conexión."
            else -> e.localizedMessage ?: "Ocurrió un error inesperado"
        }
    }
}
