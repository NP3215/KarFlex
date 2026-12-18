package com.example.karflex

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.ActivityRegisterBinding
import com.example.karflex.util.applySystemBarsPadding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        db = DatabaseHelper(this)

        binding.btnRegister.setOnClickListener { register() }
        binding.tvLogin.setOnClickListener { goToLogin() }
    }

    private fun register() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val phone = binding.etPhone.text.toString().trim()

        when {
            username.isEmpty() || password.isEmpty() || phone.isEmpty() ->
                toast("All fields must be filled")

            db.isUsernameTaken(username) ->
                toast("Username is already registered")

            password.length < 6 ->
                toast("Password must be at least 6 characters")

            phone.length < 10 || !phone.all { it.isDigit() } ->
                toast("Phone number must be at least 10 digits")

            else -> {
                val id = db.registerUser(username, password, phone)
                if (id == -1L) {
                    toast("Registration failed, please try again")
                } else {
                    toast("Registration successful, please log in")
                    goToLogin()
                }
            }
        }
    }

    private fun goToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
