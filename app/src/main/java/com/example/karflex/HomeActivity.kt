package com.example.karflex

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.karflex.databinding.ActivityHomeBinding
import com.example.karflex.util.applySystemBarsPadding

/**
 * PLACEHOLDER dari Anggota 1 supaya alur Login -> OTP -> Home bisa diuji.
 * Anggota 2 silakan ganti isi file ini dan activity_home.xml dengan
 * Bottom Navigation (Browse, My Rental, Profile).
 */
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()
    }
}
