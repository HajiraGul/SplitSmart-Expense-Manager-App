package com.example.splitsmart

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class Profile_Activity : AppCompatActivity() {

    private lateinit var db: UserDatabaseHelper
    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnUpdate: MaterialButton

    private var loggedInEmail: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        // Retrieve login email
        loggedInEmail = intent.getStringExtra("loggedInEmail") ?: ""

        db = UserDatabaseHelper(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnUpdate = findViewById(R.id.btnUpdateProfile)

        etEmail.isEnabled = false // Email cannot be changed

        loadUserDetails()

        btnUpdate.setOnClickListener {
            updateUserDetails()
        }

        val backBtn = findViewById<ImageView>(R.id.ivBack)
        backBtn.setOnClickListener {
            val intent = Intent(this, DashBoard_Screen_Activity::class.java)
            intent.putExtra("loggedInEmail", loggedInEmail)
            startActivity(intent)
            finish()
        }
    }

    private fun loadUserDetails() {
        val user = db.getUserByEmail(loggedInEmail)

        if (user != null) {
            etName.setText(user.name)
            etEmail.setText(user.email)
            etPassword.setText(user.password)
        }
    }


    private fun updateUserDetails() {
        val newName = etName.text.toString().trim()
        val newPassword = etPassword.text.toString().trim()

        if (newName.isEmpty() || newPassword.isEmpty()) {
            Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        val success = db.updateUser(loggedInEmail, newName, newPassword)

        if (success) {
            Toast.makeText(this, "Profile Updated", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show()
        }
    }
}
