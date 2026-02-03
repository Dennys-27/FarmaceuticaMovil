package com.example.farmaceuticamovil.data.models

// ⭐⭐ DEBE tener usuarioNombre (no username) ⭐⭐
data class LoginRequest(
    val usuarioNombre: String,  // ← EXACTO como tu API espera
    val password: String
)