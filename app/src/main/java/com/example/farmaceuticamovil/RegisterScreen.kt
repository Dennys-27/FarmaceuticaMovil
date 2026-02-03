package com.example.farmaceuticamovil

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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

// Definimos los mismos colores de ProductosScreen y LoginScreen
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
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBackClick: () -> Unit,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    // Estados locales
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var ruc by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Para mostrar Snackbar de errores
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Observar el estado del registro desde ViewModel
    val registerState by authViewModel.registerState.collectAsStateWithLifecycle()

    // Mostrar alertas basadas en el estado
    LaunchedEffect(registerState) {
        when (registerState) {
            is com.example.farmaceuticamovil.viewmodels.AuthState.Success -> {
                onRegisterSuccess()
                authViewModel.resetRegisterState()
            }
            is com.example.farmaceuticamovil.viewmodels.AuthState.Error -> {
                val errorMessage = (registerState as com.example.farmaceuticamovil.viewmodels.AuthState.Error).message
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
    val isButtonEnabled = email.isNotBlank() &&
            username.isNotBlank() &&
            nombre.isNotBlank() &&
            apellido.isNotBlank() &&
            telefono.isNotBlank() &&
            direccion.isNotBlank() &&
            ruc.isNotBlank() &&
            password.length >= 6 &&
            registerState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading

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
                text = "Crea tu cuenta",
                fontSize = 16.sp,
                color = SurfaceWhite.copy(alpha = 0.9f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "Completa tus datos",
                fontSize = 14.sp,
                color = SurfaceWhite.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Card para el formulario
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 500.dp, max = 700.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                // Scroll para los campos
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Campo Nombre
                    Text(
                        text = "Nombre *",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ej: Juan", color = TextGray.copy(alpha = 0.5f)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Nombre",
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
                        enabled = registerState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                    )

                    // Campo Apellido
                    Text(
                        text = "Apellido *",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                    OutlinedTextField(
                        value = apellido,
                        onValueChange = { apellido = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ej: Pérez", color = TextGray.copy(alpha = 0.5f)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.PersonOutline,
                                contentDescription = "Apellido",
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
                        enabled = registerState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                    )

                    // Campo Usuario
                    Text(
                        text = "Nombre de usuario *",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ej: juanperez", color = TextGray.copy(alpha = 0.5f)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.AccountCircle,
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
                        enabled = registerState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                    )

                    // Campo Email
                    Text(
                        text = "Email *",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("ejemplo@correo.com", color = TextGray.copy(alpha = 0.5f)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = "Email",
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
                        enabled = registerState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                    )

                    // Campo Teléfono
                    Text(
                        text = "Teléfono *",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ej: 0987654321", color = TextGray.copy(alpha = 0.5f)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Phone,
                                contentDescription = "Teléfono",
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
                        enabled = registerState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                    )

                    // Campo Dirección
                    Text(
                        text = "Dirección *",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                    OutlinedTextField(
                        value = direccion,
                        onValueChange = { direccion = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ej: Av. Principal 123", color = TextGray.copy(alpha = 0.5f)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Home,
                                contentDescription = "Dirección",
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
                        enabled = registerState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                    )

                    // Campo RUC
                    Text(
                        text = "RUC *",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                    OutlinedTextField(
                        value = ruc,
                        onValueChange = { ruc = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ej: 1234567890123", color = TextGray.copy(alpha = 0.5f)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Badge,
                                contentDescription = "RUC",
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
                        enabled = registerState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                    )

                    // Campo Contraseña
                    Text(
                        text = "Contraseña *",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Mínimo 6 caracteres", color = TextGray.copy(alpha = 0.5f)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Contraseña",
                                tint = VelzonBlue
                            )
                        },
                        trailingIcon = {
                            TextButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.padding(end = 4.dp),
                                enabled = registerState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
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
                        enabled = registerState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                    )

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

                    // Botón Registrarse
                    Button(
                        onClick = {
                            println("DEBUG RegisterScreen: Botón presionado")
                            println("DEBUG RegisterScreen: Email: $email, Usuario: $username")

                            authViewModel.register(
                                email = email.trim(),
                                username = username.trim(),
                                nombre = nombre.trim(),
                                apellido = apellido.trim(),
                                telefono = telefono.trim(),
                                ruc = ruc.trim().takeIf { it.isNotBlank() },
                                direccion = direccion.trim().takeIf { it.isNotBlank() },
                                password = password
                            )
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
                        if (registerState is com.example.farmaceuticamovil.viewmodels.AuthState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = SurfaceWhite,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Registrarse",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Enlace a Login
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "¿Ya tienes cuenta? ",
                            fontSize = 14.sp,
                            color = TextGray.copy(alpha = 0.7f)
                        )
                        TextButton(
                            onClick = onBackClick,
                            modifier = Modifier.padding(0.dp),
                            enabled = registerState !is com.example.farmaceuticamovil.viewmodels.AuthState.Loading
                        ) {
                            Text(
                                text = "Iniciar Sesión",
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
        if (registerState is com.example.farmaceuticamovil.viewmodels.AuthState.Loading) {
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
                            text = "Registrando cuenta...",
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
fun RegisterScreenPreview() {
    FarmaceuticaMovilTheme {
        RegisterScreen(
            onRegisterSuccess = {},
            onBackClick = {},
            authViewModel = AuthViewModel()
        )
    }
}