package com.simulafin

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simulafin.clases.CredencialesHelper
import com.simulafin.clases.SesionUsuario

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        configurarCabecera()
        val usuario = findViewById<EditText>(R.id.etUsuario)
        val clave = findViewById<EditText>(R.id.etPassword)
        val db = CredencialesHelper(this)

        findViewById<Button>(R.id.btnIngresar).setOnClickListener {
            val nombre = usuario.text.toString().trim()
            val password = clave.text.toString()
            if (nombre.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Ingresa usuario y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            try {
                val id = db.iniciarSesion(nombre, password)
                if (id == 0L) {
                    Toast.makeText(this, "Usuario o contraseña incorrectos. Si es tu primer ingreso, regístrate", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                SesionUsuario.idUsuario = id
                SesionUsuario.usuarioActivo = db.nombreUsuario(id) ?: nombre
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } catch (e: Exception) {
                Log.e("SimulaFinUsuarios", "Error al iniciar sesión", e)
                Toast.makeText(this, "No se pudo verificar tu cuenta. Revisa el registro de errores", Toast.LENGTH_LONG).show()
            }
        }
    }
}
