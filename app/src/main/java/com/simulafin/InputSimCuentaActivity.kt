package com.simulafin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class InputSimCuentaActivity : AppCompatActivity() {
    private lateinit var cuentas: Spinner
    private lateinit var monto: TextView
    private lateinit var nombres: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_input_sim_cuenta)
        configurarCabecera()
        cuentas = findViewById(R.id.spnSeleccionCuenta)
        monto = findViewById(R.id.txtValorCuenta)
        nombres = ArrayAdapter(this, android.R.layout.simple_spinner_item, mutableListOf<String>())
        nombres.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        cuentas.adapter = nombres
        cuentas.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                monto.setText(CuentasSesion.cuentas.getOrNull(position - 1)?.saldo?.toString().orEmpty())
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
        findViewById<Button>(R.id.btnOkCuenta).setOnClickListener {
            val nombre = findViewById<EditText>(R.id.etNombreSimulacion)
            if (nombre.text.toString().isBlank()) {
                nombre.error = "Escribe un nombre para la simulación"
                return@setOnClickListener
            }
            val cuenta = CuentasSesion.cuentas.getOrNull(cuentas.selectedItemPosition - 1)
            if (cuenta == null) {
                Toast.makeText(this, "Crea una cuenta en Mis cuentas y selecciónala aquí", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Utilizar siempre el saldo de la cuenta, no el texto mostrado.
            val valor = cuenta.saldo
            if (valor < 0L) {
                Toast.makeText(this, "La cuenta seleccionada tiene un monto inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val siguientePantalla = Intent(this, InputSimItemsActivity::class.java)
            siguientePantalla.putExtra("EXTRA_SIMULACION", nombre.text.toString().trim())
            siguientePantalla.putExtra("EXTRA_CUENTA", cuenta.nombre)
            siguientePantalla.putExtra("EXTRA_VALOR_CUENTA", valor.toString())
            startActivity(siguientePantalla)
        }
    }

    override fun onResume() {
        super.onResume()
        // Refrescar el Spinner solo cuando cambia la lista de cuentas.
        val anteriores = ArrayList<String>()
        for (indice in 0 until nombres.count) {
            val elemento = nombres.getItem(indice)
            if (elemento != null) anteriores.add(elemento)
        }
        val actuales = ArrayList<String>()
        actuales.add("Selecciona una cuenta")
        for (cuenta in CuentasSesion.cuentas) actuales.add(cuenta.nombre)
        if (anteriores != actuales) {
            val posicionAnterior = cuentas.selectedItemPosition
            nombres.clear()
            nombres.addAll(actuales)
            nombres.notifyDataSetChanged()
            if (posicionAnterior >= 0 && posicionAnterior < actuales.size) {
                cuentas.setSelection(posicionAnterior)
            } else {
                cuentas.setSelection(0)
            }
        }
    }
}
