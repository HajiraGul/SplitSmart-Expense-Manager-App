package com.example.splitsmart

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Notifications_Activity : AppCompatActivity() {

    private var loggedInEmail: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notifications)

        loggedInEmail = intent.getStringExtra("loggedInEmail") ?: ""

        // Back button
        val backBtn = findViewById<ImageView>(R.id.ivBack)
        backBtn.setOnClickListener {
            val intent = Intent(this, DashBoard_Screen_Activity::class.java)
            intent.putExtra("loggedInEmail", loggedInEmail)
            startActivity(intent)
            finish()
        }

        // RecyclerView setup
        val rv = findViewById<RecyclerView>(R.id.rvNotifications)
        rv.layoutManager = LinearLayoutManager(this)

        // Dummy notifications (replace with SQLite later)
        val notifications = listOf(
            NotificationModel("Budget limit reached", "You've used 90% of your total budget.", "2 hours ago"),
            NotificationModel("New Expense Added", "You added 500 PKR to Food category.", "5 hours ago"),
            NotificationModel("Monthly Report Ready", "Your spending report for January is ready.", "Yesterday"),
            NotificationModel("Welcome to SplitSmart!", "Let’s start managing your finances smartly.", "2 days ago")
        )

        rv.adapter = NotificationsAdapter(notifications)

        // Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
