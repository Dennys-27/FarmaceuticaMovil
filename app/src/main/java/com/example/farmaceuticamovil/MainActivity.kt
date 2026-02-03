package com.example.farmaceuticamovil

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.farmaceuticamovil.ui.screens.CarritoScreen
import com.example.farmaceuticamovil.ui.screens.ProductosScreen

import com.example.farmaceuticamovil.ui.theme.FarmaceuticaMovilTheme
import com.example.farmaceuticamovil.viewmodels.AuthViewModel
import com.example.farmaceuticamovil.ui.viewmodels.CarritoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FarmaceuticaMovilTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigator()
                }
            }
        }
    }
}

@Composable
fun AppNavigator(
    authViewModel: AuthViewModel = viewModel()
) {
    var showLogin by remember { mutableStateOf(true) }
    var showProductos by remember { mutableStateOf(false) }
    var showRegister by remember { mutableStateOf(false) }
    var showCarrito by remember { mutableStateOf(false) }  // ← NUEVO: estado para carrito
    var currentToken by remember { mutableStateOf("") }

    // ⭐⭐ UN SOLO CarritoViewModel para compartir entre Productos y Carrito ⭐⭐
    val sharedCarritoViewModel: CarritoViewModel = viewModel()

    when {
        showCarrito -> {
            // ⭐⭐ PANTALLA DE CARRITO ⭐⭐
            CarritoScreen(
                token = currentToken,
                onBackClick = {
                    showCarrito = false
                    showProductos = true
                },
                onProceedToCheckout = { token, total ->
                    println("💰 Pago procesado: S/ $total")
                    // Vaciar carrito después del pago
                    sharedCarritoViewModel.vaciarCarrito()
                    // Volver a productos
                    showCarrito = false
                    showProductos = true
                },
                // ⭐⭐ PASAR EL MISMO CarritoViewModel ⭐⭐
                carritoViewModel = sharedCarritoViewModel
            )
        }

        showProductos && currentToken.isNotEmpty() -> {
            // ⭐⭐ PANTALLA REAL DE PRODUCTOS ⭐⭐
            ProductosScreen(
                token = currentToken,
                onBackClick = {
                    showProductos = false
                    currentToken = ""
                    authViewModel.logout()
                    showLogin = true
                },
                // ⭐⭐ CAMBIADO: Ahora navega a la pantalla de carrito ⭐⭐
                onNavigateToCarrito = {
                    showProductos = false
                    showCarrito = true
                },
                // ⭐⭐ PASAR EL MISMO CarritoViewModel ⭐⭐
                carritoViewModel = sharedCarritoViewModel
            )
        }
        showRegister -> {
            // ⭐⭐ PANTALLA REAL DE REGISTRO ⭐⭐
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    // Después de registrar, volver al login
                    showRegister = false
                    showLogin = true
                },
                onBackClick = {
                    // Volver al login
                    showRegister = false
                    showLogin = true
                }
            )
        }
        else -> {
            // ⭐⭐ PANTALLA DE LOGIN ⭐⭐
            LoginScreen(
                onLoginSuccess = { token ->
                    println("✅ Token recibido: ${token.take(20)}...")
                    currentToken = token
                    showLogin = false
                    showProductos = true
                },
                onRegisterClick = {
                    // Ir a pantalla de registro REAL
                    showLogin = false
                    showRegister = true
                },
                onForgotPasswordClick = {
                    // Aquí luego irá recuperar contraseña
                    println("Navigate to forgot password")
                },
                authViewModel = authViewModel
            )
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AppNavigatorPreview() {
    FarmaceuticaMovilTheme {
        AppNavigator(
            authViewModel = AuthViewModel()
        )
    }
}