package com.example.karflex.util

import android.widget.ImageView
import com.example.karflex.R

object ImageUtil {

    /**
     * Menampilkan gambar kendaraan dari res/drawable berdasarkan nama file.
     * "Avanza.jpg", "avanza" atau "asset/avanza.jpg" semuanya menjadi drawable "avanza".
     * Jika tidak ditemukan, tampilkan logo KarFlex.
     *
     * Catatan: jika field Image di JSON ternyata berupa URL, ganti dengan
     * pemuatan gambar lewat Volley (ImageRequest).
     */
    fun setVehicleImage(view: ImageView, imageName: String) {
        val baseName = imageName
            .substringAfterLast('/')
            .substringBeforeLast('.')
            .lowercase()
        val resId = view.resources.getIdentifier(baseName, "drawable", view.context.packageName)
        view.setImageResource(if (resId != 0) resId else R.drawable.ic_karflex_logo)
    }
}
