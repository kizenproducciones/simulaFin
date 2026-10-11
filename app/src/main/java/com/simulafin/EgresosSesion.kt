package com.simulafin

object EgresosSesion {
    data class ItemVisual(var nombre: String)
    val items = ArrayList<ItemVisual>()
    fun limpiar() { items.clear() }
}
