// data/repository/ProductoRepository.kt
package com.example.farmaceuticamovil.data.repository

import com.example.farmaceuticamovil.data.api.RetrofitInstance
import com.example.farmaceuticamovil.data.models.ProductoResponse
import retrofit2.HttpException
import java.io.IOException

class ProductoRepository {

    suspend fun getProductos(token: String): Result<ProductoResponse> {
        return try {
            val authToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = RetrofitInstance.apiService.getProductos(authToken)

            if (response.isSuccessful) {
                val productoResponse = response.body()
                if (productoResponse != null) {
                    if (productoResponse.success) {
                        Result.success(productoResponse)
                    } else {
                        Result.failure(Exception(productoResponse.message ?: "Error en la respuesta"))
                    }
                } else {
                    Result.failure(Exception("Respuesta vacía del servidor"))
                }
            } else {
                Result.failure(Exception("Error ${response.code()}: ${response.message()}"))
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