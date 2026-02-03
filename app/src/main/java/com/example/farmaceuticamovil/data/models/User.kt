package com.example.farmaceuticamovil.data.models

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("nombre")
    val nombre: String = "",

    @SerializedName("apellido")
    val apellido: String = "",

    @SerializedName("usuarioNombre")
    val usuarioNombre: String = "",

    @SerializedName("email")
    val email: String = "",

    @SerializedName("rol")
    val rol: String = "", // O usa enum si prefieres

    @SerializedName("telefono")
    val telefono: String? = null,

    @SerializedName("direccion")
    val direccion: String? = null,

    @SerializedName("ruc")
    val ruc: String? = null,

    @SerializedName("web")
    val web: String? = null,

    @SerializedName("imagen")
    val imagen: String? = null
)