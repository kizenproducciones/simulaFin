package com.simulafin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.simulafin.clases.SesionUsuario

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        configurarCabecera()

        val txvUsuarioActivo = findViewById<TextView>(R.id.txvUsuarioActivo)
        txvUsuarioActivo?.text = "Hola, ${SesionUsuario.usuarioActivo}"

        val btnSimulaciones = findViewById<Button>(R.id.btnSimulaciones)
        findViewById<Button>(R.id.btnConsultarSimulaciones).setOnClickListener {
            startActivity(Intent(this, ConsultaSimulacionesActivity::class.java))
        }

        val btnCuentas = findViewById<Button>(R.id.btnCuentas)
        val btnItems = findViewById<Button>(R.id.btnItems)
        val btnRespaldo = findViewById<Button>(R.id.btnRespaldo)
        findViewById<Button>(R.id.btnPerfil).setOnClickListener {
            startActivity(Intent(this, PerfilActivity::class.java))
        }

        btnSimulaciones.setOnClickListener {
            val intent = Intent(this, InputSimCuentaActivity::class.java)
            startActivity(intent)
        }

        btnCuentas.setOnClickListener {
            val intent = Intent(this, CuentasActivity::class.java)
            startActivity(intent)
        }

        btnItems.setOnClickListener {
            val intent = Intent(this, ItemsActivity::class.java)
            startActivity(intent)
        }


        btnRespaldo.setOnClickListener {
            val intent = Intent(this, RespaldoActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        findViewById<TextView>(R.id.txvUsuarioActivo).text = "Hola, ${SesionUsuario.usuarioActivo}"
    }
}
