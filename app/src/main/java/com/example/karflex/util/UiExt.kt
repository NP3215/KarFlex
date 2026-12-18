package com.example.karflex.util

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Pada target SDK 35+ aplikasi tampil edge-to-edge (isi layar sampai ke bawah
 * status bar dan navigation bar). Fungsi ini memberi padding agar isi tidak
 * tertutup bar sistem maupun keyboard. Pasang pada view paling luar tiap Activity.
 */
fun View.applySystemBarsPadding() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        )
        v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        insets
    }
}
