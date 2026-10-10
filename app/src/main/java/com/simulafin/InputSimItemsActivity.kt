package com.simulafin

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.simulafin.clases.SesionUsuario

class InputSimItemsActivity : AppCompatActivity() {

    private lateinit var spnSeleccionItem: Spinner
    private lateinit var adapterItem: ArrayAdapter<String>
    private val listaItems = ArrayList<String>()

    private lateinit var txtValorItem: TextView
    private lateinit var txvTotalItems: TextView
    private lateinit var lvItems: ListView
    private lateinit var adapterListado: ArrayAdapter<String>
    private val listaItemsAgregados = ArrayList<String>()
    private val nombresAgregados = ArrayList<String>()
    private var itemSeleccionadoListViewPosition: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_input_sim_items)
        configurarCabecera()


        // Recuperar datos pasados desde InputSimCuentaActivity
        val simulacion = intent.getStringExtra("EXTRA_SIMULACION") ?: ""
        val cuenta = intent.getStringExtra("EXTRA_CUENTA") ?: ""
        val valorCuenta = intent.getStringExtra("EXTRA_VALOR_CUENTA") ?: ""

        spnSeleccionItem = findViewById(R.id.spnSeleccionItem)
        txtValorItem = findViewById(R.id.txtValorItem)
        txvTotalItems = findViewById(R.id.txvTotalItems)
        lvItems = findViewById(R.id.lvItems)
        val btnAgregarItem = findViewById<Button>(R.id.btnAgregarItem)
        val bynEliminarItem = findViewById<Button>(R.id.bynEliminarItem)
        val btnOkItems = findViewById<Button>(R.id.btnOkItems)

        savedInstanceState?.getStringArrayList("itemsAgregados")?.let { listaItemsAgregados.addAll(it) }
        savedInstanceState?.getStringArrayList("nombresAgregados")?.let { nombresAgregados.addAll(it) }

        // Configurar lista de ítems dinámicamente para el Spinner
        listaItems.add("Selecciona un ítem")
        for (item in EgresosSesion.items) {
            listaItems.add(item.nombre)
        }
        adapterItem = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listaItems
        )
        adapterItem.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnSeleccionItem.adapter = adapterItem
        actualizarItemsDisponibles()

        // Configurar adaptador para el ListView
        adapterListado = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_single_choice,
            listaItemsAgregados
        )
        lvItems.adapter = adapterListado
        lvItems.choiceMode = ListView.CHOICE_MODE_SINGLE

        // Calcular e informar el total inicial (0)
        calcularYActualizarTotal()

        // Listener para registrar la posición al seleccionar una fila en el ListView
        lvItems.setOnItemClickListener { _, _, position, _ ->
            itemSeleccionadoListViewPosition = position
        }

        // Listener para actualizar el monto del item seleccionado en el Spinner
        spnSeleccionItem.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val itemSeleccionado = listaItems.getOrNull(position) ?: ""
                if (position == 0) {
                    txtValorItem.setText("")
                } else {
                    var valorRef = ""
                    for (item in EgresosSesion.items) {
                        if (item.nombre == itemSeleccionado) {
                            valorRef = item.saldo.toString()
                            break
                        }
                    }
                    txtValorItem.setText(valorRef)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // No action needed
            }
        }



        btnAgregarItem.setOnClickListener {
            val itemSeleccionado = spnSeleccionItem.selectedItem?.toString() ?: ""
            if (spnSeleccionItem.selectedItemPosition == 0 || itemSeleccionado.isEmpty()) {
                Toast.makeText(this, "Por favor seleccione un ítem válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Tomar el monto registrado en Ítems de egreso, nunca el texto de pantalla.
            var montoItem = 0L
            for (item in EgresosSesion.items) {
                if (item.nombre == itemSeleccionado) {
                    montoItem = item.saldo
                    break
                }
            }
            if (montoItem <= 0L) {
                Toast.makeText(this, "Ingresa un valor mensual mayor que cero", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (itemYaAgregado(itemSeleccionado)) {
                Toast.makeText(this, "Este ítem ya está agregado", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            nombresAgregados.add(itemSeleccionado)
            val registro = "$itemSeleccionado - $$montoItem"
            listaItemsAgregados.add(registro)
            adapterListado.notifyDataSetChanged()
            calcularYActualizarTotal()

            actualizarItemsDisponibles()

            // Resetear selección y valor mostrado
            spnSeleccionItem.setSelection(0)
            txtValorItem.text = ""
            itemSeleccionadoListViewPosition = -1
            lvItems.clearChoices()
        }

        // Listener para eliminar la fila seleccionada de lvItems
        bynEliminarItem.setOnClickListener {
            val pos = if (itemSeleccionadoListViewPosition != -1) itemSeleccionadoListViewPosition else lvItems.checkedItemPosition
            if (pos != ListView.INVALID_POSITION && pos >= 0 && pos < listaItemsAgregados.size) {
                val itemEliminado = listaItemsAgregados.removeAt(pos)
                nombresAgregados.removeAt(pos)
                actualizarItemsDisponibles()
                adapterListado.notifyDataSetChanged()
                calcularYActualizarTotal()
                itemSeleccionadoListViewPosition = -1
                lvItems.clearChoices()
                Toast.makeText(this, "Ítem eliminado: $itemEliminado", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Seleccione una fila en la lista para eliminar", Toast.LENGTH_SHORT).show()
            }
        }

        btnOkItems.setOnClickListener {
            if (listaItemsAgregados.isEmpty()) {
                Toast.makeText(this, "Debe agregar al menos un ítem a la lista", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val totalGastos = calcularTotal()

            val siguientePantalla = Intent(this, OutSimResumenActivity::class.java)
            siguientePantalla.putExtra("EXTRA_SIMULACION", simulacion)
            siguientePantalla.putExtra("EXTRA_CUENTA", cuenta)
            siguientePantalla.putExtra("EXTRA_VALOR_CUENTA", valorCuenta)
            siguientePantalla.putStringArrayListExtra("EXTRA_LISTA_ITEMS", ArrayList(listaItemsAgregados))
            siguientePantalla.putExtra("EXTRA_TOTAL_GASTOS", totalGastos)
            startActivity(siguientePantalla)
        }
    }

    /** Indica si el ítem ya está en la simulación actual. */
    private fun itemYaAgregado(nombre: String): Boolean {
        for (agregado in nombresAgregados) {
            if (agregado.trim().equals(nombre.trim(), ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    /** Muestra solo ítems que aún no se han agregado, sin repetir sus nombres. */
    private fun actualizarItemsDisponibles() {
        val disponibles = ArrayList<String>()
        for (item in EgresosSesion.items) {
            var repetido = false
            for (nombre in disponibles) {
                if (nombre.trim().equals(item.nombre.trim(), ignoreCase = true)) {
                    repetido = true
                    break
                }
            }
            if (!repetido && !itemYaAgregado(item.nombre)) {
                disponibles.add(item.nombre)
            }
        }
        listaItems.clear()
        if (disponibles.isEmpty()) {
            listaItems.add("No hay ítems disponibles")
        } else {
            listaItems.add("Selecciona un ítem")
        }
        listaItems.addAll(disponibles)
        adapterItem.notifyDataSetChanged()
        spnSeleccionItem.setSelection(0)
        txtValorItem.text = ""
        findViewById<Button>(R.id.btnAgregarItem).isEnabled = disponibles.isNotEmpty()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putStringArrayList("itemsAgregados", ArrayList(listaItemsAgregados))
        outState.putStringArrayList("nombresAgregados", ArrayList(nombresAgregados))
        super.onSaveInstanceState(outState)
    }

    /** Suma los montos de los ítems que el usuario ya agregó. */
    private fun calcularTotal(): Long {
        var total = 0L
        for (registro in listaItemsAgregados) {
            // El valor está después del último signo $, aunque el nombre tenga guiones.
            val monto = registro.substringAfterLast('$').toLongOrNull() ?: 0L
            total += monto
        }
        return total
    }

    /** Muestra el total calculado en el TextView. */
    private fun calcularYActualizarTotal() {
        txvTotalItems.text = "Total: $${calcularTotal()}"
    }

}
