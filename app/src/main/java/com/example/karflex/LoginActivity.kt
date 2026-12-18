package com.example.karflex

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.data.User
import com.example.karflex.databinding.ActivityLoginBinding
import com.example.karflex.util.SmsHelper
import com.example.karflex.util.applySystemBarsPadding
import kotlin.random.Random

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var db: DatabaseHelper

    /** User yang sudah lolos validasi, menunggu izin SMS jika belum diberikan. */
    private var pendingUser: User? = null

    private val smsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val user = pendingUser
            if (granted && user != null) {
                sendOtpAndContinue(user)
            } else {
                toast("SMS permission is required to send the OTP code")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        db = DatabaseHelper(this)

        binding.btnLogin.setOnClickListener { login() }
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (username.isEmpty()) {
            toast("Username must be filled")
            return
        }
        if (password.isEmpty()) {
            toast("Password must be filled")
            return
        }

        val user = db.login(username, password)
        if (user == null) {
            toast("Username or password is incorrect")
            return
        }

        pendingUser = user
        val hasPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            sendOtpAndContinue(user)
        } else {
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        }
    }

    private fun sendOtpAndContinue(user: User) {
        // 4 angka acak, contoh "0731"
        val otp = Random.nextInt(0, 10000).toString().padStart(4, '0')

        // TODO: hapus baris Log ini sebelum dikumpulkan. Hanya untuk testing di emulator.
        Log.d("KarFlex-OTP", "OTP for ${user.username}: $otp")

        val sent = SmsHelper.send(this, user.phoneNumber, "Your KarFlex OTP code is $otp")
        if (!sent) {
            toast("Failed to send the OTP SMS, please try again")
            return
        }

        startActivity(
            Intent(this, OtpActivity::class.java)
                .putExtra(OtpActivity.EXTRA_USER_ID, user.userId)
                .putExtra(OtpActivity.EXTRA_OTP, otp)
        )
    }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
