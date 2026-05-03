package com.example.splitsmart

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.button.MaterialButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ForgotPassword_Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_forgot_password)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.forgot_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val emailLayout = findViewById<TextInputLayout>(R.id.emailLayout)
        val newPasswordLayout = findViewById<TextInputLayout>(R.id.newPasswordLayout)
        val confirmPasswordLayout = findViewById<TextInputLayout>(R.id.confirmPasswordLayout)

        val emailInput = findViewById<TextInputEditText>(R.id.emailInput)
        val newPasswordInput = findViewById<TextInputEditText>(R.id.newPasswordInput)
        val confirmPasswordInput = findViewById<TextInputEditText>(R.id.confirmPasswordInput)

        val btnResetPassword = findViewById<MaterialButton>(R.id.resetPasswordButton)
        val backToLogin = findViewById<TextView>(R.id.backToLogin)

        btnResetPassword.setOnClickListener {

            var isValid = true

            val email = emailInput.text.toString().trim()
            val newPass = newPasswordInput.text.toString().trim()
            val confirmPass = confirmPasswordInput.text.toString().trim()

            // EMAIL validation
            if (email.isEmpty()) {
                emailLayout.error = "Email is required"
                isValid = false
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailLayout.error = "Enter a valid email"
                isValid = false
            } else {
                emailLayout.error = null
            }

            // NEW PASSWORD validation
            if (newPass.isEmpty()) {
                newPasswordLayout.error = "New password is required"
                isValid = false
            } else if (newPass.length < 6) {
                newPasswordLayout.error = "Password must be at least 6 characters"
                isValid = false
            } else {
                newPasswordLayout.error = null
            }

            // CONFIRM PASSWORD validation
            if (confirmPass.isEmpty()) {
                confirmPasswordLayout.error = "Confirm your password"
                isValid = false
            } else if (confirmPass != newPass) {
                confirmPasswordLayout.error = "Passwords do not match"
                isValid = false
            } else {
                confirmPasswordLayout.error = null
            }

            if (isValid) {

                val db = UserDatabaseHelper(this)

                // CHECK IF EMAIL EXISTS
                if (!db.checkEmail(email)) {
                    Toast.makeText(this, "Invalid email! No user found.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // UPDATE PASSWORD
                val updated = db.updatePassword(email, newPass)

                if (updated) {
                    Toast.makeText(this, "Password reset successfully!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, Login_Activity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Failed to update password!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        backToLogin.setOnClickListener {
            startActivity(Intent(this, Login_Activity::class.java))
            finish()
        }
    }
}
