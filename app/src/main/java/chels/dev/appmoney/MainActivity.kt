package chels.dev.appmoney

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Configurar botones
        findViewById<Button>(R.id.btnAddMovement).setOnClickListener {
            startActivity(Intent(this, AddMovementActivity::class.java))
        }

        findViewById<Button>(R.id.btnViewMovements).setOnClickListener {
            startActivity(Intent(this, ViewMovementsActivity::class.java))
        }

        findViewById<Button>(R.id.btnDailySummary).setOnClickListener {
            startActivity(Intent(this, DailySummaryActivity::class.java))
        }
    }
}