package com.example.farmaceuticamovil.data.api
import com.example.farmaceuticamovil.data.models.LoginRequest
import com.example.farmaceuticamovil.data.models.LoginResponse
import com.example.farmaceuticamovil.data.models.ProductoResponse
import com.example.farmaceuticamovil.data.models.RegisterRequest
import com.example.farmaceuticamovil.data.models.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {
    @POST("login") // Cambia esto por tu endpoint real
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("register") // Cambia esto por tu endpoint real
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    // Agrega más endpoints aquí según necesites
    @GET("productos")  // CON /api/
    suspend fun getProductos(
        @Header("Authorization") token: String
    ): Response<ProductoResponse>

}