package com.example.karflex

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.karflex.databinding.ActivityOtpBinding
import com.example.karflex.util.SessionManager
import com.example.karflex.util.applySystemBarsPadding

class OtpActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_OTP = "extra_otp"
    }

    private lateinit var binding: ActivityOtpBinding
    private var userId = -1
    private var expectedOtp = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        userId = intent.getIntExtra(EXTRA_USER_ID, -1)
        expectedOtp = intent.getStringExtra(EXTRA_OTP).orEmpty()

        // Halaman ini tidak boleh dibuka tanpa melewati Login
        if (userId == -1 || expectedOtp.isEmpty()) {
            finish()
            return
        }

        binding.btnVerify.setOnClickListener { verify() }
    }

    private fun verify() {
        val input = binding.etOtp.text.toString().trim()

        when {
            input.isEmpty() -> toast("OTP code must be filled")
            input != expectedOtp -> toast("Invalid OTP code")
            else -> {
                SessionManager(this).saveUser(userId)
                val intent = Intent(this, HomeActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
            }
        }
    }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
