package com.simulafin

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simulafin.clases.CredencialesHelper

class RegistroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)
        configurarCabecera()

        val usuario = findViewById<EditText>(R.id.etNombreUsuario)
        val clave = findViewById<EditText>(R.id.etClaveUsuario)
        val repetir = findViewById<EditText>(R.id.etRepetirClave)
        val db = CredencialesHelper(this)

        findViewById<Button>(R.id.btnRegistrar).setOnClickListener {
            val nombre = usuario.text.toString().trim()
            val password = clave.text.toString()
            val confirmacion = repetir.text.toString()
            if (nombre.isEmpty()) {
                usuario.error = "Ingresa un nombre de usuario"
                return@setOnClickListener
            }
            if (password.length < 8) {
                clave.error = "La contraseña debe tener al menos 8 caracteres"
                return@setOnClickListener
            }
            if (password != confirmacion) {
                repetir.error = "Las contraseñas no coinciden"
                return@setOnClickListener
            }
            try {
                if (db.existeNombreUsuario(nombre)) {
                    usuario.error = "Este nombre de usuario ya existe"
                    return@setOnClickListener
                }
                if (db.registrarUsuario(nombre, password)) {
                    Toast.makeText(this, "Usuario registrado. Ahora puedes ingresar", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "No fue posible registrar el usuario", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e("SimulaFinUsuarios", "Error en registro", e)
                Toast.makeText(this, "Error al guardar el usuario. Revisa Logcat", Toast.LENGTH_LONG).show()
            }
        }
    }
}
