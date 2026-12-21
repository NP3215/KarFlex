package com.example.karflex.util

import android.widget.ImageView
import com.example.karflex.R

object ImageUtil {
    fun setVehicleImage(view: ImageView, imageName: String) {
        val baseName = imageName
            .substringAfterLast('/')
            .substringBeforeLast('.')
            .lowercase()
        val resId = view.resources.getIdentifier(baseName, "drawable", view.context.packageName)
        view.setImageResource(if (resId != 0) resId else R.drawable.ic_karflex_logo)
    }
}
