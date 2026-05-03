package com.example.splitsmart

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SettlementSummary : AppCompatActivity() {

    private lateinit var db: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settlement_summary)

        db = UserDatabaseHelper(this)

        // Back arrow click
        val backArrow = findViewById<ImageView>(R.id.back_arrow)
        backArrow.setOnClickListener {
            finish()
        }

        // Read data sent from SplitCalculation
        val loggedInEmail = intent.getStringExtra("loggedInEmail") ?: ""
        val expenseId = intent.getIntExtra("expense_id", -1)
        val expenseTitle = intent.getStringExtra("expense_title") ?: ""
        val splitAmount = intent.getDoubleExtra("split_amount", 0.0)

        val friendIds = intent.getIntegerArrayListExtra("friend_ids") ?: arrayListOf()
        val friendNames = intent.getStringArrayListExtra("friend_names") ?: arrayListOf()
        val friendEmails = intent.getStringArrayListExtra("friend_emails") ?: arrayListOf()
        val friendPhones = intent.getStringArrayListExtra("friend_phones") ?: arrayListOf()

        // payer name (logged in user)
        val payer = db.getUserByEmail(loggedInEmail)
        val payerName = payer?.name ?: "You"

        val container = findViewById<LinearLayout>(R.id.settlementContainer)

        // If no friends selected show a message
        if (friendIds.isEmpty()) {
            val tv = TextView(this)
            tv.text = "No participants added."
            tv.textSize = 16f
            tv.setPadding(12, 12, 12, 12)
            container.addView(tv)
        } else {

            // For each friend create a settlement card
            for (i in friendIds.indices) {
                val fname =
                    friendNames.getOrNull(i) ?: friendEmails.getOrNull(i) ?: "Friend"
                val amountText = "Amount: PKR ${String.format("%.2f", splitAmount)}"

                val card = LinearLayout(this)
                val cardParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                cardParams.setMargins(0, 8, 0, 8)
                card.layoutParams = cardParams
                card.orientation = LinearLayout.HORIZONTAL
                card.setPadding(14, 14, 14, 14)
                card.setBackgroundResource(R.drawable.settlement_item_bg)
                card.elevation = 4f
                card.gravity = Gravity.CENTER_VERTICAL

                val iv = ImageView(this)
                val ivParams = LinearLayout.LayoutParams(48.dp, 48.dp)
                iv.layoutParams = ivParams
                iv.setImageResource(R.drawable.f1)
                iv.scaleType = ImageView.ScaleType.CENTER_CROP

                val v = LinearLayout(this)
                val vParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                vParams.setMargins(12, 0, 0, 0)
                v.layoutParams = vParams
                v.orientation = LinearLayout.VERTICAL

                val titleTv = TextView(this)
                titleTv.text = "$fname should pay $payerName"
                titleTv.setTypeface(null, Typeface.BOLD)
                titleTv.textSize = 15f

                val amountTv = TextView(this)
                amountTv.text = amountText
                amountTv.textSize = 13f
                amountTv.setTextColor(resources.getColor(android.R.color.darker_gray))
                amountTv.setPadding(0, 6, 0, 0)

                v.addView(titleTv)
                v.addView(amountTv)

                card.addView(iv)
                card.addView(v)

                container.addView(card)
            }
        }

        // ✅ DONE BUTTON → Go to Dashboard
        val btnDone = findViewById<Button>(R.id.btnDone)
        btnDone.setOnClickListener {
            val intent = Intent(this, DashBoard_Screen_Activity::class.java)
            intent.putExtra("loggedInEmail", loggedInEmail)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    // dp to px helper
    private val Int.dp: Int
        get() = (this * resources.displayMetrics.density).toInt()
}
