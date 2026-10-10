package com.simulafin

object EgresosSesion {
    data class ItemVisual(var nombre: String, var saldo: Long)
    val items = ArrayList<ItemVisual>()
    fun limpiar() { items.clear() }
}
