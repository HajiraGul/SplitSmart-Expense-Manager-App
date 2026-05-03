package com.example.splitsmart

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplitCalculation : AppCompatActivity() {

    private lateinit var db: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splitcalculation)

        db = UserDatabaseHelper(this)

        // Back arrow → go back to expense screen
        val backArrow = findViewById<ImageView>(R.id.back_arrow)
        backArrow.setOnClickListener {
            val intent = Intent(this, Expense_Screen_Activity::class.java)
            startActivity(intent)
            finish()
        }

        // Read passed intent data
        val expenseId = intent.getIntExtra("expense_id", -1)
        val expenseTitle = intent.getStringExtra("expense_title") ?: ""
        val totalAmount = intent.getDoubleExtra("expense_amount", 0.0)
        val loggedInEmail = intent.getStringExtra("loggedInEmail") ?: ""

        // Friend arrays
        val friendIds = intent.getIntegerArrayListExtra("friend_ids") ?: arrayListOf()
        val friendNames = intent.getStringArrayListExtra("friend_names") ?: arrayListOf()
        val friendEmails = intent.getStringArrayListExtra("friend_emails") ?: arrayListOf()
        val friendPhones = intent.getStringArrayListExtra("friend_phones") ?: arrayListOf()

        val participantsContainer = findViewById<LinearLayout>(R.id.participantsContainer)

        // Calculate split = total / (selectedFriends + 1)
        val numberOfParticipants = friendIds.size + 1
        val splitAmount = if (numberOfParticipants > 0) totalAmount / numberOfParticipants else 0.0

        // Show logged-in user at top
        val loggedInUser = db.getUserByEmail(loggedInEmail)
        val payerName = loggedInUser?.name ?: "You"

        // Create a row for the logged-in user (mark as Paid by default)
        val payerRow = createParticipantRow(
            name = "$payerName (You)",
            amount = String.format("%.2f", splitAmount) + " Rs",
            status = "Paid",
            expenseId = expenseId,
            friendId = -1, // not a friend id
            allowToggle = false
        )
        participantsContainer.addView(payerRow)

        // Add a separating divider
        val divider = View(this)
        val dividerParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            12
        )
        divider.layoutParams = dividerParams
        participantsContainer.addView(divider)

        // Add a row for each friend
        for (i in friendIds.indices) {
            val fid = friendIds[i]
            val name = friendNames.getOrNull(i) ?: friendEmails.getOrNull(i) ?: "Friend"
            // fetch status from DB (if you want live status) - but we'll show Pending initially
            // You can add query to read status if required

            val friendRow = createParticipantRow(
                name = name,
                amount = String.format("%.2f", splitAmount) + " Rs",
                status = "Pending",
                expenseId = expenseId,
                friendId = fid,
                allowToggle = true
            )

            participantsContainer.addView(friendRow)
        }

        // Confirm button → Settlement Summary
        val confirmBtn = findViewById<Button>(R.id.confirm_button)
        confirmBtn.setOnClickListener {
            val intent = Intent(this, SettlementSummary::class.java)

            // pass payer (logged in) email/name and calculated split amount
            intent.putExtra("loggedInEmail", loggedInEmail)
            intent.putExtra("expense_id", expenseId)
            intent.putExtra("expense_title", expenseTitle)
            intent.putExtra("split_amount", splitAmount)

            // pass friend lists as arraylists
            intent.putIntegerArrayListExtra("friend_ids", ArrayList(friendIds))
            intent.putStringArrayListExtra("friend_names", ArrayList(friendNames))
            intent.putStringArrayListExtra("friend_emails", ArrayList(friendEmails))
            intent.putStringArrayListExtra("friend_phones", ArrayList(friendPhones))

            startActivity(intent)
        }
    }

    /**
     * Creates a horizontal row view with (name | amount | status).
     * If allowToggle=true, tapping status toggles Paid/Pending and updates DB.
     */
    private fun createParticipantRow(
        name: String,
        amount: String,
        status: String,
        expenseId: Int,
        friendId: Int,
        allowToggle: Boolean
    ): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 12, 0, 0)
        row.layoutParams = params
        row.setPadding(10, 12, 10, 12)
        row.setBackgroundColor(Color.parseColor("#F7F3FF"))

        // Name
        val tvName = TextView(this)
        tvName.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        tvName.text = name
        tvName.textSize = 16f

        // Amount
        val tvAmount = TextView(this)
        tvAmount.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        tvAmount.text = amount
        tvAmount.textSize = 16f
        tvAmount.gravity = Gravity.CENTER_VERTICAL

        // Status
        val tvStatus = TextView(this)
        tvStatus.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        tvStatus.text = status
        tvStatus.textSize = 16f
        tvStatus.gravity = Gravity.CENTER
        tvStatus.setPadding(8, 6, 8, 6)
        if (status.equals("Paid", true)) {
            tvStatus.setTextColor(Color.parseColor("#1B5E20")) // green
        } else {
            tvStatus.setTextColor(Color.parseColor("#C62828")) // red
        }

        // If toggle allowed, set click listener to change status & update DB
        if (allowToggle) {
            tvStatus.setOnClickListener {
                val newStatus = if (tvStatus.text.toString().equals("Paid", true)) "Pending" else "Paid"
                tvStatus.text = newStatus
                if (newStatus.equals("Paid", true)) {
                    tvStatus.setTextColor(Color.parseColor("#1B5E20"))
                } else {
                    tvStatus.setTextColor(Color.parseColor("#C62828"))
                }

                // Update DB status (if expenseId and friendId valid)
                if (expenseId > 0 && friendId > 0) {
                    db.updateParticipantStatus(expenseId, friendId, newStatus)
                }
            }
        }

        row.addView(tvName)
        row.addView(tvAmount)
        row.addView(tvStatus)

        return row
    }
}
