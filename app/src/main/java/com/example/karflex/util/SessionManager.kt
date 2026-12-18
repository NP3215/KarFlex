package com.example.karflex.util

import android.content.Context
import androidx.core.content.edit

/**
 * Menyimpan siapa user yang sedang login (hanya UserID).
 * Dipakai oleh semua halaman untuk tahu data milik siapa yang ditampilkan.
 */
class SessionManager(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences("karflex_session", Context.MODE_PRIVATE)

    fun saveUser(userId: Int) = prefs.edit { putInt(KEY_USER_ID, userId) }

    /** @return UserID yang login, atau -1 jika belum login. */
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun isLoggedIn(): Boolean = getUserId() != -1

    fun logout() = prefs.edit { remove(KEY_USER_ID) }

    private companion object {
        const val KEY_USER_ID = "user_id"
    }
}
