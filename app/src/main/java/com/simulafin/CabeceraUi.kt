package com.simulafin

import android.content.Intent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.simulafin.clases.SesionUsuario

/** Configura los botones de regreso y cierre de sesión de las pantallas existentes. */
fun AppCompatActivity.configurarCabecera() {
    findViewById<View>(R.id.btnVolver)?.setOnClickListener { finish() }
    findViewById<View>(R.id.btnCerrarSesion)?.setOnClickListener {
        CuentasSesion.limpiar()
        EgresosSesion.limpiar()
        SimulacionesSesion.guardadas.clear()
        SesionUsuario.usuarioActivo = "Usuario Activo"
        SesionUsuario.idUsuario = 0L
        val bienvenida = Intent(this, BienvenidaActivity::class.java)
        bienvenida.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(bienvenida)
        finish()
    }
}
