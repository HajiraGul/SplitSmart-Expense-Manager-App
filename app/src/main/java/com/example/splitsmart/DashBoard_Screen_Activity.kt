package com.example.splitsmart

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DashBoard_Screen_Activity : AppCompatActivity() {

    private var loggedInEmail: String = ""
    private lateinit var db: UserDatabaseHelper

    private lateinit var totalBudgetText: TextView
    private lateinit var totalSpentText: TextView
    private lateinit var remainingBudgetAmountCard: TextView
    private lateinit var budgetProgressBar: ProgressBar
    private lateinit var expensesRecyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dash_board_screen)

        loggedInEmail = intent.getStringExtra("loggedInEmail") ?: ""
        db = UserDatabaseHelper(this)

        // Window Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.home_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // UI Elements
        totalBudgetText = findViewById(R.id.remainingBudgetText)
        totalSpentText = findViewById(R.id.totalSpentAmount)
        remainingBudgetAmountCard = findViewById(R.id.remainingBudgetAmountCard)
        budgetProgressBar = findViewById(R.id.budgetProgressBar)

        // RecyclerView
        expensesRecyclerView = findViewById(R.id.expensesRecyclerView)
        expensesRecyclerView.layoutManager = LinearLayoutManager(this)

        // Initial load
        updateDashboardTotals()
        loadRecentExpenses()

        // About
        findViewById<ImageView>(R.id.infoIcon).setOnClickListener {
            startActivity(Intent(this, About_Activity::class.java))
        }

        // Settings Menu
        findViewById<ImageView>(R.id.settingsIcon).setOnClickListener {
            val popup = PopupMenu(this, it)
            popup.menu.add("Profile")
            popup.menu.add("Manage Budget")
            popup.menu.add("Logout")

            popup.setOnMenuItemClickListener { item ->
                when (item.title.toString()) {
                    "Profile" -> {
                        val i = Intent(this, Profile_Activity::class.java)
                        i.putExtra("loggedInEmail", loggedInEmail)
                        startActivity(i)
                    }

                    "Manage Budget" -> {
                        val i = Intent(this, Budget_Management_Activity::class.java)
                        i.putExtra("loggedInEmail", loggedInEmail)
                        startActivity(i)
                    }

                    "Logout" -> {
                        val i = Intent(this, Landing_Page_Activity::class.java)
                        i.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(i)
                        finish()
                    }
                }
                true
            }
            popup.show()
        }

        // Notifications
        findViewById<ImageView>(R.id.notificationIcon).setOnClickListener {
            val i = Intent(this, Notifications_Activity::class.java)
            i.putExtra("loggedInEmail", loggedInEmail)
            startActivity(i)
        }

        // Expense Prediction
        findViewById<ImageView>(R.id.expenseIcon).setOnClickListener {
            val i = Intent(this, Expense_Prediction_Activity::class.java)
            i.putExtra("loggedInEmail", loggedInEmail)
            startActivity(i)
        }

        // Scan Receipt
        findViewById<LinearLayout>(R.id.scanReceipt).setOnClickListener {
            val i = Intent(this, Receipt_Scan_Activity::class.java)
            i.putExtra("loggedInEmail", loggedInEmail)
            startActivity(i)
        }

        // Add Expense
        findViewById<LinearLayout>(R.id.addExpenseCard).setOnClickListener {
            val i = Intent(this, Expense_Screen_Activity::class.java)
            i.putExtra("loggedInEmail", loggedInEmail)
            startActivity(i)
        }

        // View Friends
        findViewById<LinearLayout>(R.id.viewFriendsCard).setOnClickListener {
            val i = Intent(this, FriendsListActivity::class.java)
            i.putExtra("loggedInEmail", loggedInEmail)
            startActivity(i)
        }
    }

    // 🔥 Refresh dashboard every time screen comes back
    override fun onResume() {
        super.onResume()
        updateDashboardTotals()
        loadRecentExpenses()
    }

    // ✅ Load recent expenses safely
    private fun loadRecentExpenses() {
        val recentExpenses = db.getRecentExpenses(loggedInEmail, 5)
        expensesRecyclerView.adapter =
            ExpensesAdapter(recentExpenses, loggedInEmail)
    }

    // ⭐ Formats money consistently
    private fun formatAmount(amount: Double): String {
        return "PKR %.2f".format(amount)
    }

    // ⭐ Updates TOTAL SPENT, TOTAL BUDGET, REMAINING BUDGET
    private fun updateDashboardTotals() {

        val totalSpent = db.getUserTotalSpent(loggedInEmail)
        totalSpentText.text = formatAmount(totalSpent)

        val latestBudget = db.getLatestMonthBudget(loggedInEmail)
        totalBudgetText.text = formatAmount(latestBudget)

        val remainingBudget = latestBudget - totalSpent
        remainingBudgetAmountCard.text = formatAmount(remainingBudget)

        val percentage =
            if (latestBudget > 0) ((totalSpent / latestBudget) * 100).toInt()
            else 0

        budgetProgressBar.progress = percentage
    }
}
