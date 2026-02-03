package com.example.farmaceuticamovil.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.farmaceuticamovil.data.models.LoginResponse
import com.example.farmaceuticamovil.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val authRepository = AuthRepository()

    // Estado del login
    private val _loginState = MutableStateFlow<AuthState>(AuthState.Idle)
    val loginState: StateFlow<AuthState> = _loginState.asStateFlow()

    // Estado del registro
    private val _registerState = MutableStateFlow<AuthState>(AuthState.Idle)
    val registerState: StateFlow<AuthState> = _registerState.asStateFlow()

    // ⭐⭐ MODIFICACIÓN 1: Guardar el token ⭐⭐
    private val _currentToken = MutableStateFlow("")
    val currentToken: StateFlow<String> = _currentToken.asStateFlow()

    // ⭐⭐ MODIFICACIÓN 2: Guardar datos del usuario ⭐⭐
    private val _currentUser = MutableStateFlow<LoginResponse?>(null)
    val currentUser: StateFlow<LoginResponse?> = _currentUser.asStateFlow()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = AuthState.Loading

            val result = authRepository.login(username, password)

            _loginState.value = when {
                result.isSuccess -> {
                    val loginResponse = result.getOrNull()
                    if (loginResponse?.success == true) {
                        // ⭐⭐ MODIFICACIÓN 3: GUARDAR TOKEN Y DATOS ⭐⭐
                        loginResponse.token?.let { token ->
                            _currentToken.value = token
                            println("✅ Token guardado en ViewModel: ${token.take(20)}...")
                        }

                        _currentUser.value = loginResponse
                        println("✅ Usuario guardado: ${loginResponse.usuarioNombre}")

                        AuthState.Success("Login exitoso")
                    } else {
                        AuthState.Error(loginResponse?.message ?: "Credenciales incorrectas")
                    }
                }
                result.isFailure -> {
                    AuthState.Error(result.exceptionOrNull()?.message ?: "Error desconocido")
                }
                else -> {
                    AuthState.Error("Error inesperado")
                }
            }
        }
    }

    fun register(
        email: String,
        username: String,
        nombre: String,
        apellido: String,
        telefono: String,
        ruc: String?,
        direccion: String?,
        password: String
    ) {
        viewModelScope.launch {
            _registerState.value = AuthState.Loading

            val result = authRepository.register(
                email = email,
                usuarioNombre = username,
                nombre = nombre,
                apellido = apellido,
                telefono = telefono,
                ruc = ruc,
                direccion = direccion,
                password = password
            )

            _registerState.value = when {
                result.isSuccess -> {
                    val mensaje = result.getOrNull()
                    AuthState.Success(mensaje ?: "Registro exitoso")
                }
                result.isFailure -> {
                    AuthState.Error(result.exceptionOrNull()?.message ?: "Error desconocido")
                }
                else -> AuthState.Error("Error inesperado")
            }
        }
    }

    fun resetLoginState() {
        _loginState.value = AuthState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = AuthState.Idle
    }

    // ⭐⭐ NUEVO MÉTODO: Obtener token formateado para Bearer ⭐⭐
    fun getBearerToken(): String {
        val token = _currentToken.value
        return if (token.isNotEmpty() && !token.startsWith("Bearer ")) {
            "Bearer $token"
        } else {
            token
        }
    }

    // ⭐⭐ NUEVO MÉTODO: Limpiar sesión ⭐⭐
    fun logout() {
        _currentToken.value = ""
        _currentUser.value = null
        _loginState.value = AuthState.Idle
    }

    // ⭐⭐ NUEVO MÉTODO: Verificar si hay sesión activa ⭐⭐
    fun isLoggedIn(): Boolean {
        return _currentToken.value.isNotEmpty()
    }
}