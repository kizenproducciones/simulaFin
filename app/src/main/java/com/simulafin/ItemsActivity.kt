package com.simulafin

import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class ItemsActivity : AppCompatActivity() {
    private val moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))
    private lateinit var adapter: BaseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_items)
        configurarCabecera()
        adapter = object : BaseAdapter() {
            override fun getCount() = EgresosSesion.items.size
            override fun getItem(position: Int) = EgresosSesion.items[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val row = convertView ?: layoutInflater.inflate(R.layout.item_egreso, parent, false)
                val cuenta = getItem(position)
                row.findViewById<TextView>(R.id.tvConceptoEgreso).text = cuenta.nombre
                row.findViewById<TextView>(R.id.tvValorEgreso).text = "Valor mensual: ${moneda.format(cuenta.saldo)}"
                row.findViewById<Button>(R.id.btnEditarItemEgreso).setOnClickListener { mostrarItem(cuenta) }
                row.findViewById<Button>(R.id.btnEliminarItemEgreso).setOnClickListener {
                    AlertDialog.Builder(this@ItemsActivity)
                        .setTitle("Eliminar ítem")
                        .setMessage("¿Eliminar ${cuenta.nombre}?")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Eliminar") { _, _ ->
                            EgresosSesion.items.remove(cuenta)
                            notifyDataSetChanged()
                        }.show()
                }
                return row
            }
        }
        val listaCatalogo = findViewById<ListView>(R.id.lvCatalogoItems)
        listaCatalogo.adapter = adapter
        listaCatalogo.emptyView = findViewById<TextView>(R.id.tvListaVacia)
        findViewById<Button>(R.id.btnCrearItem).setOnClickListener { mostrarItem() }
    }

    /** Abre el formulario para crear o editar un ítem de egreso de la sesión. */
    private fun mostrarItem(cuenta: EgresosSesion.ItemVisual? = null) {
        val form = layoutInflater.inflate(R.layout.dialog_nuevo_item, null)
        val nombre = form.findViewById<EditText>(R.id.etNombreCuenta)
        val saldo = form.findViewById<EditText>(R.id.etSaldoCuenta)
        form.findViewById<TextView>(R.id.tvTituloDialogCuenta).text =
            if (cuenta == null) "Nuevo ítem" else "Editar ítem"
        nombre.setText(cuenta?.nombre.orEmpty())
        saldo.setText(cuenta?.saldo?.toString().orEmpty())
        val dialog = AlertDialog.Builder(this).setView(form).create()
        form.findViewById<Button>(R.id.btnCancelarCuenta).setOnClickListener { dialog.dismiss() }
        form.findViewById<Button>(R.id.btnGuardarCuenta).setOnClickListener {
            val texto = nombre.text.toString().trim()
            val monto = saldo.text.toString().trim().toLongOrNull()
            if (texto.isEmpty()) {
                nombre.error = "Ingresa el nombre del ítem"
                return@setOnClickListener
            }
            if (monto == null || monto <= 0) {
                saldo.error = "Ingresa un valor mensual mayor que cero"
                return@setOnClickListener
            }
            // Validación con for e if, como en los ejercicios de clase.
            for (existente in EgresosSesion.items) {
                if (existente !== cuenta && existente.nombre.equals(texto, ignoreCase = true)) {
                    nombre.error = "Ya existe un ítem con ese nombre"
                    return@setOnClickListener
                }
            }
            if (cuenta == null) EgresosSesion.items.add(EgresosSesion.ItemVisual(texto, monto))
            else { cuenta.nombre = texto; cuenta.saldo = monto }
            adapter.notifyDataSetChanged()
            dialog.dismiss()
        }
        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    }
}
