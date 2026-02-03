// ui/viewmodels/CarritoViewModel.kt
package com.example.farmaceuticamovil.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.farmaceuticamovil.data.models.ProductoDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CarritoItem(
    val producto: ProductoDto,
    var cantidad: Int = 1
)

class CarritoViewModel : ViewModel() {
    private val _carritoItems = MutableStateFlow<List<CarritoItem>>(emptyList())
    val carritoItems: StateFlow<List<CarritoItem>> = _carritoItems.asStateFlow()

    private val _total = MutableStateFlow(0.0)
    val total: StateFlow<Double> = _total.asStateFlow()

    fun agregarProducto(producto: ProductoDto) {
        viewModelScope.launch {
            val items = _carritoItems.value.toMutableList()
            val existingItem = items.find { it.producto.id == producto.id }

            if (existingItem != null) {
                // Incrementar cantidad si ya existe
                existingItem.cantidad++
            } else {
                // Agregar nuevo producto
                items.add(CarritoItem(producto, 1))
            }

            _carritoItems.value = items
            calcularTotal()
        }
    }

    fun eliminarProducto(productoId: Int) {
        viewModelScope.launch {
            val items = _carritoItems.value.toMutableList()
            items.removeAll { it.producto.id == productoId }
            _carritoItems.value = items
            calcularTotal()
        }
    }

    fun actualizarCantidad(productoId: Int, nuevaCantidad: Int) {
        viewModelScope.launch {
            val items = _carritoItems.value.toMutableList()
            val item = items.find { it.producto.id == productoId }
            item?.cantidad = nuevaCantidad
            _carritoItems.value = items
            calcularTotal()
        }
    }

    fun vaciarCarrito() {
        viewModelScope.launch {
            _carritoItems.value = emptyList()
            _total.value = 0.0
        }
    }

    private fun calcularTotal() {
        var totalCalculado = 0.0
        _carritoItems.value.forEach { item ->
            totalCalculado += item.producto.precio * item.cantidad
        }
        _total.value = totalCalculado
    }

    fun getCantidadTotal(): Int {
        return _carritoItems.value.sumOf { it.cantidad }
    }
}