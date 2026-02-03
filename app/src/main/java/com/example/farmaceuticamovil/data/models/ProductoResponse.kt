package com.example.farmaceuticamovil.data.models
import com.google.gson.annotations.SerializedName
data class ProductoResponse(
    val success: Boolean,        // ← OBLIGATORIO
    val count: Int,              // ← OBLIGATORIO
    val data: List<ProductoDto>, // ← OBLIGATORIO
    val message: String? = null, // ← Opcional (para errores)
    val error: String? = null    // ← Opcional (para errores)
)

data class ProductoDto(
    @SerializedName("Id")
    val id: Int,

    @SerializedName("Nombre")
    val nombre: String,

    @SerializedName("Descripcion")
    val descripcion: String?,

    @SerializedName("Precio")
    val precio: Double,

    @SerializedName("StockTotal")
    val stockTotal: Int,

    @SerializedName("StockLocal")
    val stockLocal: Int,

    @SerializedName("StockDelivery")
    val stockDelivery: Int,

    @SerializedName("Codigo")
    val codigo: String?,

    @SerializedName("Imagen")
    val imagen: String?,  // ← TENÍAS "imagenUrl" pero la API manda "Imagen"

    @SerializedName("CategoriaId")
    val categoriaId: Int?,

    @SerializedName("CategoriaNombre")
    val categoriaNombre: String?,

    @SerializedName("SubCategoriaId")
    val subCategoriaId: Int?,

    @SerializedName("SubCategoriaNombre")
    val subCategoriaNombre: String?
)