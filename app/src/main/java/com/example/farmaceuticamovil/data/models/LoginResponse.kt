package com.example.farmaceuticamovil.data.models

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val token: String? = null,
    val usuarioNombre: String? = null,
    val email: String? = null,
    val rol: String? = null,
    val expira: String? = null
)

