package com.simulafin

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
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

    private lateinit var txtValorItem: EditText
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
        val btnCrearItemRapido = findViewById<Button>(R.id.btnCrearItemRapido)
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
                // Cada simulación recibe su propio monto: no existe valor fijo en el catálogo.
                txtValorItem.text.clear()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // No action needed
            }
        }



        // Crear un ítem del catálogo sin abandonar la simulación.
        btnCrearItemRapido.setOnClickListener {
            mostrarNuevoItem()
        }

        btnAgregarItem.setOnClickListener {
            val itemSeleccionado = spnSeleccionItem.selectedItem?.toString() ?: ""
            if (spnSeleccionItem.selectedItemPosition == 0 || itemSeleccionado.isEmpty()) {
                Toast.makeText(this, "Por favor seleccione un ítem válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // El importe se asigna solo a este ítem dentro de esta simulación.
            val montoItem = txtValorItem.text.toString().trim().toLongOrNull()
            if (montoItem == null || montoItem <= 0L) {
                txtValorItem.error = "Ingresa un monto mensual mayor que cero"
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
            txtValorItem.text.clear()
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

    /** Crea un ítem sin monto, lo incorpora al catálogo y lo selecciona en el paso 2. */
    private fun mostrarNuevoItem() {
        val formulario = layoutInflater.inflate(R.layout.dialog_nuevo_item, null)
        val campoNombre = formulario.findViewById<EditText>(R.id.etNombreCuenta)
        formulario.findViewById<TextView>(R.id.tvTituloDialogCuenta).text = "Nuevo ítem"

        val dialogo = AlertDialog.Builder(this).setView(formulario).create()
        formulario.findViewById<Button>(R.id.btnCancelarCuenta).setOnClickListener {
            dialogo.dismiss()
        }
        formulario.findViewById<Button>(R.id.btnGuardarCuenta).setOnClickListener {
            val nombre = campoNombre.text.toString().trim()
            if (nombre.isEmpty()) {
                campoNombre.error = "Ingresa el nombre del ítem"
                return@setOnClickListener
            }

            // Un solo ítem por nombre, igual que en la pantalla de Ítems de egreso.
            for (existente in EgresosSesion.items) {
                if (existente.nombre.trim().equals(nombre, ignoreCase = true)) {
                    campoNombre.error = "Ya existe un ítem con ese nombre"
                    return@setOnClickListener
                }
            }

            // El catálogo guarda solo nombres. El monto se define al presionar Agregar.
            EgresosSesion.items.add(EgresosSesion.ItemVisual(nombre))
            actualizarItemsDisponibles()

            // Seleccionar automáticamente el nuevo ítem para escribir su monto.
            for (posicion in 1 until listaItems.size) {
                if (listaItems[posicion].equals(nombre, ignoreCase = true)) {
                    spnSeleccionItem.setSelection(posicion)
                    break
                }
            }

            dialogo.dismiss()
            Toast.makeText(this, "Ítem creado. Ahora ingresa su monto", Toast.LENGTH_SHORT).show()
        }
        dialogo.show()
        dialogo.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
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
        txtValorItem.text.clear()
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
