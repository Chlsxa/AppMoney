package chels.dev.appmoney.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import chels.dev.appmoney.model.Movement

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "money_flow.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_MOVEMENTS = "movements"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TYPE = "type"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_AMOUNT = "amount"
        private const val COLUMN_DATE = "date"
    }

    override fun onCreate(db: SQLiteDatabase) {
        try {
            val createTable = """
            CREATE TABLE $TABLE_MOVEMENTS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TYPE TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_AMOUNT REAL NOT NULL,
                $COLUMN_DATE TEXT NOT NULL
            )
        """.trimIndent()
            db.execSQL(createTable)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MOVEMENTS")
        onCreate(db)
    }

    // insertar un movimiento
    fun addMovement(movement: Movement): Long {
        return try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_TYPE, movement.type)
                put(COLUMN_DESCRIPTION, movement.description)
                put(COLUMN_CATEGORY, movement.category)
                put(COLUMN_AMOUNT, movement.amount)
                put(COLUMN_DATE, movement.date)
            }
            db.insert(TABLE_MOVEMENTS, null, values)
        } catch (e: Exception) {
            e.printStackTrace()
            -1
        }
    }

    // obtener todos los movimientos
    fun getAllMovements(): List<Movement> {
        val movements = mutableListOf<Movement>()
        return try {
            val db = readableDatabase
            val cursor: Cursor = db.query(
                TABLE_MOVEMENTS,
                null, null, null, null, null,
                "$COLUMN_DATE DESC, $COLUMN_ID DESC"
            )

            with(cursor) {
                while (moveToNext()) {
                    val movement = Movement(
                        id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                        type = getString(getColumnIndexOrThrow(COLUMN_TYPE)),
                        description = getString(getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        category = getString(getColumnIndexOrThrow(COLUMN_CATEGORY)),
                        amount = getDouble(getColumnIndexOrThrow(COLUMN_AMOUNT)),
                        date = getString(getColumnIndexOrThrow(COLUMN_DATE))
                    )
                    movements.add(movement)
                }
            }
            cursor.close()
            movements
        } catch (e: Exception) {
            e.printStackTrace()
            movements
        }
    }

    // Obtener movimientos por fecha
    fun getMovementsByDate(date: String): List<Movement> {
        val movements = mutableListOf<Movement>()
        return try {
            val db = readableDatabase
            val selection = "$COLUMN_DATE = ?"
            val selectionArgs = arrayOf(date)

            val cursor: Cursor = db.query(
                TABLE_MOVEMENTS,
                null, selection, selectionArgs, null, null,
                "$COLUMN_ID DESC"
            )

            with(cursor) {
                while (moveToNext()) {
                    val movement = Movement(
                        id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                        type = getString(getColumnIndexOrThrow(COLUMN_TYPE)),
                        description = getString(getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        category = getString(getColumnIndexOrThrow(COLUMN_CATEGORY)),
                        amount = getDouble(getColumnIndexOrThrow(COLUMN_AMOUNT)),
                        date = getString(getColumnIndexOrThrow(COLUMN_DATE))
                    )
                    movements.add(movement)
                }
            }
            cursor.close()
            movements
        } catch (e: Exception) {
            e.printStackTrace()
            movements
        }
    }

    // Actualizar movimiento
    fun updateMovement(movement: Movement): Int {
        return try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_TYPE, movement.type)
                put(COLUMN_DESCRIPTION, movement.description)
                put(COLUMN_CATEGORY, movement.category)
                put(COLUMN_AMOUNT, movement.amount)
                put(COLUMN_DATE, movement.date)
            }
            val selection = "$COLUMN_ID = ?"
            val selectionArgs = arrayOf(movement.id.toString())
            db.update(TABLE_MOVEMENTS, values, selection, selectionArgs)
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    // eliminar movimiento
    fun deleteMovement(id: Int): Int {
        return try {
            val db = writableDatabase
            val selection = "$COLUMN_ID = ?"
            val selectionArgs = arrayOf(id.toString())
            db.delete(TABLE_MOVEMENTS, selection, selectionArgs)
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    // Obtener resumen del día
    fun getDailySummary(date: String): DailySummary {
        return try {
            val movements = getMovementsByDate(date)
            var income = 0.0
            var expenses = 0.0

            movements.forEach { movement ->
                if (movement.type == "Ingreso") {
                    income += movement.amount
                } else {
                    expenses += movement.amount
                }
            }

            DailySummary(income, expenses, income - expenses)
        } catch (e: Exception) {
            e.printStackTrace()
            DailySummary(0.0, 0.0, 0.0)
        }
    }
}

data class DailySummary(
    val totalIncome: Double,
    val totalExpenses: Double,
    val balance: Double
)