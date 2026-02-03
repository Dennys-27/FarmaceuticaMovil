// ui/screens/ProductosScreen.kt
package com.example.farmaceuticamovil.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.farmaceuticamovil.data.models.ProductoDto
import com.example.farmaceuticamovil.ui.viewmodels.ProductoUiState
import com.example.farmaceuticamovil.ui.viewmodels.ProductoViewModel
import androidx.compose.material3.AssistChipDefaults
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
fun ProductosScreen(
    token: String,
    onBackClick: () -> Unit,
    onNavigateToCarrito: () -> Unit,
    carritoViewModel: CarritoViewModel? = null,  // ← NUEVO: parámetro opcional para compartir ViewModel
    modifier: Modifier = Modifier
) {
    val viewModel: ProductoViewModel = viewModel()

    // ⭐⭐ CAMBIO IMPORTANTE: Usar el ViewModel que nos pasan O crear uno nuevo ⭐⭐
    val carritoVM = carritoViewModel ?: viewModel()

    val uiState by viewModel.uiState.collectAsState()
    val productos by viewModel.productos.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    val filteredProductos by viewModel.filteredProductos.collectAsState()
    val carritoItems by carritoVM.carritoItems.collectAsState()  // ← Usar carritoVM

    // Estado para filtros
    var showFilters by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedStockFilter by remember { mutableStateOf<String?>(null) }
    var sortByPrice by remember { mutableStateOf(false) }

    // Obtener categorías únicas
    val categorias = remember(productos) {
        productos.mapNotNull { it.categoriaNombre }.distinct()
    }

    // Cargar productos al iniciar
    LaunchedEffect(key1 = token) {
        if (productos.isEmpty()) {
            viewModel.loadProductos(token)
        }
    }

    // Cuando cambian los filtros, actualizar el ViewModel
    LaunchedEffect(selectedCategory, selectedStockFilter, sortByPrice) {
        viewModel.updateFilters(
            categoria = selectedCategory,
            stockFilter = selectedStockFilter,
            sortByPrice = sortByPrice
        )
    }

    // CALCULAR la cantidad total del carrito
    val cartCount by remember(carritoItems) {
        derivedStateOf {
            carritoItems.sumOf { it.cantidad }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Productos",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Atrás",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    // Indicador de sesión activa (token)
                    BadgedBox(
                        badge = {
                            Badge(
                                containerColor = OfferGreen
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Sesión activa",
                                    modifier = Modifier.size(8.dp),
                                    tint = Color.White
                                )
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Sesión activa",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Contador de carrito REAL
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge(
                                    containerColor = OfferOrange
                                ) {
                                    Text(
                                        cartCount.toString(),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    ) {
                        IconButton(
                            onClick = {
                                // Solo navega si hay productos en el carrito
                                if (cartCount > 0) {
                                    onNavigateToCarrito()
                                }
                            },
                            enabled = cartCount > 0
                        ) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = "Carrito",
                                tint = if (cartCount > 0) Color.White
                                else Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }

                    // Botón de filtros
                    IconButton(onClick = { showFilters = true }) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Filtros",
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
                .background(LightGray)
        ) {
            // Barra de búsqueda con icono
            OutlinedTextField(
                value = searchText,
                onValueChange = { viewModel.updateSearchText(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Buscar productos...", color = TextGray.copy(alpha = 0.6f)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = VelzonBlue
                    )
                },
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchText("") }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Limpiar",
                                tint = VelzonBlue
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VelzonBlue,
                    unfocusedBorderColor = TextGray.copy(alpha = 0.3f),
                    focusedLeadingIconColor = VelzonBlue,
                    unfocusedLeadingIconColor = TextGray.copy(alpha = 0.5f),
                    cursorColor = VelzonBlue,
                    focusedTextColor = TextGray,
                    unfocusedTextColor = TextGray
                )
            )

            // Chips de categorías activas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedCategory != null || selectedStockFilter != null || sortByPrice) {
                    AssistChip(
                        onClick = {
                            selectedCategory = null
                            selectedStockFilter = null
                            sortByPrice = false
                        },
                        label = {
                            Text(
                                "Limpiar filtros",
                                color = VelzonBlue
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Limpiar",
                                modifier = Modifier.size(16.dp),
                                tint = VelzonBlue
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = SurfaceLightBlue,
                            labelColor = VelzonBlue,
                            leadingIconContentColor = VelzonBlue
                        )
                    )
                }

                selectedCategory?.let { category ->
                    FilterChip(
                        selected = true,
                        onClick = { selectedCategory = null },
                        label = {
                            Text(
                                category,
                                color = Color.White
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Category,
                                contentDescription = "Categoría",
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = VelzonBlue,
                            labelColor = Color.White,
                            iconColor = Color.White,
                            selectedContainerColor = VelzonBlue,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )
                }

                if (sortByPrice) {
                    FilterChip(
                        selected = true,
                        onClick = { sortByPrice = false },
                        label = {
                            Text(
                                "Precio ↑",
                                color = Color.White
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Sort,
                                contentDescription = "Ordenar",
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = OfferGreen,
                            labelColor = Color.White,
                            iconColor = Color.White,
                            selectedContainerColor = OfferGreen,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )
                }
            }

            // Contador de resultados
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${filteredProductos.size} de ${productos.size} productos",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextGray.copy(alpha = 0.7f)
                )

                // Indicador de token activo
                if (token.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(OfferGreen)
                        )
                        Text(
                            text = "Sesión activa",
                            style = MaterialTheme.typography.labelSmall,
                            color = OfferGreen
                        )
                    }
                }
            }

            // Contenido principal
            when (uiState) {
                ProductoUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(color = VelzonBlue)
                            Text(
                                "Cargando productos...",
                                color = TextGray
                            )
                        }
                    }
                }

                is ProductoUiState.Error -> {
                    val error = (uiState as ProductoUiState.Error).message
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                Icons.Default.Error,
                                contentDescription = "Error",
                                modifier = Modifier.size(64.dp),
                                tint = WarningRed
                            )
                            Text(
                                text = "Error al cargar productos",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarningRed
                            )
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = TextGray
                            )

                            Button(
                                onClick = {
                                    viewModel.loadProductos(token)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VelzonBlue,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }
                }

                ProductoUiState.Success -> {
                    if (filteredProductos.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Icon(
                                    Icons.Default.SearchOff,
                                    contentDescription = "Sin resultados",
                                    modifier = Modifier.size(64.dp),
                                    tint = TextGray.copy(alpha = 0.4f)
                                )
                                Text(
                                    text = if (searchText.isEmpty() && selectedCategory == null && selectedStockFilter == null)
                                        "No hay productos disponibles"
                                    else "No se encontraron resultados",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextGray
                                )
                                if (searchText.isNotEmpty() || selectedCategory != null || selectedStockFilter != null) {
                                    TextButton(
                                        onClick = {
                                            viewModel.updateSearchText("")
                                            selectedCategory = null
                                            selectedStockFilter = null
                                            sortByPrice = false
                                        },
                                        colors = ButtonDefaults.textButtonColors(
                                            contentColor = VelzonBlue
                                        )
                                    ) {
                                        Text("Mostrar todos")
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 16.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = filteredProductos,
                                key = { it.id }
                            ) { producto ->
                                ProductoCard(
                                    producto = producto,
                                    // ⭐⭐ CAMBIO: Usar carritoVM en lugar de crear uno nuevo ⭐⭐
                                    onAddToCart = {
                                        carritoVM.agregarProducto(it)
                                    }
                                )
                            }
                        }
                    }
                }

                else -> {}
            }
        }
    }

    // Diálogo de filtros
    if (showFilters) {
        AlertDialog(
            onDismissRequest = { showFilters = false },
            title = {
                Text("Filtros", fontWeight = FontWeight.Bold, color = TextGray)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Filtro por categoría
                    Text("Categoría", style = MaterialTheme.typography.titleSmall, color = TextGray)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("Todas") }
                        )

                        categorias.forEach { categoria ->
                            FilterChip(
                                selected = selectedCategory == categoria,
                                onClick = { selectedCategory = categoria },
                                label = { Text(categoria) }
                            )
                        }
                    }

                    Divider(color = LightGray)

                    // Filtro por stock
                    Text("Stock", style = MaterialTheme.typography.titleSmall, color = TextGray)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Todos" to null, "Disponible" to "disponible", "Agotado" to "agotado")
                            .forEach { (label, value) ->
                                FilterChip(
                                    selected = selectedStockFilter == value,
                                    onClick = { selectedStockFilter = value },
                                    label = { Text(label) }
                                )
                            }
                    }

                    Divider(color = LightGray)

                    // Ordenamiento
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ordenar por precio", color = TextGray)
                        Switch(
                            checked = sortByPrice,
                            onCheckedChange = { sortByPrice = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = VelzonBlue,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = TextGray.copy(alpha = 0.3f)
                            )
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showFilters = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = VelzonBlue)
                ) {
                    Text("Aplicar")
                }
            },
            containerColor = SurfaceWhite
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductoCard(
    producto: ProductoDto,
    onAddToCart: (ProductoDto) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(12.dp),
                spotColor = TextGray.copy(alpha = 0.1f)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Fila superior: Nombre y categoría
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = producto.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    color = TextGray
                )

                producto.categoriaNombre?.let { categoria ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceLightBlue)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = categoria,
                            style = MaterialTheme.typography.labelSmall,
                            color = VelzonBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Descripción
            producto.descripcion?.let { descripcion ->
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Fila media: Código y stock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                producto.codigo?.let { codigo ->
                    Text(
                        text = "Cód: $codigo",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextGray.copy(alpha = 0.5f)
                    )
                }

                // Indicador de stock
                val stockColor = when {
                    producto.stockTotal > 10 -> OfferGreen
                    producto.stockTotal > 0 -> OfferOrange
                    else -> WarningRed
                }

                val stockText = when {
                    producto.stockTotal > 10 -> "Disponible"
                    producto.stockTotal > 0 -> "Stock bajo"
                    else -> "Agotado"
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(stockColor)
                    )
                    Text(
                        text = "$stockText (${producto.stockTotal})",
                        style = MaterialTheme.typography.bodySmall,
                        color = stockColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fila inferior: Precio y botón de compra
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Precio",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextGray.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "S/ ${String.format("%.2f", producto.precio)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = VelzonBlue
                    )
                }

                FilledTonalButton(
                    onClick = { onAddToCart(producto) },
                    enabled = producto.stockTotal > 0,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (producto.stockTotal > 0) VelzonBlue else TextGray.copy(alpha = 0.3f),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        Icons.Default.AddShoppingCart,
                        contentDescription = "Agregar al carrito",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Agregar")
                }
            }
        }
    }
}