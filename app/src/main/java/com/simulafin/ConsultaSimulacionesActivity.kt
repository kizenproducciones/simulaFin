package com.simulafin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ConsultaSimulacionesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_consulta_simulaciones)
        configurarCabecera()
        val moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))
        val fecha = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.forLanguageTag("es-CL"))
        val adapter = object : BaseAdapter() {
            override fun getCount() = SimulacionesSesion.guardadas.size
            override fun getItem(position: Int) = SimulacionesSesion.guardadas[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val row = convertView ?: layoutInflater.inflate(R.layout.item_simulacion, parent, false)
                val s = getItem(position)
                row.findViewById<TextView>(R.id.tvTituloItemSimulacion).text = s.nombre
                row.findViewById<TextView>(R.id.tvFechaSimulacion).text = fecha.format(Date(s.fecha))
                val meses = if (s.gastos > 0L) s.monto / s.gastos else 0L
                val excedente = if (s.gastos <= 0L) {
                    s.monto
                } else if (s.monto < s.gastos) {
                    0L
                } else {
                    s.monto % s.gastos
                }
                row.findViewById<TextView>(R.id.tvDuracionSimulacion).text = if (s.gastos > 0L) "$meses meses" else "Sin egresos"
                row.findViewById<TextView>(R.id.tvExcedenteSimulacion).text = "Excedente ${moneda.format(excedente)}"
                row.findViewById<Button>(R.id.btnEditarItemSimulacion).visibility = View.GONE
                row.findViewById<Button>(R.id.btnVerSimulacion).setOnClickListener {
                    val detalle = Intent(this@ConsultaSimulacionesActivity, OutSimResumenActivity::class.java)
                    detalle.putExtra("EXTRA_SIMULACION", s.nombre)
                    detalle.putExtra("EXTRA_CUENTA", s.cuenta)
                    detalle.putExtra("EXTRA_VALOR_CUENTA", s.monto.toString())
                    detalle.putExtra("EXTRA_TOTAL_GASTOS", s.gastos)
                    detalle.putStringArrayListExtra("EXTRA_LISTA_ITEMS", s.items)
                    detalle.putExtra("SOLO_VER", true)
                    detalle.putExtra("DESDE_HISTORIAL", true)
                    startActivity(detalle)
                }
                row.findViewById<Button>(R.id.btnEliminarItemSimulacion).setOnClickListener {
                    AlertDialog.Builder(this@ConsultaSimulacionesActivity).setTitle("Eliminar simulación")
                        .setMessage("¿Eliminar ${s.nombre}?").setNegativeButton("Cancelar", null)
                        .setPositiveButton("Eliminar") { _, _ -> SimulacionesSesion.guardadas.remove(s); notifyDataSetChanged() }.show()
                }
                return row
            }
        }
        val listaSimulaciones = findViewById<ListView>(R.id.lvSimulaciones)
        listaSimulaciones.adapter = adapter
        listaSimulaciones.emptyView = findViewById<TextView>(R.id.tvListaVacia)
    }
}
