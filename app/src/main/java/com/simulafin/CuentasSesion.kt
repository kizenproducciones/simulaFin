package com.simulafin

/** Cuentas de la sesión de diseño; no modifica el esquema de la base de datos. */
object CuentasSesion {
    data class CuentaVisual(var nombre: String, var saldo: Long)
    val cuentas = ArrayList<CuentaVisual>()
    fun limpiar() { cuentas.clear() }
}
