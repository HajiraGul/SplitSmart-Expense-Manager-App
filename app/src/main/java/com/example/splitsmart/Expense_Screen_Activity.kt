package com.example.splitsmart

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

class Expense_Screen_Activity : AppCompatActivity() {

    private lateinit var selectFriendsCard: LinearLayout
    private lateinit var layoutSelectedFriends: LinearLayout
    private lateinit var spinnerCategory: AutoCompleteTextView
    private lateinit var btnSave: MaterialButton

    private lateinit var db: UserDatabaseHelper
    private var loggedInEmail: String = ""

    // List of selected friends
    private val selectedFriends = mutableListOf<FriendModel>()

    // Activity Result Launcher for selecting a friend
    private val selectFriendLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == RESULT_OK && result.data != null) {

                val id = result.data!!.getIntExtra("friend_id", -1)
                val name = result.data!!.getStringExtra("friend_name") ?: ""
                val email = result.data!!.getStringExtra("friend_email") ?: ""
                val phone = result.data!!.getStringExtra("friend_phone") ?: ""

                val friend = FriendModel(id, name, phone, email)
                selectedFriends.add(friend)

                addFriendToUI(friend)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_expense_screen)

        db = UserDatabaseHelper(this)
        loggedInEmail = intent.getStringExtra("loggedInEmail") ?: ""

        selectFriendsCard = findViewById(R.id.selectFriendsCard)
        layoutSelectedFriends = findViewById(R.id.layoutSelectedFriends)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        btnSave = findViewById(R.id.btnSave)

        // Dropdown categories
        val categories = listOf(
            "Food", "Transport", "Shopping", "Utilities", "Health",
            "Education", "Entertainment", "Travel", "Other"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            categories
        )
        spinnerCategory.setAdapter(adapter)
        spinnerCategory.setOnClickListener { spinnerCategory.showDropDown() }

        // Open friends list
        selectFriendsCard.setOnClickListener {
            val intent = Intent(this, FriendsListActivity::class.java)
            selectFriendLauncher.launch(intent)
        }

        // SAVE EXPENSE → store in DB, then go to SplitCalculation
        btnSave.setOnClickListener {
            val title = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etExpenseTitle).text?.toString()?.trim()
                ?: ""
            val amountText = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etAmount).text?.toString()?.trim()
                ?: ""
            val category = spinnerCategory.text?.toString()?.trim() ?: ""

            if (title.isEmpty() || amountText.isEmpty() || category.isEmpty()) {
                android.widget.Toast.makeText(this, "Please fill title, category and amount", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = try {
                amountText.toDouble()
            } catch (e: Exception) {
                android.widget.Toast.makeText(this, "Enter valid amount", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedFriends.isEmpty()) {
                android.widget.Toast.makeText(this, "Please add at least one friend", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Insert expense
            val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

// --- SHARE CALCULATION ---
            val totalPeople = selectedFriends.size + 1
            val userShare = amount / totalPeople

            val expenseIdLong = db.insertExpense(
                title,
                category,
                amount,
                userShare,        // ⭐ CORRECT POSITION
                dateStr,
                loggedInEmail     // ⭐ LAST PARAMETER
            )




            if (expenseIdLong <= 0) {
                android.widget.Toast.makeText(this, "Failed to save expense", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val expenseId = expenseIdLong.toInt()

            // Link friends to expense with status = Pending
            for (f in selectedFriends) {
                if (f.id > 0) {
                    db.linkFriendToExpenseWithStatus(expenseId, f.id, "Pending")
                }
            }

            // Prepare arrays to send to SplitCalculation
            val ids = ArrayList<Int>()
            val names = ArrayList<String>()
            val emails = ArrayList<String>()
            val phones = ArrayList<String>()

            for (f in selectedFriends) {
                ids.add(f.id)
                names.add(f.name)
                emails.add(f.email)
                phones.add(f.phone)
            }

            // Start SplitCalculation and pass data
            val i = Intent(this, SplitCalculation::class.java)
            i.putIntegerArrayListExtra("friend_ids", ids)
            i.putStringArrayListExtra("friend_names", names)
            i.putStringArrayListExtra("friend_emails", emails)
            i.putStringArrayListExtra("friend_phones", phones)

            i.putExtra("expense_id", expenseId)
            i.putExtra("expense_title", title)
            i.putExtra("expense_amount", amount)
            i.putExtra("loggedInEmail", loggedInEmail)

            startActivity(i)
        }
    }

    private fun addFriendToUI(friend: FriendModel) {
        val tv = TextView(this)
        tv.text = "${friend.name}\n${friend.email}"
        tv.textSize = 16f
        tv.setPadding(10, 10, 10, 10)

        layoutSelectedFriends.addView(tv)
    }
}
