package com.example.mymusicplaylist

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mymusicplaylist.backend.LocalDatabase
import com.example.mymusicplaylist.backend.UserSession

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login) // Frontend team handles this XML layout file

        val editUser = findViewById<EditText>(R.id.editUsername)
        val editPass = findViewById<EditText>(R.id.editPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        val db = LocalDatabase(this)

        // 1. Handle Registration Workflow
        btnRegister.setOnClickListener {
            val username = editUser.text.toString().trim()
            val password = editPass.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill out all input fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val isRegistered = db.registerUser(username, password)
            if (isRegistered) {
                Toast.makeText(this, "Registration Successful! You can login now.", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Username is already taken!", Toast.LENGTH_SHORT).show()
            }
        }

        // 2. Handle Login Workflow
        btnLogin.setOnClickListener {
            val username = editUser.text.toString().trim()
            val password = editPass.text.toString().trim()

            val isValidUser = db.loginUser(username, password)
            if (isValidUser) {
                // Save username globally to manage session state configuration
                UserSession.activeUsername = username

                // Redirect to the main music library layout screen view
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish() // Closes Login screen completely
            } else {
                Toast.makeText(this, "Invalid credentials profile verified", Toast.LENGTH_SHORT).show()
            }
        }
    }
}