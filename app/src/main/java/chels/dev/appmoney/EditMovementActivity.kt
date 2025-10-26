package chels.dev.appmoney

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import chels.dev.appmoney.database.DatabaseHelper
import chels.dev.appmoney.model.Movement

class EditMovementActivity : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private var movementId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_movement)
        dbHelper = DatabaseHelper(this)

        // Obtener datos del movimiento a editar
        movementId = intent.getIntExtra("MOVEMENT_ID", 0)
        val type = intent.getStringExtra("MOVEMENT_TYPE") ?: ""
        val description = intent.getStringExtra("MOVEMENT_DESCRIPTION") ?: ""
        val category = intent.getStringExtra("MOVEMENT_CATEGORY") ?: ""
        val amount = intent.getDoubleExtra("MOVEMENT_AMOUNT", 0.0)
        val date = intent.getStringExtra("MOVEMENT_DATE") ?: ""

        setupSpinner(type)
        fillForm(description, category, amount, date)

        findViewById<Button>(R.id.btnUpdate).setOnClickListener {
            updateMovement()
        }

        findViewById<Button>(R.id.btnCancel).setOnClickListener {
            finish()
        }
    }

    private fun setupSpinner(selectedType: String) {
        val spinner = findViewById<Spinner>(R.id.spinnerType)
        val types = arrayOf("Ingreso", "Gasto")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // Seleccionar el tipo actual
        val position = types.indexOf(selectedType)
        if (position != -1) {
            spinner.setSelection(position)
        }
    }

    private fun fillForm(description: String, category: String, amount: Double, date: String) {
        findViewById<EditText>(R.id.etDescription).setText(description)
        findViewById<EditText>(R.id.etCategory).setText(category)
        findViewById<EditText>(R.id.etAmount).setText(amount.toString())
        findViewById<EditText>(R.id.etDate).setText(date)
    }

    private fun updateMovement() {
        val type = findViewById<Spinner>(R.id.spinnerType).selectedItem.toString()
        val description = findViewById<EditText>(R.id.etDescription).text.toString().trim()
        val category = findViewById<EditText>(R.id.etCategory).text.toString().trim()
        val amountText = findViewById<EditText>(R.id.etAmount).text.toString().trim()
        val date = findViewById<EditText>(R.id.etDate).text.toString().trim()

        if (description.isEmpty() || category.isEmpty() || amountText.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(this, "Ingrese un monto válido", Toast.LENGTH_SHORT).show()
            return
        }

        val movement = Movement(
            id = movementId,
            type = type,
            description = description,
            category = category,
            amount = amount,
            date = date
        )

        val result = dbHelper.updateMovement(movement)
        if (result > 0) {
            Toast.makeText(this, "Movimiento actualizado exitosamente", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Error al actualizar el movimiento", Toast.LENGTH_SHORT).show()
        }
    }
}