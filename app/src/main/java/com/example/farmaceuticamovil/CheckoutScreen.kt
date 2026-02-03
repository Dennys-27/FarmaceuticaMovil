// ui/screens/CheckoutScreen.kt
package com.example.farmaceuticamovil.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.farmaceuticamovil.ui.viewmodels.CarritoViewModel

// Definimos los colores directamente aquí basados en la imagen
private val VelzonBlue = Color(0xFF2A5C9A)          // Azul principal de Velzon
private val VelzonLightBlue = Color(0xFF4A90E2)     // Azul claro
private val OfferGreen = Color(0xFF27AE60)          // Verde para "Envío Gratis" y disponible
private val OfferOrange = Color(0xFFF2994A)         // Naranja para "OFERTA"
private val WarningRed = Color(0xFFEB5757)          // Rojo para stock agotado
private val TextGray = Color(0xFF4F4F4F)            // Texto principal
private val LightGray = Color(0xFFF2F2F2)           // Fondo claro
private val SurfaceWhite = Color(0xFFFFFFFF)        // Fondo de tarjetas
private val SurfaceLightBlue = Color(0xFFE8F4FF)    // Fondo variante


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    token: String,
    total: Double,
    onBackClick: () -> Unit,
    onPaymentSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var paymentMethod by remember { mutableStateOf("Tarjeta de Crédito") }
    var cardNumber by remember { mutableStateOf("") }
    var cardHolder by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }

    val carritoViewModel: CarritoViewModel = viewModel()
    val carritoItems by carritoViewModel.carritoItems.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Finalizar Compra",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VelzonBlue,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Resumen del pedido
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "Resumen del Pedido",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextGray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    carritoItems.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${item.cantidad}x ${item.producto.nombre}",
                                color = TextGray,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "S/ ${String.format("%.2f", item.producto.precio * item.cantidad)}",
                                color = VelzonBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Total a Pagar:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextGray
                        )
                        Text(
                            "S/ ${String.format("%.2f", total)}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = VelzonBlue
                        )
                    }
                }
            }

            // Método de pago
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "Método de Pago",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextGray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Opciones de pago
                    listOf(
                        "Tarjeta de Crédito" to Icons.Default.CreditCard,
                        "PayPal" to Icons.Default.Payment,
                        "Transferencia Bancaria" to Icons.Default.AccountBalance
                    ).forEach { (method, icon) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = paymentMethod == method,
                                onClick = { paymentMethod = method }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                icon,
                                contentDescription = method,
                                tint = VelzonBlue
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(method, color = TextGray)
                        }
                    }
                }
            }

            // Detalles de tarjeta (si se selecciona tarjeta)
            if (paymentMethod == "Tarjeta de Crédito") {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Detalles de la Tarjeta",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextGray
                        )

                        OutlinedTextField(
                            value = cardNumber,
                            onValueChange = {
                                if (it.length <= 19) cardNumber = it
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Número de Tarjeta") },
                            placeholder = { Text("1234 5678 9012 3456") },
                            singleLine = true
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = cardHolder,
                                onValueChange = { cardHolder = it },
                                modifier = Modifier.weight(1f),
                                label = { Text("Titular de la Tarjeta") },
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = expiryDate,
                                onValueChange = {
                                    if (it.length <= 5) expiryDate = it
                                },
                                modifier = Modifier.weight(1f),
                                label = { Text("MM/AA") },
                                placeholder = { Text("12/25") },
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = cvv,
                            onValueChange = {
                                if (it.length <= 3) cvv = it
                            },
                            modifier = Modifier.fillMaxWidth(0.5f),
                            label = { Text("CVV") },
                            placeholder = { Text("123") },
                            singleLine = true
                        )
                    }
                }
            }

            // Botón de confirmar pago
            Button(
                onClick = {
                    // Aquí iría la lógica real de pago con el backend
                    // Por ahora, simulamos éxito
                    carritoViewModel.vaciarCarrito()
                    onPaymentSuccess()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OfferGreen,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                enabled = when (paymentMethod) {
                    "Tarjeta de Crédito" ->
                        cardNumber.isNotEmpty() &&
                                cardHolder.isNotEmpty() &&
                                expiryDate.isNotEmpty() &&
                                cvv.isNotEmpty()
                    else -> true
                }
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Confirmar pago",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirmar Pago")
            }
        }
    }
}