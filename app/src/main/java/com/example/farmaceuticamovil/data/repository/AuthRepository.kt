package com.example.farmaceuticamovil.data.repository

import com.example.farmaceuticamovil.data.api.RetrofitInstance
// ⭐⭐ IMPORTS CORRECTOS (porque tus modelos están en data.models) ⭐⭐
import com.example.farmaceuticamovil.data.models.LoginRequest
import com.example.farmaceuticamovil.data.models.LoginResponse
import com.example.farmaceuticamovil.data.models.RegisterRequest
import com.example.farmaceuticamovil.data.models.RegisterResponse
import retrofit2.HttpException
import java.io.IOException

class AuthRepository {

    // ⭐⭐ CORRECCIÓN: Crear LoginRequest con usuarioNombre ⭐⭐
    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return try {
            // 1. Crear el LoginRequest CORRECTO
            val loginRequest = LoginRequest(
                usuarioNombre = username,  // ← ¡IMPORTANTE! Así lo espera tu API
                password = password
            )

            // 2. Llamar a la API
            val response = RetrofitInstance.apiService.login(loginRequest)

            // 3. Procesar respuesta
            if (response.isSuccessful) {
                val loginResponse = response.body()
                if (loginResponse != null) {
                    Result.success(loginResponse)
                } else {
                    Result.failure(Exception("Respuesta vacía del servidor"))
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: response.message()
                Result.failure(Exception("Error ${response.code()}: $errorMsg"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        } catch (e: HttpException) {
            Result.failure(Exception("Error HTTP: ${e.message}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.message}"))
        }
    }

    suspend fun register(
        email: String,
        usuarioNombre: String,
        nombre: String,
        apellido: String,
        telefono: String,
        ruc: String?,
        direccion: String?,
        password: String
    ): Result<String> {  // ← Cambia a Result<String>
        return try {
            val response = RetrofitInstance.apiService.register(
                RegisterRequest(email, usuarioNombre, nombre, apellido, telefono, ruc, direccion, password)
            )

            if (response.isSuccessful && response.body() != null) {
                val registerResponse = response.body()
                // Suponiendo que devuelve { "mensaje": "..." }
                Result.success(registerResponse?.mensaje ?: "Registro exitoso")
            } else {
                Result.failure(Exception("Error en registro: ${response.code()}"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Error de conexión: ${e.message}"))
        } catch (e: HttpException) {
            Result.failure(Exception("Error HTTP: ${e.message}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error inesperado: ${e.message}"))
        }
    }
}