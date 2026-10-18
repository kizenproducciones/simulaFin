package com.simulafin

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.simulafin.clases.BaseDatosHelper
import com.simulafin.clases.SesionUsuario
import com.simulafin.clases.presentaClave
import com.simulafin.clases.presentaPie
import java.io.File
import java.io.FileOutputStream

class RespaldoActivity : AppCompatActivity() {

    // Launcher para seleccionar un archivo de base de datos a cargar (donde elija el usuario)
    private val abrirArchivoLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val exito = cargaBdSim(uri.toString())
            if (exito) {
                Toast.makeText(this, "Base de datos cargada con éxito desde el archivo seleccionado", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Error al cargar la base de datos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Launcher para crear/guardar un archivo de respaldo en la ubicación elegida por el usuario
    private val crearArchivoLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri: Uri? ->
        if (uri != null) {
            val exito = copiarBdAUri(uri)
            if (exito) {
                Toast.makeText(this, "Respaldo guardado con éxito en la ubicación seleccionada", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Error al guardar el respaldo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?)  {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_respaldo)

        presentaPie("Gestor de Respaldo: Permite realizar copias de seguridad de la base de datos simulafin.db y recuperarlas.")

        val txvUsuarioActivo = findViewById<TextView>(R.id.txvUsuarioActivo)
        txvUsuarioActivo?.text = "Usuario: ${SesionUsuario.usuarioActivo}"

        val btnHome = findViewById<ImageView>(R.id.btnHome)
        btnHome?.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        val btnRespaldar = findViewById<Button>(R.id.btnRespaldar)
        val btnRecuperar = findViewById<Button>(R.id.btnRecuperar)
        val btnVaciaBaseDatos = findViewById<Button>(R.id.btnVaciaBaseDatos)

        // Botón Respaldar
        btnRespaldar.setOnClickListener {
            val opciones = arrayOf(
                "Guardar en Descargas (por defecto)",
                "Respaldar limpio (Vaciando BD primero)",
                "Elegir ubicación..."
            )
            AlertDialog.Builder(this)
                .setTitle("Gestor de Respaldo")
                .setItems(opciones) { _, which ->
                    val dbHelper = BaseDatosHelper(this)
                    val cantUsuarios = dbHelper.obtenerCantidadUsuarios()
                    when (which) {
                        0 -> {
                            val exito = respaldaBDSim("")
                            if (exito) {
                                Toast.makeText(this, "Respaldo guardado. Usuarios en BD: $cantUsuarios", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this, "Error al crear el respaldo", Toast.LENGTH_SHORT).show()
                            }
                        }
                        1 -> {
                            mostrarDialogPasswordAdmin {
                                dbHelper.vaciarTodaLaBaseDatos()
                                val cantUsuariosDespues = dbHelper.obtenerCantidadUsuarios()
                                val exito = respaldaBDSim("")
                                if (exito) {
                                    Toast.makeText(this, "BD vaciada. Usuarios en BD: $cantUsuariosDespues", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(this, "Error al guardar el respaldo limpio", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        2 -> {
                            crearArchivoLauncher.launch("simulafin_backup.db")
                        }
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        // Botón Vaciar Base de Datos
        btnVaciaBaseDatos.setOnClickListener {
            mostrarDialogPasswordAdmin {
                val dbHelper = BaseDatosHelper(this)
                dbHelper.vaciarTodaLaBaseDatos()
                val cantUsuariosDespues = dbHelper.obtenerCantidadUsuarios()
                Toast.makeText(this, "Base de datos vaciada con éxito. Usuario activo '${SesionUsuario.usuarioActivo}' conservado como administrador (Total usuarios: $cantUsuariosDespues)", Toast.LENGTH_LONG).show()
            }
        }

        // Botón Cargar / Recuperar
        btnRecuperar.setOnClickListener {
            val opciones = arrayOf(
                "Cargar desde Descargas (por defecto)",
                "Generar y Cargar baseDatosTest1.db (Casos de Prueba)",
                "Elegir archivo..."
            )
            AlertDialog.Builder(this)
                .setTitle("Cargar / Recuperar Base de Datos")
                .setItems(opciones) { _, which ->
                    val dbHelper = BaseDatosHelper(this)
                    when (which) {
                        0 -> {
                            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                                ?: getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                            val archivoDescargas = File(downloadsDir, "simulafin_backup.db")

                            if (archivoDescargas.exists()) {
                                val exito = cargaBdSim(archivoDescargas.absolutePath)
                                if (exito) {
                                    Toast.makeText(this, "Base de datos cargada con éxito desde Descargas", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(this, "Error al cargar la base de datos desde Descargas", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(this, "No se encontró el archivo 'simulafin_backup.db' en Descargas", Toast.LENGTH_LONG).show()
                            }
                        }
                        1 -> {
                            val exito = dbHelper.generaBaseDatosTest1()
                            if (exito) {
                                Toast.makeText(this, "Base de datos 'baseDatosTest1.db' generada y cargada con éxito con los 5 casos de prueba", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this, "Error al generar baseDatosTest1.db", Toast.LENGTH_SHORT).show()
                            }
                        }
                        2 -> {
                            abrirArchivoLauncher.launch(arrayOf("*/*"))
                        }
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    /**
     * Función respaldaBDSim: Copia la base de datos simulafin.db hacia la rutaFin especificada.
     * Si rutaFin está vacía, guarda por defecto en la carpeta de Descargas (Downloads).
     */
    fun respaldaBDSim(rutaFin: String): Boolean {
        return try {
            val dbFile = getDatabasePath(BaseDatosHelper.DATABASE_NAME)
            if (!dbFile.exists()) {
                val helper = BaseDatosHelper(this)
                helper.writableDatabase.close()
            }

            val archivoDestino = if (rutaFin.isNotEmpty()) {
                File(rutaFin)
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    ?: getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                File(downloadsDir, "simulafin_backup.db")
            }

            archivoDestino.parentFile?.mkdirs()
            dbFile.copyTo(archivoDestino, overwrite = true)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Función cargaBdSim: Restaura/Carga la base de datos simulafin.db desde la rutaOrigen especificada.
     * Soporta rutas de archivos locales o URIs (content://).
     */
    fun cargaBdSim(rutaOrigen: String): Boolean {
        return try {
            val dbDestino = getDatabasePath(BaseDatosHelper.DATABASE_NAME)
            dbDestino.parentFile?.mkdirs()

            if (rutaOrigen.startsWith("content://")) {
                val uri = Uri.parse(rutaOrigen)
                contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dbDestino).use { output ->
                        input.copyTo(output)
                    }
                } ?: return false
            } else {
                val archivoOrigen = File(rutaOrigen)
                if (!archivoOrigen.exists()) return false
                archivoOrigen.copyTo(dbDestino, overwrite = true)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Copia la base de datos actual simulafin.db directamente a una URI de archivo elegida por el usuario.
     */
    private fun copiarBdAUri(uriDestino: Uri): Boolean {
        return try {
            val dbFile = getDatabasePath(BaseDatosHelper.DATABASE_NAME)
            if (!dbFile.exists()) {
                val helper = BaseDatosHelper(this)
                helper.writableDatabase.close()
            }
            contentResolver.openOutputStream(uriDestino)?.use { output ->
                dbFile.inputStream().use { input ->
                    input.copyTo(output)
                }
            } ?: return false
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun mostrarDialogPasswordAdmin(onValid: () -> Unit) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Autorización de Administrador")
        builder.setMessage("Ingrese la contraseña de administrador para continuar:")

        val input = EditText(this).apply {
            hint = "Contraseña de admin"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            setPadding(50, 30, 50, 30)
            presentaClave()
        }
        builder.setView(input)

        builder.setPositiveButton("Verificar") { dialog, _ ->
            val password = input.text.toString().trim()
            val dbHelper = BaseDatosHelper(this)
            if (dbHelper.verificarPasswordAdmin(password)) {
                dialog.dismiss()
                onValid()
            } else {
                Toast.makeText(this, "Contraseña de administrador incorrecta", Toast.LENGTH_SHORT).show()
            }
        }

        builder.setNegativeButton("Cancelar") { dialog, _ ->
            dialog.cancel()
        }

        builder.show()
    }
}
