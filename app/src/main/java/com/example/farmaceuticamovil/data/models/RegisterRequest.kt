package com.example.farmaceuticamovil.data.models

data class RegisterRequest(
    val email: String,
    val usuarioNombre: String,
    val nombre: String,
    val apellido: String,
    val telefono: String,
    val ruc: String? = null,
    val direccion: String? = null,
    val password: String
)

data class RegisterResponse(
    val mensaje: String  // ← Así lo devuelve tu API .NET
)