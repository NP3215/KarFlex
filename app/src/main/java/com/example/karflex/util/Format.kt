package com.example.karflex.util

import java.util.Locale

/** 350000 -> "Rp 350.000" */
fun Int.toRupiah(): String =
    "Rp " + String.format(Locale.forLanguageTag("id-ID"), "%,d", this)
