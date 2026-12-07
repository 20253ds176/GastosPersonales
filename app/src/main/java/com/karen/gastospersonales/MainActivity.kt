package com.karen.gastospersonales

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import java.text.NumberFormat
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var database: ExpenseDatabase
    private lateinit var balanceText: TextView
    private lateinit var incomeText: TextView
    private lateinit var expensesText: TextView
    private lateinit var emptyText: TextView
    private lateinit var movementsLayout: LinearLayout
    private val moneyFormat = NumberFormat.getCurrencyInstance(Locale("es", "MX"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        database = ExpenseDatabase(this)
        balanceText = findViewById(R.id.txtBalance)
        incomeText = findViewById(R.id.txtIncome)
        expensesText = findViewById(R.id.txtExpenses)
        emptyText = findViewById(R.id.txtEmpty)
        movementsLayout = findViewById(R.id.listMovements)

        findViewById<Button>(R.id.btnAdd).setOnClickListener { showAddDialog() }
        refreshScreen()
    }

    private fun showAddDialog() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
        }

        val descriptionInput = EditText(this).apply {
            hint = "Descripción (ej. Comida)"
            isSingleLine = true
        }
        val amountInput = EditText(this).apply {
            hint = "Cantidad"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            isSingleLine = true
        }
        val typeSpinner = Spinner(this)
        typeSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Gasto", "Ingreso")
        )

        content.addView(descriptionInput)
        content.addView(amountInput)
        content.addView(typeSpinner)

        AlertDialog.Builder(this)
            .setTitle("Nuevo movimiento")
            .setView(content)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar") { _, _ ->
                val description = descriptionInput.text.toString().trim()
                val amount = amountInput.text.toString().trim().replace(',', '.').toDoubleOrNull()
                if (description.isEmpty() || amount == null || amount <= 0) {
                    Toast.makeText(this, "Ingresa una descripción y una cantidad válida", Toast.LENGTH_SHORT).show()
                } else {
                    val type = if (typeSpinner.selectedItemPosition == 0) "Gasto" else "Ingreso"
                    database.addMovement(description, amount, type)
                    refreshScreen()
                }
            }
            .show()
    }

    private fun refreshScreen() {
        val movements = database.getMovements()
        val income = movements.filter { it.type == "Ingreso" }.sumOf { it.amount }
        val expenses = movements.filter { it.type == "Gasto" }.sumOf { it.amount }

        balanceText.text = moneyFormat.format(income - expenses)
        incomeText.text = moneyFormat.format(income)
        expensesText.text = moneyFormat.format(expenses)

        movementsLayout.removeAllViews()
        emptyText.visibility = if (movements.isEmpty()) View.VISIBLE else View.GONE

        movements.forEach { movement ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(14, 14, 14, 14)
                setBackgroundResource(R.drawable.card_background)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.bottomMargin = 10
                layoutParams = params
            }

            val details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            val description = TextView(this).apply {
                text = movement.description
                textSize = 15f
                setTextColor(Color.WHITE)
            }
            val type = TextView(this).apply {
                text = movement.type
                textSize = 12f
                setTextColor(Color.LTGRAY)
            }
            details.addView(description)
            details.addView(type)

            val amount = TextView(this).apply {
                text = (if (movement.type == "Gasto") "− " else "+ ") + moneyFormat.format(movement.amount)
                textSize = 14f
                setTextColor(if (movement.type == "Gasto") Color.rgb(255, 119, 119) else Color.rgb(66, 214, 178))
                setTypeface(null, android.graphics.Typeface.BOLD)
                gravity = Gravity.END
            }

            row.addView(details, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(amount)
            movementsLayout.addView(row)
        }
    }
}
