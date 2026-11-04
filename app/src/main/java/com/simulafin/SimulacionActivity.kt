package com.simulafin

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
<<<<<<< HEAD
=======
import android.widget.EditText
>>>>>>> 3a5c600 (VERSION MEJORADA detlles correjidos en sintesis renombra sim)
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.simulafin.clases.BaseDatosHelper
import com.simulafin.clases.SesionUsuario
import com.simulafin.clases.presentaPie
import com.simulafin.controller.GuardarSimulacionCommand
import com.simulafin.controller.GuardarSimulacionResultado
import com.simulafin.controller.SimulacionController
import com.simulafin.data.SQLiteSimulacionRepository
import com.simulafin.domain.DetalleSimulacionEntrada
import com.simulafin.fragments.SimulacionInputFragment
import com.simulafin.fragments.SimulacionOutputFragment
import com.simulafin.interfaces.OnSimulacionDatosListener
import com.simulafin.interfaces.SimulacionControllerProvider
import java.io.File
import java.io.FileOutputStream

class SimulacionActivity : AppCompatActivity(), OnSimulacionDatosListener, SimulacionControllerProvider {

    private lateinit var simulacionController: SimulacionController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        simulacionController = SimulacionController(
            SQLiteSimulacionRepository(BaseDatosHelper(this))
        )
        setContentView(R.layout.activity_simulacion)

        findViewById<ImageView>(R.id.btnVolverAnterior).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        presentaPie("Vista de síntesis interactiva combinando entradas de datos y salida gráfica mediante Fragments.")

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
    }

    override fun getSimulacionController(): SimulacionController = simulacionController

    override fun onDatosSimulacionIngresados(totalGastos: Long, totalCuenta: Long) {
<<<<<<< HEAD
        val fragmentOutput = supportFragmentManager.findFragmentById(R.id.containerOutput) as? SimulacionOutputFragment
        fragmentOutput?.actualizarResultados(totalGastos, totalCuenta)
=======
        val fragmentInput = supportFragmentManager.findFragmentById(R.id.containerInput) as? SimulacionInputFragment
        val listaItems = fragmentInput?.getListaItemsAgregados() ?: emptyList()

        val fragmentOutput = supportFragmentManager.findFragmentById(R.id.containerOutput) as? SimulacionOutputFragment
        fragmentOutput?.actualizarResultados(totalGastos, totalCuenta, listaItems)
>>>>>>> 3a5c600 (VERSION MEJORADA detlles correjidos en sintesis renombra sim)
    }

    override fun onSolicitarRecalcular() {
        val fragmentInput = supportFragmentManager.findFragmentById(R.id.containerInput) as? SimulacionInputFragment
        fragmentInput?.recalcularYNotificar()
    }

    override fun onSolicitarEliminarSimulacion() {
        val fragmentInput = supportFragmentManager.findFragmentById(R.id.containerInput) as? SimulacionInputFragment
        fragmentInput?.eliminarSimulacionSeleccionada()
    }

    override fun onSolicitarLimpiarSimulacion() {
        val fragmentInput = supportFragmentManager.findFragmentById(R.id.containerInput) as? SimulacionInputFragment
        fragmentInput?.limpiaSimulacionInput()

        val fragmentOutput = supportFragmentManager.findFragmentById(R.id.containerOutput) as? SimulacionOutputFragment
        fragmentOutput?.limpiaCamposOutput()
    }

    override fun onSolicitarGuardarSimulacion() {
        val fragmentInput = supportFragmentManager.findFragmentById(R.id.containerInput) as? SimulacionInputFragment
        if (fragmentInput == null) {
            Toast.makeText(this, "Error al acceder a los datos de entrada", Toast.LENGTH_SHORT).show()
            return
        }

        val simulacionNombre = fragmentInput.getSimulacionSeleccionada()
        val cuentaNombre = fragmentInput.getCuentaSeleccionada()
        val totalCuenta = fragmentInput.getTotalCuenta()
        val detalles = fragmentInput.getDetallesParaGuardar()

        if (simulacionNombre.isEmpty() || simulacionNombre.startsWith("Seleccione") || simulacionNombre.startsWith("No hay")) {
            Toast.makeText(this, "Por favor seleccione una simulación válida para guardar", Toast.LENGTH_SHORT).show()
            return
        }

        if (detalles == null) {
            Toast.makeText(this, "Revise los ítems y sus montos antes de guardar", Toast.LENGTH_SHORT).show()
            return
        }

        val command = GuardarSimulacionCommand(
            idUsuario = simulacionController.obtenerIdUsuarioActivo(SesionUsuario.usuarioActivo),
            nombreSimulacion = simulacionNombre,
            nombreCuenta = cuentaNombre,
            totalDisponible = totalCuenta,
            detalles = detalles.map { (nombre, valor) -> DetalleSimulacionEntrada(nombre, valor) }
        )
        manejarResultadoGuardado(command, sobrescribirConfirmado = false)
    }

    private fun manejarResultadoGuardado(
        command: GuardarSimulacionCommand,
        sobrescribirConfirmado: Boolean
    ) {
        when (val resultado = simulacionController.guardar(command, sobrescribirConfirmado)) {
            GuardarSimulacionResultado.RequiereConfirmacionSobrescritura -> {
                AlertDialog.Builder(this)
                    .setTitle("Confirmar Sobrescritura")
                    .setMessage("La simulación '${command.nombreSimulacion}' ya posee detalles guardados. ¿Desea sobrescribirla?")
                    .setPositiveButton("Sí") { dialog, _ ->
                        manejarResultadoGuardado(command, sobrescribirConfirmado = true)
                        dialog.dismiss()
                    }
                    .setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
<<<<<<< HEAD
                        val fragmentInput = supportFragmentManager
                            .findFragmentById(R.id.containerInput) as? SimulacionInputFragment
                        fragmentInput?.mostrarDialogNuevaSimulacion()
=======
                        mostrarDialogGuardarComoNuevaSimulacion(command)
>>>>>>> 3a5c600 (VERSION MEJORADA detlles correjidos en sintesis renombra sim)
                    }
                    .show()
            }
            is GuardarSimulacionResultado.Guardada -> {
                Toast.makeText(
                    this,
                    "Simulación '${command.nombreSimulacion}' guardada correctamente",
                    Toast.LENGTH_LONG
                ).show()
<<<<<<< HEAD
=======
                val fragmentInput = supportFragmentManager
                    .findFragmentById(R.id.containerInput) as? SimulacionInputFragment
                fragmentInput?.onSimulacionGuardadaExitosa(command.nombreSimulacion)
>>>>>>> 3a5c600 (VERSION MEJORADA detlles correjidos en sintesis renombra sim)
            }
            is GuardarSimulacionResultado.Rechazada -> {
                Toast.makeText(this, resultado.mensaje, Toast.LENGTH_SHORT).show()
            }
            is GuardarSimulacionResultado.Error -> {
                Toast.makeText(this, resultado.mensaje, Toast.LENGTH_LONG).show()
            }
        }
    }

<<<<<<< HEAD
=======
    private fun mostrarDialogGuardarComoNuevaSimulacion(commandOriginal: GuardarSimulacionCommand) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Guardar como nueva simulación")

        val input = EditText(this)
        input.hint = "Ingrese el nuevo nombre de la simulación"
        input.setPadding(40, 30, 40, 30)
        builder.setView(input)

        builder.setPositiveButton("Guardar") { dialog, _ ->
            val nuevoNombre = input.text.toString().trim()
            if (nuevoNombre.isEmpty()) {
                Toast.makeText(this, "Por favor ingrese un nombre válido", Toast.LENGTH_SHORT).show()
            } else {
                val nuevoCommand = commandOriginal.copy(nombreSimulacion = nuevoNombre)
                manejarResultadoGuardado(nuevoCommand, sobrescribirConfirmado = false)
            }
            dialog.dismiss()
        }

        builder.setNegativeButton("Cancelar") { dialog, _ ->
            dialog.dismiss()
        }

        builder.show()
    }

>>>>>>> 3a5c600 (VERSION MEJORADA detlles correjidos en sintesis renombra sim)
    override fun onSolicitarImprimirSimulacion() {
        val fragmentInput = supportFragmentManager.findFragmentById(R.id.containerInput) as? SimulacionInputFragment
        val fragmentOutput = supportFragmentManager.findFragmentById(R.id.containerOutput) as? SimulacionOutputFragment

        val simNombre = fragmentInput?.getSimulacionSeleccionada() ?: "Simulación"
        val cuentaNombre = fragmentInput?.getCuentaSeleccionada() ?: ""
        val totalCuenta = fragmentInput?.getTotalCuenta() ?: 0L
        val listaItems = fragmentInput?.getListaItemsAgregados() ?: emptyList()

        val totalGastos = fragmentOutput?.getTotalItemsValue() ?: 0L
        val meses = fragmentOutput?.getTotalMesesValue() ?: 0L
        val excedente = fragmentOutput?.getExcedenteValue() ?: 0L

        val pdfFile = generarPdfSimulacionCompleta(
            simNombre = simNombre,
            cuentaNombre = cuentaNombre,
            totalCuenta = totalCuenta,
            listaItems = listaItems,
            totalGastos = totalGastos,
            meses = meses,
            excedente = excedente,
        )

        if (pdfFile != null && pdfFile.exists()) {
            try {
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    this,
                    "$packageName.fileprovider",
                    pdfFile,
                )
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(intent)
                Toast.makeText(this, "Abriendo reporte PDF...", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "PDF guardado en Descargas:\n${pdfFile.absolutePath}", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(this, "Error al generar el PDF de la simulación", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generarPdfSimulacionCompleta(
        simNombre: String,
        cuentaNombre: String,
        totalCuenta: Long,
        listaItems: List<String>,
        totalGastos: Long,
        meses: Long,
        excedente: Long,
    ): File? {
        return try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            val paint = Paint().apply {
                color = Color.BLACK
                textSize = 14f
            }

            var y = 50f
            val leftMargin = 50f

            paint.textSize = 22f
            paint.isFakeBoldText = true
            canvas.drawText("Reporte de Simulación Activa - SimulaFin", leftMargin, y, paint)
            y += 40f

            paint.textSize = 14f
            paint.isFakeBoldText = false
            val uActivo = simulacionController.obtenerNombreUsuarioActivo(SesionUsuario.usuarioActivo)
            canvas.drawText("Usuario Activo: $uActivo", leftMargin, y, paint)
            y += 25f
            canvas.drawText("Simulación: $simNombre", leftMargin, y, paint)
            y += 25f
            canvas.drawText("Cuenta Asociada: $cuentaNombre", leftMargin, y, paint)
            y += 25f
            canvas.drawText("Monto Total Cuenta: \$$totalCuenta", leftMargin, y, paint)
            y += 35f

            paint.isFakeBoldText = true
            canvas.drawText("Resultados Calculados:", leftMargin, y, paint)
            y += 25f
            paint.isFakeBoldText = false
            canvas.drawText("• Total Mensual Ítems: \$$totalGastos", leftMargin, y, paint)
            y += 22f
            canvas.drawText("• Total Meses (Duración): $meses meses", leftMargin, y, paint)
            y += 22f
            canvas.drawText("• Excedente Resultante: \$$excedente", leftMargin, y, paint)
            y += 35f

            paint.isFakeBoldText = true
            canvas.drawText("Lista de Ítems de Gastos en Pantalla:", leftMargin, y, paint)
            y += 25f

            paint.isFakeBoldText = false
            if (listaItems.isEmpty()) {
                canvas.drawText("(No hay ítems agregados)", leftMargin, y, paint)
            } else {
                for (itemStr in listaItems) {
                    canvas.drawText("• $itemStr", leftMargin, y, paint)
                    y += 22f
                }
            }

            pdfDocument.finishPage(page)

            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                ?: getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            downloadsDir?.mkdirs()
            val pdfFile = File(downloadsDir, "simulacion_${simNombre.replace(" ", "_")}.pdf")
            pdfDocument.writeTo(FileOutputStream(pdfFile))
            pdfDocument.close()
            pdfFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}