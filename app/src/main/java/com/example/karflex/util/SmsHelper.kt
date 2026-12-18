package com.example.karflex.util

import android.content.Context
import android.os.Build
import android.telephony.SmsManager

object SmsHelper {

    /**
     * Mengirim SMS teks. Permission SEND_SMS harus sudah diberikan sebelum memanggil ini.
     * @return true jika perintah kirim berhasil dijalankan.
     */
    @Suppress("DEPRECATION")
    fun send(context: Context, phoneNumber: String, message: String): Boolean {
        return try {
            val smsManager: SmsManager =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(SmsManager::class.java)
                } else {
                    SmsManager.getDefault()
                }
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            true
        } catch (e: Exception) {
            false
        }
    }
}
