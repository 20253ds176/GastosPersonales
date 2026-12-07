package com.karen.gastospersonales

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Movement(
    val id: Int,
    val description: String,
    val amount: Double,
    val type: String
)

class ExpenseDatabase(context: Context) : SQLiteOpenHelper(context, "expenses.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE movements (id INTEGER PRIMARY KEY AUTOINCREMENT, description TEXT NOT NULL, amount REAL NOT NULL, type TEXT NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // No se requieren cambios de estructura en esta versión.
    }

    fun addMovement(description: String, amount: Double, type: String) {
        val values = ContentValues().apply {
            put("description", description)
            put("amount", amount)
            put("type", type)
        }
        writableDatabase.insert("movements", null, values)
    }

    fun getMovements(): List<Movement> {
        val result = mutableListOf<Movement>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, description, amount, type FROM movements ORDER BY id DESC",
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                result.add(
                    Movement(
                        it.getInt(0),
                        it.getString(1),
                        it.getDouble(2),
                        it.getString(3)
                    )
                )
            }
        }
        return result
    }
}
