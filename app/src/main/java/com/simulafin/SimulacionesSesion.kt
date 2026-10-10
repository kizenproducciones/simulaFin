package com.simulafin

object SimulacionesSesion {
    data class Resultado(
        val nombre: String, val cuenta: String, val monto: Long,
        val gastos: Long, val items: ArrayList<String>, val fecha: Long = System.currentTimeMillis()
    )
    val guardadas = ArrayList<Resultado>()
}
