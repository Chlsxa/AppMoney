package chels.dev.appmoney

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import chels.dev.appmoney.database.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.*

class DailySummaryActivity : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daily_summary)
        dbHelper = DatabaseHelper(this)

        setupDateField()
        setupCalculateButton()
    }

    private fun setupDateField() {
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        findViewById<EditText>(R.id.etSummaryDate).setText(currentDate)
    }

    private fun setupCalculateButton() {
        findViewById<Button>(R.id.btnCalculateSummary).setOnClickListener {
            calculateSummary()
        }
    }

    private fun calculateSummary() {
        val date = findViewById<EditText>(R.id.etSummaryDate).text.toString().trim()

        if (date.isEmpty()) {
            Toast.makeText(this, "Ingrese una fecha", Toast.LENGTH_SHORT).show()
            return
        }

        val summary = dbHelper.getDailySummary(date)

        findViewById<TextView>(R.id.tvTotalIncome).text = "Ingresos: $${summary.totalIncome}"
        findViewById<TextView>(R.id.tvTotalExpenses).text = "Gastos: $${summary.totalExpenses}"
        findViewById<TextView>(R.id.tvBalance).text = "Saldo: $${summary.balance}"

        // Color del saldo
        val balanceText = findViewById<TextView>(R.id.tvBalance)
        if (summary.balance >= 0) {
            balanceText.setTextColor(resources.getColor(android.R.color.holo_green_dark))
        } else {
            balanceText.setTextColor(resources.getColor(android.R.color.holo_red_dark))
        }
    }
}