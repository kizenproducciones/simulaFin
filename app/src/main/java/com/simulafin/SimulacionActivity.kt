package com.simulafin

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.simulafin.clases.SesionUsuario
import com.simulafin.interfaces.OnSimulacionDatosListener

class SimulacionActivity : AppCompatActivity(), OnSimulacionDatosListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simulacion)
        configurarCabecera()

        val txvUsuarioActivo = findViewById<TextView>(R.id.txvUsuarioActivo)
        txvUsuarioActivo?.text = "Usuario: ${SesionUsuario.usuarioActivo}"
    }

    override fun onDatosSimulacionIngresados(totalGastos: Long) {
        // Método de la interfaz OnSimulacionDatosListener para comunicar el total entre Fragments
    }
}
