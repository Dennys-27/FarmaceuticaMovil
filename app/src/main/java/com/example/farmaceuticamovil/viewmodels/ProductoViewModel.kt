// ui/viewmodels/ProductoViewModel.kt - VERSIÓN CORREGIDA
package com.example.farmaceuticamovil.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.farmaceuticamovil.data.models.ProductoDto
import com.example.farmaceuticamovil.data.repository.ProductoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Estados
sealed class ProductoUiState {
    object Idle : ProductoUiState()
    object Loading : ProductoUiState()
    object Success : ProductoUiState()
    data class Error(val message: String) : ProductoUiState()
}

class ProductoViewModel : ViewModel() {
    private val repository = ProductoRepository()

    // Estados
    private val _uiState = MutableStateFlow<ProductoUiState>(ProductoUiState.Idle)
    val uiState: StateFlow<ProductoUiState> = _uiState.asStateFlow()

    // Lista de productos
    private val _productos = MutableStateFlow<List<ProductoDto>>(emptyList())
    val productos: StateFlow<List<ProductoDto>> = _productos.asStateFlow()

    // Búsqueda
    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()

    // Filtros
    private val _selectedCategory = MutableStateFlow<String?>(null)
    private val _selectedStockFilter = MutableStateFlow<String?>(null)
    private val _sortByPrice = MutableStateFlow(false)

    // ⭐⭐ PRODUCTOS FILTRADOS COMO FLOW ⭐⭐
    val filteredProductos: StateFlow<List<ProductoDto>> = combine(
        _productos,
        _searchText,
        _selectedCategory,
        _selectedStockFilter,
        _sortByPrice
    ) { productos, search, categoria, stockFilter, sortPrice ->
        var result = productos

        // 1. Filtro por búsqueda
        if (search.isNotEmpty()) {
            val query = search.lowercase()
            result = result.filter { producto ->
                producto.nombre.lowercase().contains(query) ||
                        producto.descripcion?.lowercase()?.contains(query) == true ||
                        producto.codigo?.lowercase()?.contains(query) == true ||
                        producto.categoriaNombre?.lowercase()?.contains(query) == true
            }
        }

        // 2. Filtro por categoría
        categoria?.let { cat ->
            result = result.filter { it.categoriaNombre == cat }
        }

        // 3. Filtro por stock
        stockFilter?.let { filter ->
            result = when (filter) {
                "disponible" -> result.filter { it.stockTotal > 0 }
                "agotado" -> result.filter { it.stockTotal <= 0 }
                else -> result
            }
        }

        // 4. Ordenar por precio
        if (sortPrice) {
            result = result.sortedBy { it.precio }
        }

        result
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Token
    private var currentToken: String = ""

    // ⭐⭐ CARGAR PRODUCTOS ⭐⭐
    fun loadProductos(token: String) {
        currentToken = token
        viewModelScope.launch {
            _uiState.value = ProductoUiState.Loading

            val result = repository.getProductos(token)

            when {
                result.isSuccess -> {
                    val response = result.getOrNull()
                    if (response?.success == true) {
                        // ⭐⭐ IMPORTANTE: Aquí asignas los productos de la API ⭐⭐
                        _productos.value = response.data ?: emptyList()
                        _uiState.value = ProductoUiState.Success
                    } else {
                        _uiState.value = ProductoUiState.Error(
                            response?.message ?: "Error al cargar productos"
                        )
                    }
                }
                result.isFailure -> {
                    _uiState.value = ProductoUiState.Error(
                        result.exceptionOrNull()?.message ?: "Error de conexión"
                    )
                }
            }
        }
    }

    // ⭐⭐ ACTUALIZAR BÚSQUEDA ⭐⭐
    fun updateSearchText(query: String) {
        _searchText.value = query
    }

    // ⭐⭐ ACTUALIZAR FILTROS ⭐⭐
    fun updateFilters(categoria: String? = null, stockFilter: String? = null, sortByPrice: Boolean = false) {
        _selectedCategory.value = categoria
        _selectedStockFilter.value = stockFilter
        _sortByPrice.value = sortByPrice
    }

    // ⭐⭐ REFRESCAR ⭐⭐
    fun refresh() {
        if (currentToken.isNotEmpty()) {
            loadProductos(currentToken)
        }
    }
}