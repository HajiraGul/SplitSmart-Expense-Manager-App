package com.example.splitsmart

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class Login_Activity : AppCompatActivity() {

    private lateinit var db: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        db = UserDatabaseHelper(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val loginButton = findViewById<Button>(R.id.loginButton)
        val signupLink = findViewById<TextView>(R.id.signupLink)
        val forgotPassword = findViewById<TextView>(R.id.forgotPassword)

        val emailLayout = findViewById<TextInputLayout>(R.id.emailLayout)
        val passwordLayout = findViewById<TextInputLayout>(R.id.passwordLayout)

        val emailEdit = findViewById<TextInputEditText>(R.id.emailEdit)
        val passwordEdit = findViewById<TextInputEditText>(R.id.passwordEdit)

        loginButton.setOnClickListener {

            val email = emailEdit.text.toString().trim()
            val password = passwordEdit.text.toString().trim()

            // Input validation
            if (email.isEmpty()) {
                emailLayout.error = "Email is required"
                return@setOnClickListener
            } else emailLayout.error = null

            if (password.isEmpty()) {
                passwordLayout.error = "Password is required"
                return@setOnClickListener
            } else passwordLayout.error = null

            // Check user
            if (db.checkUser(email, password)) {

                Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()

                val i = Intent(this, DashBoard_Screen_Activity::class.java)
                i.putExtra("loggedInEmail", email)  // ← ALWAYS PASS EMAIL
                startActivity(i)
                finish()

            } else {
                Toast.makeText(this, "Invalid Email or Password", Toast.LENGTH_SHORT).show()
            }
        }

        signupLink.setOnClickListener {
            startActivity(Intent(this, SignUp_Activity::class.java))
        }

        forgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPassword_Activity::class.java))
        }
    }
}
