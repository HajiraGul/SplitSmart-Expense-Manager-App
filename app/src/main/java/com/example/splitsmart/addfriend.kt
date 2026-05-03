package com.example.splitsmart

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class AddFriendActivity : AppCompatActivity() {

    private lateinit var db: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_addfriend)

        db = UserDatabaseHelper(this)

        val inputName = findViewById<TextInputEditText>(R.id.input_name)
        val inputPhone = findViewById<TextInputEditText>(R.id.input_phone)
        val inputEmail = findViewById<TextInputEditText>(R.id.input_email)

        val saveBtn = findViewById<MaterialButton>(R.id.save_button)
        val cancelBtn = findViewById<MaterialButton>(R.id.cancel_button)

        // Back arrow finishes activity
        val backArrow = findViewById<ImageView>(R.id.back_arrow)
        backArrow.setOnClickListener { finish() }

        cancelBtn.setOnClickListener { finish() }

        saveBtn.setOnClickListener {
            val name = inputName.text?.toString()?.trim() ?: ""
            val phone = inputPhone.text?.toString()?.trim() ?: ""
            val email = inputEmail.text?.toString()?.trim() ?: ""

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val inserted = db.addFriend(name, phone, email)
            if (inserted) {
                Toast.makeText(this, "Friend added successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Error saving friend (duplicate email?)", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
