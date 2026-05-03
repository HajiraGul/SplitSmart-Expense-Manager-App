package com.example.splitsmart

import android.graphics.Typeface
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ExpenseDetailsActivity : AppCompatActivity() {

    private lateinit var db: UserDatabaseHelper
    private var expenseId: Int = -1
    private var loggedInEmail: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_expense_details)

        db = UserDatabaseHelper(this)

        expenseId = intent.getIntExtra("expense_id", -1)
        loggedInEmail = intent.getStringExtra("loggedInEmail") ?: ""

        // Back
        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        if (expenseId == -1) return

        loadExpenseDetails()
    }

    private fun loadExpenseDetails() {

        val expense = db.getRecentExpenses(loggedInEmail, 100)
            .find { it.id == expenseId } ?: return

        val tvTitle = findViewById<TextView>(R.id.tvExpenseTitle)
        val tvAmount = findViewById<TextView>(R.id.tvTotalAmount)
        val friendsContainer = findViewById<LinearLayout>(R.id.layoutFriends)

        tvTitle.text = expense.title
        tvAmount.text = "Total Amount: PKR ${"%.2f".format(expense.amount)}"

        val friends = db.getFriendsForExpense(expenseId)
        val participants = friends.size + 1
        val individualShare = expense.amount / participants

        // --- YOU ---
        friendsContainer.addView(createRow("You", individualShare, true))

        // --- FRIENDS ---
        friends.forEach {
            friendsContainer.addView(createRow(it.name, individualShare, false))
        }
    }

    private fun createRow(name: String, amount: Double, isYou: Boolean): LinearLayout {

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.setPadding(16, 16, 16, 16)
        row.setBackgroundResource(R.drawable.card_rounded_light_small)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 8, 0, 8)
        row.layoutParams = params

        val nameTv = TextView(this)
        nameTv.text = name
        nameTv.textSize = 16f
        if (isYou) nameTv.setTypeface(null, Typeface.BOLD)

        val amountTv = TextView(this)
        amountTv.text = "PKR ${"%.2f".format(amount)}"
        amountTv.textSize = 15f
        amountTv.setPadding(20, 0, 0, 0)

        row.addView(nameTv)
        row.addView(amountTv)

        return row
    }
}
