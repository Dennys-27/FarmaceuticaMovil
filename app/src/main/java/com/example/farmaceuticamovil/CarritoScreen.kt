// ui/screens/CarritoScreen.kt
package com.example.farmaceuticamovil.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.farmaceuticamovil.ui.viewmodels.CarritoItem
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
fun CarritoScreen(
    token: String,
    onBackClick: () -> Unit,
    onProceedToCheckout: (String, Double) -> Unit,
    carritoViewModel: CarritoViewModel? = null,  // ← NUEVO: parámetro opcional para compartir ViewModel
    modifier: Modifier = Modifier
) {
    // ⭐⭐ CAMBIO IMPORTANTE: Usar el ViewModel que nos pasan O crear uno nuevo ⭐⭐
    val carritoVM = carritoViewModel ?: viewModel()

    val carritoItems by carritoVM.carritoItems.collectAsState()
    val total by carritoVM.total.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Carrito de Compras",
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
        },
        bottomBar = {
            if (carritoItems.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 8.dp),
                    color = SurfaceWhite
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Total:",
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

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { onProceedToCheckout(token, total) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VelzonBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                Icons.Default.ShoppingCartCheckout,
                                contentDescription = "Proceder a pago",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Proceder al Pago")
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        if (carritoItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        Icons.Default.ShoppingCart,
                        contentDescription = "Carrito vacío",
                        modifier = Modifier.size(80.dp),
                        tint = TextGray.copy(alpha = 0.3f)
                    )
                    Text(
                        "Tu carrito está vacío",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextGray
                    )
                    Text(
                        "Agrega productos desde la pantalla de productos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = carritoItems,
                    key = { it.producto.id }
                ) { item ->
                    CarritoItemCard(
                        item = item,
                        onUpdateCantidad = { nuevaCantidad ->
                            // ⭐⭐ CAMBIO: Usar carritoVM ⭐⭐
                            carritoVM.actualizarCantidad(item.producto.id, nuevaCantidad)
                        },
                        onRemove = {
                            // ⭐⭐ CAMBIO: Usar carritoVM ⭐⭐
                            carritoVM.eliminarProducto(item.producto.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CarritoItemCard(
    item: CarritoItem,
    onUpdateCantidad: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Información del producto
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.producto.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextGray,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "S/ ${String.format("%.2f", item.producto.precio)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VelzonBlue,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Contador de cantidad
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (item.cantidad > 1) {
                                onUpdateCantidad(item.cantidad - 1)
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Reducir cantidad",
                            tint = VelzonBlue
                        )
                    }

                    Text(
                        text = item.cantidad.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextGray,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    IconButton(
                        onClick = { onUpdateCantidad(item.cantidad + 1) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Aumentar cantidad",
                            tint = VelzonBlue
                        )
                    }
                }
            }

            // Subtotal y botón eliminar
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "S/ ${String.format("%.2f", item.producto.precio * item.cantidad)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = VelzonBlue
                )

                Spacer(modifier = Modifier.height(8.dp))

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar producto",
                        tint = WarningRed
                    )
                }
            }
        }
    }
}