package com.simulafin

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simulafin.clases.CredencialesHelper
import com.simulafin.clases.SesionUsuario

class PerfilActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)
        configurarCabecera()
        val id = SesionUsuario.idUsuario
        if (id <= 0L) {
            Toast.makeText(this, "Inicia sesión para modificar tu perfil", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val nombre = findViewById<EditText>(R.id.etPerfilNombre)
        val actual = findViewById<EditText>(R.id.etPerfilActual)
        val nueva = findViewById<EditText>(R.id.etPerfilNueva)
        val confirmar = findViewById<EditText>(R.id.etPerfilConfirmar)
        val db = CredencialesHelper(this)
        nombre.setText(SesionUsuario.usuarioActivo)

        findViewById<Button>(R.id.btnGuardarPerfil).setOnClickListener {
            val nombreNuevo = nombre.text.toString().trim()
            val claveActual = actual.text.toString()
            val claveNueva = nueva.text.toString()
            val confirmacion = confirmar.text.toString()
            if (nombreNuevo.isEmpty()) {
                nombre.error = "Ingresa un nombre de usuario"
                return@setOnClickListener
            }
            if (claveActual.isEmpty()) {
                actual.error = "Escribe tu contraseña actual"
                return@setOnClickListener
            }
            if (claveNueva.isNotEmpty() && claveNueva.length < 8) {
                nueva.error = "La nueva contraseña debe tener al menos 8 caracteres"
                return@setOnClickListener
            }
            if (claveNueva != confirmacion) {
                confirmar.error = "Las contraseñas nuevas no coinciden"
                return@setOnClickListener
            }
            try {
                if (!db.comprobarClaveActual(id, claveActual)) {
                    actual.error = "Contraseña actual incorrecta"
                    return@setOnClickListener
                }
                if (db.existeNombreUsuario(nombreNuevo, id)) {
                    nombre.error = "Ese nombre de usuario ya está registrado"
                    return@setOnClickListener
                }
                val claveParaGuardar = if (claveNueva.isEmpty()) null else claveNueva
                if (db.actualizarPerfil(id, nombreNuevo, claveParaGuardar)) {
                    SesionUsuario.usuarioActivo = nombreNuevo
                    Toast.makeText(this, "Perfil actualizado", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "No se pudo actualizar el perfil", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e("SimulaFinUsuarios", "Error al actualizar el perfil", e)
                Toast.makeText(this, "Error al actualizar el perfil. Revisa Logcat", Toast.LENGTH_LONG).show()
            }
        }
    }
}
