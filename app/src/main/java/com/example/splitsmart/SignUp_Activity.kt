package com.example.splitsmart

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SignUp_Activity : AppCompatActivity() {

    private lateinit var db: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)

        db = UserDatabaseHelper(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val nameLayout = findViewById<TextInputLayout>(R.id.nameLayout)
        val emailLayout = findViewById<TextInputLayout>(R.id.emailLayout)
        val passwordLayout = findViewById<TextInputLayout>(R.id.passwordLayout)

        val nameInput = findViewById<TextInputEditText>(R.id.nameInput)
        val emailInput = findViewById<TextInputEditText>(R.id.emailInput)
        val passwordInput = findViewById<TextInputEditText>(R.id.passwordInput)

        val signupBtn = findViewById<MaterialButton>(R.id.signupButton)
        val loginTxt = findViewById<TextView>(R.id.loginLink)

        signupBtn.setOnClickListener {

            var isValid = true

            val name = nameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            // Name validation
            if (name.isEmpty()) {
                nameLayout.error = "Name is required"
                isValid = false
            } else if (name.length < 3) {
                nameLayout.error = "Name must be at least 3 characters"
                isValid = false
            } else nameLayout.error = null

            // Email validation
            if (email.isEmpty()) {
                emailLayout.error = "Email is required"
                isValid = false
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailLayout.error = "Enter a valid email"
                isValid = false
            } else emailLayout.error = null

            // Password validation
            if (password.isEmpty()) {
                passwordLayout.error = "Password is required"
                isValid = false
            } else if (password.length < 6) {
                passwordLayout.error = "Password must be at least 6 characters"
                isValid = false
            } else passwordLayout.error = null

            if (!isValid) return@setOnClickListener

            // Check if email already registered
            if (db.checkEmail(email)) {
                Toast.makeText(this, "Email already registered!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Insert into database
            val success = db.addUser(name, email, password)

            if (success) {
                Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, Login_Activity::class.java))
            } else {
                Toast.makeText(this, "Error creating account!", Toast.LENGTH_SHORT).show()
            }
        }

        loginTxt.setOnClickListener {
            startActivity(Intent(this, Login_Activity::class.java))
        }
    }
}
