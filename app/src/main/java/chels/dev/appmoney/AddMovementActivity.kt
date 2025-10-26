package chels.dev.appmoney

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import chels.dev.appmoney.database.DatabaseHelper
import chels.dev.appmoney.model.Movement
import java.text.SimpleDateFormat
import java.util.*

class AddMovementActivity : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_movement)
        dbHelper = DatabaseHelper(this)

        setupSpinner()
        setupDateField()

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            saveMovement()
        }
    }

    private fun setupSpinner() {
        val types = arrayOf("Ingreso", "Gasto")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        findViewById<Spinner>(R.id.spinnerType).adapter = adapter
    }

    private fun setupDateField() {
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        findViewById<EditText>(R.id.etDate).setText(currentDate)
    }

    private fun saveMovement() {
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
            type = type,
            description = description,
            category = category,
            amount = amount,
            date = date
        )

        val result = dbHelper.addMovement(movement)
        if (result != -1L) {
            Toast.makeText(this, "Movimiento guardado exitosamente", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Error al guardar el movimiento", Toast.LENGTH_SHORT).show()
        }
    }
}