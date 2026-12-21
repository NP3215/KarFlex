package com.example.karflex.util

import java.util.Locale
fun Int.toRupiah(): String =
    "Rp " + String.format(Locale.forLanguageTag("id-ID"), "%,d", this)
