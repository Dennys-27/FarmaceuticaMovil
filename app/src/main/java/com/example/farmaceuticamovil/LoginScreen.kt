package com.example.farmaceuticamovil

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.farmaceuticamovil.ui.theme.FarmaceuticaMovilTheme
import com.example.farmaceuticamovil.viewmodels.AuthViewModel
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.launch

// Definimos los mismos colores de ProductosScreen
private val VelzonBlue = Color(0xFF2A5C9A)          // Azul principal de Velzon
private val VelzonLightBlue = Color(0xFF4A90E2)     // Azul claro
private val OfferGreen = Color(0xFF27AE60)          // Verde para validaciones
private val WarningRed = Color(0xFFEB5757)          // Rojo para errores
private val TextGray = Color(0xFF4F4F4F)            // Texto principal
private val LightGray = Color(0xFFF2F2F2)           // Fondo claro
private val SurfaceWhite = Color(0xFFFFFFFF)        // Fondo de tarjetas
private val SurfaceLightBlue = Color(0xFFE8F4FF)    // Fondo variante

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (token: String) -> Unit,
    onRegisterClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    // Estados locales
    var username by remember { mutableStateOf("franco123") }
    var password by remember { mutableStateOf("Farmacia123*") }
    var rememberMe by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    // Para mostrar Snackbar de errores
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Observar el estado del login desde ViewModel
    val loginState by authViewModel.loginState.collectAsStateWithLifecycle()

    // Mostrar alertas basadas en el estado
    LaunchedEffect(loginState) {
        when (loginState) {
            is com.example.farmaceuticamovil.viewmodels.AuthState.Success -> {
                val token = authViewModel.getBearerToken()
                if (token.isNotEmpty()) {
                    println("✅ Login exitoso, token obtenido: ${token.take(30)}...")
                    onLoginSuccess(token)
                } else {
                    println("⚠️ Login exitoso pero token vacío")
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            message = "Error: No se pudo obtener token",
                            duration = SnackbarDuration.Short
                        )
                    }
                }
                authViewModel.resetLoginState()
            }
            is com.example.farmaceuticamovil.viewmodels.AuthState.Error -> {
                val errorMessage = (loginState as com.example.farmaceuticamovil.viewmodels.AuthState.Error).message
                snackbarHostState.showSnackbar(
                    message = errorMessage,
                    duration = SnackbarDuration.Short
                )
            }
            else -> {}
        }
    }

    // Validaciones locales
    val hasUpperCase = remember(password) { password.any { it.isUpperCase() } }
    val hasNumber = remember(password) { password.any { it.isDigit() } }
    val hasSpecialChar = remember(password) {
        password.any { it in "!@#$%^&*()_+-=[]{}|;:,.<>?" }
    }

    // Validar si se puede habilitar el botón
    val isButtonEnabled = username.isNotBlank() &&
            password.length >= 6 &&
            loginState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading

    // Gradiente usando los colores azules de Velzon
    val gradient = Brush.verticalGradient(
        colors = listOf(
            VelzonBlue,
            VelzonLightBlue
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = gradient)
    ) {
        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo/Header
            Card(
                modifier = Modifier
                    .width(120.dp)
                    .height(120.dp)
                    .padding(bottom = 32.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SurfaceWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "V",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = VelzonBlue
                    )
                }
            }

            // Título
            Text(
                text = "VELZON",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = SurfaceWhite,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Text(
                text = "Bienvenido a Nuestro Sistema",
                fontSize = 16.sp,
                color = SurfaceWhite.copy(alpha = 0.9f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "Ingresa a tu Farmacia.",
                fontSize = 14.sp,
                color = SurfaceWhite.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Card para el formulario
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    // Campo Usuario
                    Text(
                        text = "Usuario",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ingresa tu usuario", color = TextGray.copy(alpha = 0.5f)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Usuario",
                                tint = VelzonBlue
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VelzonBlue,
                            unfocusedBorderColor = TextGray.copy(alpha = 0.3f),
                            focusedLabelColor = VelzonBlue,
                            unfocusedLabelColor = TextGray,
                            focusedLeadingIconColor = VelzonBlue,
                            unfocusedLeadingIconColor = TextGray.copy(alpha = 0.5f),
                            cursorColor = VelzonBlue,
                            focusedTextColor = TextGray,
                            unfocusedTextColor = TextGray
                        ),
                        shape = RoundedCornerShape(12.dp),
                        enabled = loginState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Campo Contraseña
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Contraseña",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextGray
                        )

                        TextButton(
                            onClick = onForgotPasswordClick,
                            modifier = Modifier.padding(0.dp),
                            enabled = loginState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                        ) {
                            Text(
                                text = "¿Olvidaste tu contraseña?",
                                fontSize = 12.sp,
                                color = VelzonBlue
                            )
                        }
                    }

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ingresa tu contraseña", color = TextGray.copy(alpha = 0.5f)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Contraseña",
                                tint = VelzonBlue
                            )
                        },
                        trailingIcon = {
                            TextButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.padding(end = 4.dp),
                                enabled = loginState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                            ) {
                                Text(
                                    text = if (passwordVisible) "OCULTAR" else "MOSTRAR",
                                    fontSize = 12.sp,
                                    color = VelzonBlue
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VelzonBlue,
                            unfocusedBorderColor = TextGray.copy(alpha = 0.3f),
                            focusedLabelColor = VelzonBlue,
                            unfocusedLabelColor = TextGray,
                            focusedLeadingIconColor = VelzonBlue,
                            unfocusedLeadingIconColor = TextGray.copy(alpha = 0.5f),
                            focusedTrailingIconColor = VelzonBlue,
                            unfocusedTrailingIconColor = TextGray.copy(alpha = 0.5f),
                            cursorColor = VelzonBlue,
                            focusedTextColor = TextGray,
                            unfocusedTextColor = TextGray
                        ),
                        shape = RoundedCornerShape(12.dp),
                        enabled = loginState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Validaciones de contraseña
                    Column(
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Text(
                            text = "• Al menos una mayúscula ${if (hasUpperCase) "✓" else "✗"}",
                            fontSize = 12.sp,
                            color = if (hasUpperCase) OfferGreen else TextGray.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "• Al menos un número ${if (hasNumber) "✓" else "✗"}",
                            fontSize = 12.sp,
                            color = if (hasNumber) OfferGreen else TextGray.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "• Al menos un signo especial ${if (hasSpecialChar) "✓" else "✗"}",
                            fontSize = 12.sp,
                            color = if (hasSpecialChar) OfferGreen else TextGray.copy(alpha = 0.5f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Checkbox Recuérdame
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = VelzonBlue,
                                uncheckedColor = TextGray.copy(alpha = 0.3f),
                                checkmarkColor = SurfaceWhite
                            ),
                            enabled = loginState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                        )
                        Text(
                            text = "Recuérdame",
                            fontSize = 14.sp,
                            color = TextGray,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Línea divisoria
                    Divider(
                        color = LightGray,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Botón Iniciar Sesión
                    Button(
                        onClick = {
                            println("DEBUG LoginScreen: Botón presionado")
                            println("DEBUG LoginScreen: Usuario: $username, Contraseña: $password")
                            authViewModel.login(username, password)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VelzonBlue,
                            contentColor = SurfaceWhite,
                            disabledContainerColor = VelzonBlue.copy(alpha = 0.5f),
                            disabledContentColor = SurfaceWhite.copy(alpha = 0.5f)
                        ),
                        enabled = isButtonEnabled
                    ) {
                        if (loginState is com.example.farmaceuticamovil.viewmodels.AuthState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = SurfaceWhite,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Iniciar Sesión",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Enlace a Registro
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "¿No tienes cuenta? ",
                            fontSize = 14.sp,
                            color = TextGray.copy(alpha = 0.7f)
                        )
                        TextButton(
                            onClick = onRegisterClick,
                            modifier = Modifier.padding(0.dp),
                            enabled = loginState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                        ) {
                            Text(
                                text = "Registrarse",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = VelzonBlue
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Texto de pie
            Text(
                text = "© 2024 Farmacéutica Móvil. Todos los derechos reservados.",
                fontSize = 12.sp,
                color = SurfaceWhite.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // Snackbar para mostrar errores - VERSIÓN CORREGIDA
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) { snackbarData ->
            Snackbar(
                snackbarData = snackbarData,
                modifier = Modifier.padding(16.dp),
                containerColor = WarningRed,
                contentColor = SurfaceWhite,
                actionColor = SurfaceWhite,
                dismissActionContentColor = SurfaceWhite.copy(alpha = 0.8f),
                shape = RoundedCornerShape(8.dp)
            )
        }

        // Overlay de loading
        if (loginState is com.example.farmaceuticamovil.viewmodels.AuthState.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(color = VelzonBlue)
                        Text(
                            text = "Iniciando sesión...",
                            color = TextGray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    FarmaceuticaMovilTheme {
        LoginScreen(
            onLoginSuccess = { token -> println("Preview: Token recibido") },
            onRegisterClick = {},
            onForgotPasswordClick = {},
            authViewModel = AuthViewModel()
        )
    }
}