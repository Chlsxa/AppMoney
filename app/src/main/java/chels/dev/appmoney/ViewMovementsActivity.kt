package chels.dev.appmoney

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import chels.dev.appmoney.database.DatabaseHelper
import chels.dev.appmoney.model.Movement

class ViewMovementsActivity : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: MovementAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_movements)
        dbHelper = DatabaseHelper(this)

        setupListView()
    }

    private fun setupListView() {
        val movements = dbHelper.getAllMovements()
        adapter = MovementAdapter(this, movements)
        val listView = findViewById<ListView>(R.id.listViewMovements)
        listView.adapter = adapter

        // Configurar click largo para editar/eliminar
        listView.setOnItemLongClickListener { _, _, position, _ ->
            showActionDialog(adapter.getItem(position)!!)
            true
        }
    }

    private fun showActionDialog(movement: Movement) {
        val options = arrayOf("Editar", "Eliminar", "Cancelar")
        AlertDialog.Builder(this)
            .setTitle("Acciones para: ${movement.description}")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> editMovement(movement)
                    1 -> deleteMovement(movement)
                    // 2 es Cancelar, no hace nada
                }
            }
            .show()
    }

    private fun editMovement(movement: Movement) {
        val intent = Intent(this, EditMovementActivity::class.java)
        intent.putExtra("MOVEMENT_ID", movement.id)
        intent.putExtra("MOVEMENT_TYPE", movement.type)
        intent.putExtra("MOVEMENT_DESCRIPTION", movement.description)
        intent.putExtra("MOVEMENT_CATEGORY", movement.category)
        intent.putExtra("MOVEMENT_AMOUNT", movement.amount)
        intent.putExtra("MOVEMENT_DATE", movement.date)
        startActivity(intent)
    }

    private fun deleteMovement(movement: Movement) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar eliminación")
            .setMessage("¿Está seguro de eliminar: ${movement.description}?")
            .setPositiveButton("Eliminar") { _, _ ->
                val result = dbHelper.deleteMovement(movement.id)
                if (result > 0) {
                    Toast.makeText(this, "Movimiento eliminado", Toast.LENGTH_SHORT).show()
                    setupListView() // Refrescar lista
                } else {
                    Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // Refrescar la lista cuando volvemos de editar
        setupListView()
    }
}

class MovementAdapter(context: Context, private val movements: List<Movement>) :
    ArrayAdapter<Movement>(context, R.layout.item_movement, movements) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_movement, parent, false)

        val movement = getItem(position)!!

        val tvDescription = view.findViewById<TextView>(R.id.tvDescription)
        val tvCategory = view.findViewById<TextView>(R.id.tvCategory)
        val tvDate = view.findViewById<TextView>(R.id.tvDate)
        val tvAmount = view.findViewById<TextView>(R.id.tvAmount)

        tvDescription.text = movement.description
        tvCategory.text = movement.category
        tvDate.text = movement.date
        tvAmount.text = "$${movement.amount}"

        // Color diferente para ingresos y gastos (compatible con API 21+)
        if (movement.type == "Ingreso") {
            tvAmount.setTextColor(Color.parseColor("#4CAF50")) // Verde
        } else {
            tvAmount.setTextColor(Color.parseColor("#F44336")) // Rojo
        }

        return view
    }
}