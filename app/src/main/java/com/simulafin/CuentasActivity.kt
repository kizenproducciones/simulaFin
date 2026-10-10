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

class CuentasActivity : AppCompatActivity() {
    private val moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))
    private lateinit var adapter: BaseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cuentas)
        configurarCabecera()
        adapter = object : BaseAdapter() {
            override fun getCount() = CuentasSesion.cuentas.size
            override fun getItem(position: Int) = CuentasSesion.cuentas[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val row = convertView ?: layoutInflater.inflate(R.layout.item_cuenta, parent, false)
                val cuenta = getItem(position)
                row.findViewById<TextView>(R.id.tvNombreCuenta).text = cuenta.nombre
                row.findViewById<TextView>(R.id.tvSaldoCuenta).text = "Saldo: ${moneda.format(cuenta.saldo)}"
                row.findViewById<Button>(R.id.btnEditarItemCuenta).setOnClickListener { mostrarCuenta(cuenta) }
                row.findViewById<Button>(R.id.btnEliminarItemCuenta).setOnClickListener {
                    AlertDialog.Builder(this@CuentasActivity)
                        .setTitle("Eliminar cuenta")
                        .setMessage("¿Eliminar ${cuenta.nombre}?")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Eliminar") { _, _ ->
                            CuentasSesion.cuentas.remove(cuenta)
                            notifyDataSetChanged()
                        }.show()
                }
                return row
            }
        }
        val listaCuentas = findViewById<ListView>(R.id.lvCuentas)
        listaCuentas.adapter = adapter
        listaCuentas.emptyView = findViewById<TextView>(R.id.tvListaVacia)
        findViewById<Button>(R.id.btnCrearCuenta).setOnClickListener { mostrarCuenta() }
    }

    /** Abre el formulario para crear o editar una cuenta de la sesión. */
    private fun mostrarCuenta(cuenta: CuentasSesion.CuentaVisual? = null) {
        val form = layoutInflater.inflate(R.layout.dialog_nueva_cuenta, null)
        val nombre = form.findViewById<EditText>(R.id.etNombreCuenta)
        val saldo = form.findViewById<EditText>(R.id.etSaldoCuenta)
        form.findViewById<TextView>(R.id.tvTituloDialogCuenta).text =
            if (cuenta == null) "Nueva cuenta" else "Editar cuenta"
        nombre.setText(cuenta?.nombre.orEmpty())
        saldo.setText(cuenta?.saldo?.toString().orEmpty())
        val dialog = AlertDialog.Builder(this).setView(form).create()
        form.findViewById<Button>(R.id.btnCancelarCuenta).setOnClickListener { dialog.dismiss() }
        form.findViewById<Button>(R.id.btnGuardarCuenta).setOnClickListener {
            val texto = nombre.text.toString().trim()
            val monto = saldo.text.toString().trim().toLongOrNull()
            if (texto.isEmpty()) {
                nombre.error = "Ingresa el nombre de la cuenta"
                return@setOnClickListener
            }
            if (monto == null || monto < 0) {
                saldo.error = "Ingresa un saldo válido, igual o mayor que cero"
                return@setOnClickListener
            }
            // Evitar nombres de cuenta duplicados (también al editar).
            for (existente in CuentasSesion.cuentas) {
                if (existente !== cuenta && existente.nombre.equals(texto, ignoreCase = true)) {
                    nombre.error = "Ya existe una cuenta con ese nombre"
                    return@setOnClickListener
                }
            }
            if (cuenta == null) CuentasSesion.cuentas.add(CuentasSesion.CuentaVisual(texto, monto))
            else { cuenta.nombre = texto; cuenta.saldo = monto }
            adapter.notifyDataSetChanged()
            dialog.dismiss()
        }
        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    }
}
