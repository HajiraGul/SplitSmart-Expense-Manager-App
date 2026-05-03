package com.example.splitsmart

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.MaterialAutoCompleteTextView

class Budget_Management_Activity : AppCompatActivity() {

    private var loggedInEmail: String = ""
    private lateinit var db: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_budget_management)

        loggedInEmail = intent.getStringExtra("loggedInEmail") ?: ""
        db = UserDatabaseHelper(this)

        val edtBudget = findViewById<EditText>(R.id.etNewBudget)
        val btnSave = findViewById<Button>(R.id.btnSaveBudget)
        val txtCurrent = findViewById<TextView>(R.id.tvCurrentBudget)
        val monthDropdown = findViewById<MaterialAutoCompleteTextView>(R.id.spinnerEffectiveFrom)

        val months = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, months)
        monthDropdown.setAdapter(adapter)

        monthDropdown.setOnClickListener { monthDropdown.showDropDown() }

        // Show previous month's budget when selected
        monthDropdown.setOnItemClickListener { _, _, position, _ ->
            val month = months[position]

            val previousBudget = db.getMonthlyBudget(loggedInEmail, month)

            txtCurrent.text =
                if (previousBudget > 0)
                    "Last set budget: PKR $previousBudget"
                else
                    "No previous budget set for this month"

            edtBudget.setText("") // clear input
        }

        btnSave.setOnClickListener {
            val amountText = edtBudget.text.toString().trim()
            val month = monthDropdown.text.toString().trim()

            if (amountText.isEmpty()) {
                Toast.makeText(this, "Enter budget amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (month.isEmpty()) {
                Toast.makeText(this, "Select month", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountText.toDouble()

            val success = db.saveMonthlyBudget(loggedInEmail, month, amount)

            if (success)
                Toast.makeText(this, "Budget updated successfully!", Toast.LENGTH_SHORT).show()
            else
                Toast.makeText(this, "Error saving budget!", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, DashBoard_Screen_Activity::class.java)
            intent.putExtra("loggedInEmail", loggedInEmail)
            startActivity(intent)
            finish()
        }

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            val intent = Intent(this, DashBoard_Screen_Activity::class.java)
            intent.putExtra("loggedInEmail", loggedInEmail)
            startActivity(intent)
            finish()
        }
    }
}
