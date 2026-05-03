package com.example.splitsmart

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class About_Activity : AppCompatActivity() {

    private var loggedInEmail: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_about)

        loggedInEmail = intent.getStringExtra("loggedInEmail") ?: ""

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val backArrow = findViewById<ImageView>(R.id.ivBack)
        backArrow.setOnClickListener { goBackToDashboard() }

        // ---------------- AndroidX Back Dispatcher ----------------
        onBackPressedDispatcher.addCallback(this) {
            goBackToDashboard()
        }
    }

    private fun goBackToDashboard() {
        val intent = Intent(this, DashBoard_Screen_Activity::class.java)
        intent.putExtra("loggedInEmail", loggedInEmail)
        startActivity(intent)
        finish()
    }
}
