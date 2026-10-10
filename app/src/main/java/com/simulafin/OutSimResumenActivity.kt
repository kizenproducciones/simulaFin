package com.simulafin

import android.os.Bundle
import android.view.View
import android.content.Intent
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class OutSimResumenActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_out_sim_resumen)
        configurarCabecera()
        fun configurarAyuda(tarjetaId: Int, ayudaId: Int, tituloId: Int, titulo: String) {
            val tarjeta = findViewById<View>(tarjetaId)
            val ayuda = findViewById<TextView>(ayudaId)
            val etiqueta = findViewById<TextView>(tituloId)
            tarjeta.setOnClickListener {
                val mostrar = ayuda.visibility != View.VISIBLE
                ayuda.visibility = if (mostrar) View.VISIBLE else View.GONE
                etiqueta.text = titulo + if (mostrar) " ▴" else " ▾"
                tarjeta.contentDescription = titulo + if (mostrar) ". Ocultar explicación" else ". Mostrar explicación"
            }
        }
        configurarAyuda(R.id.cardTotalDisponible, R.id.ayudaTotalDisponible, R.id.tituloTotalDisponible, "Total disponible")
        configurarAyuda(R.id.cardEgresosMensuales, R.id.ayudaEgresosMensuales, R.id.tituloEgresosMensuales, "Egresos mensuales")
        configurarAyuda(R.id.cardDuracionFondo, R.id.ayudaDuracionFondo, R.id.tituloDuracionFondo, "Duración del fondo")
        configurarAyuda(R.id.cardExcedente, R.id.ayudaExcedente, R.id.tituloExcedente, "Excedente")

        val moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))
        val nombre = intent.getStringExtra("EXTRA_SIMULACION").orEmpty()
        val cuenta = intent.getStringExtra("EXTRA_CUENTA").orEmpty()
        val monto = intent.getStringExtra("EXTRA_VALOR_CUENTA")?.toLongOrNull() ?: 0L
        val gastos = intent.getLongExtra("EXTRA_TOTAL_GASTOS", 0L)
        val items = intent.getStringArrayListExtra("EXTRA_LISTA_ITEMS") ?: arrayListOf()
        findViewById<TextView>(R.id.tvNombreResultado).text = nombre
        findViewById<TextView>(R.id.tvCuentaResultado).text = cuenta
        findViewById<TextView>(R.id.tvMontoResultado).text = moneda.format(monto)
        findViewById<TextView>(R.id.tvGastosResultado).text = moneda.format(gastos)
        // Reglas de cálculo: meses completos y excedente después de esos meses.
        // Si el fondo no cubre el primer mes, el excedente mostrado es cero.
        val meses = if (gastos > 0L) monto / gastos else 0L
        val excedente = if (gastos <= 0L) {
            monto
        } else if (monto < gastos) {
            0L
        } else {
            monto % gastos
        }
        findViewById<TextView>(R.id.tvMesesResultado).text = if (gastos > 0L) "$meses meses" else "Sin egresos"
        findViewById<TextView>(R.id.tvExcedenteResultado).text = moneda.format(excedente)
        findViewById<TextView>(R.id.tvDetalleResultado).text = items.joinToString("\n")
        val guardar = findViewById<Button>(R.id.btnGuardarSimulacion)
        var guardado = savedInstanceState?.getBoolean("guardado") ?: intent.getBooleanExtra("SOLO_VER", false)
        fun actualizarBoton() {
            guardar.isEnabled = !guardado
            guardar.text = if (guardado) "Guardada en esta sesión" else "Guardar"
        }
        actualizarBoton()
        guardar.setOnClickListener {
            SimulacionesSesion.guardadas.add(SimulacionesSesion.Resultado(nombre, cuenta, monto, gastos, ArrayList(items)))
            guardado = true
            intent.putExtra("SOLO_VER", true)
            actualizarBoton()
            Toast.makeText(this, "Simulación guardada durante esta sesión", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnVolverMenuPrincipal).setOnClickListener {
            val menu = Intent(this, MainActivity::class.java)
            menu.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(menu)
            finish()
        }
        val volverItems = findViewById<Button>(R.id.btnItems)
        if (intent.getBooleanExtra("DESDE_HISTORIAL", false)) {
            volverItems.visibility = View.GONE
        }
        volverItems.setOnClickListener { finish() }
    }
}
