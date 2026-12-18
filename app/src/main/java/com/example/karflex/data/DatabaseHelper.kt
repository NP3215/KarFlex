package com.example.karflex.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate

/**
 * Satu-satunya pintu akses SQLite untuk seluruh aplikasi.
 * Tabel mengikuti ERD di soal: Users, Vehicle, Rentals.
 */
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "karflex.db"
        private const val DB_VERSION = 1

        // Users
        const val T_USERS = "Users"
        const val U_ID = "UserID"
        const val U_USERNAME = "Username"
        const val U_PASSWORD = "Password"
        const val U_PHONE = "PhoneNumber"

        // Vehicle
        const val T_VEHICLE = "Vehicle"
        const val V_ID = "VehicleID"
        const val V_MODEL = "ModelName"
        const val V_TYPE = "Type"
        const val V_BRAND = "Brand"
        const val V_PRICE = "PricePerDay"
        const val V_TRANSMISSION = "Transmission"
        const val V_IMAGE = "Image"
        const val V_DESC = "Description"

        // Rentals
        const val T_RENTALS = "Rentals"
        const val R_ID = "RentalID"
        const val R_VEHICLE_ID = "VehicleID"
        const val R_USER_ID = "UserID"
        const val R_DURATION = "Duration"
        const val R_START = "StartDate"
        const val R_STATUS = "Status"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $T_USERS (
                $U_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $U_USERNAME TEXT NOT NULL UNIQUE,
                $U_PASSWORD TEXT NOT NULL,
                $U_PHONE TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $T_VEHICLE (
                $V_ID INTEGER PRIMARY KEY,
                $V_MODEL TEXT NOT NULL,
                $V_TYPE TEXT,
                $V_BRAND TEXT,
                $V_PRICE INTEGER,
                $V_TRANSMISSION TEXT,
                $V_IMAGE TEXT,
                $V_DESC TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $T_RENTALS (
                $R_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $R_VEHICLE_ID INTEGER NOT NULL,
                $R_USER_ID INTEGER NOT NULL,
                $R_DURATION INTEGER NOT NULL,
                $R_START TEXT NOT NULL,
                $R_STATUS TEXT NOT NULL,
                FOREIGN KEY ($R_VEHICLE_ID) REFERENCES $T_VEHICLE($V_ID),
                FOREIGN KEY ($R_USER_ID) REFERENCES $T_USERS($U_ID)
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $T_RENTALS")
        db.execSQL("DROP TABLE IF EXISTS $T_VEHICLE")
        db.execSQL("DROP TABLE IF EXISTS $T_USERS")
        onCreate(db)
    }

    // =====================================================================
    // USERS  (Login & Register)
    // =====================================================================

    /** @return true jika username sudah dipakai. */
    fun isUsernameTaken(username: String): Boolean {
        readableDatabase.rawQuery(
            "SELECT 1 FROM $T_USERS WHERE $U_USERNAME = ?", arrayOf(username)
        ).use { return it.moveToFirst() }
    }

    /** @return UserID baru, atau -1 jika gagal. UserID auto-increment. */
    fun registerUser(username: String, password: String, phone: String): Long {
        val cv = ContentValues().apply {
            put(U_USERNAME, username)
            put(U_PASSWORD, password)
            put(U_PHONE, phone)
        }
        return writableDatabase.insert(T_USERS, null, cv)
    }

    /** @return User jika username + password cocok, selain itu null. */
    fun login(username: String, password: String): User? {
        readableDatabase.rawQuery(
            "SELECT * FROM $T_USERS WHERE $U_USERNAME = ? AND $U_PASSWORD = ?",
            arrayOf(username, password)
        ).use { return if (it.moveToFirst()) it.toUser() else null }
    }

    fun getUserById(userId: Int): User? {
        readableDatabase.rawQuery(
            "SELECT * FROM $T_USERS WHERE $U_ID = ?", arrayOf(userId.toString())
        ).use { return if (it.moveToFirst()) it.toUser() else null }
    }

    // =====================================================================
    // VEHICLE  (Browse & Detail)
    // =====================================================================

    fun isVehicleTableEmpty(): Boolean {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM $T_VEHICLE", null).use {
            it.moveToFirst()
            return it.getInt(0) == 0
        }
    }

    /** Dipakai setelah parse JSON. REPLACE supaya aman kalau dipanggil ulang. */
    fun insertVehicle(v: Vehicle): Long {
        val cv = ContentValues().apply {
            put(V_ID, v.vehicleId)
            put(V_MODEL, v.modelName)
            put(V_TYPE, v.type)
            put(V_BRAND, v.brand)
            put(V_PRICE, v.pricePerDay)
            put(V_TRANSMISSION, v.transmission)
            put(V_IMAGE, v.image)
            put(V_DESC, v.description)
        }
        return writableDatabase.insertWithOnConflict(
            T_VEHICLE, null, cv, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    /** Simpan banyak kendaraan sekaligus dalam satu transaksi. */
    fun insertVehicles(list: List<Vehicle>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            list.forEach { insertVehicle(it) }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getAllVehicles(): List<Vehicle> {
        val result = mutableListOf<Vehicle>()
        readableDatabase.rawQuery(
            "SELECT * FROM $T_VEHICLE ORDER BY $V_ID", null
        ).use { while (it.moveToNext()) result.add(it.toVehicle()) }
        return result
    }

    fun getVehicleById(vehicleId: Int): Vehicle? {
        readableDatabase.rawQuery(
            "SELECT * FROM $T_VEHICLE WHERE $V_ID = ?", arrayOf(vehicleId.toString())
        ).use { return if (it.moveToFirst()) it.toVehicle() else null }
    }

    /**
     * Kendaraan dianggap "rented out" jika ada Rental berstatus Active
     * dari user mana pun. Status kadaluarsa dirapikan dulu.
     */
    fun isVehicleRented(vehicleId: Int): Boolean {
        completeExpiredRentals()
        readableDatabase.rawQuery(
            "SELECT 1 FROM $T_RENTALS WHERE $R_VEHICLE_ID = ? AND $R_STATUS = ?",
            arrayOf(vehicleId.toString(), RentalStatus.ACTIVE)
        ).use { return it.moveToFirst() }
    }

    // =====================================================================
    // RENTALS  (Rent, My Rental, History)
    // =====================================================================

    /** Insert transaksi baru, status awal Active. startDate format yyyy-MM-dd. */
    fun insertRental(vehicleId: Int, userId: Int, duration: Int, startDate: String): Long {
        val cv = ContentValues().apply {
            put(R_VEHICLE_ID, vehicleId)
            put(R_USER_ID, userId)
            put(R_DURATION, duration)
            put(R_START, startDate)
            put(R_STATUS, RentalStatus.ACTIVE)
        }
        return writableDatabase.insert(T_RENTALS, null, cv)
    }

    /**
     * Ubah Active -> Completed jika hari ini sudah melewati
     * startDate + duration. Panggil sebelum menampilkan data rental.
     */
    fun completeExpiredRentals() {
        val db = writableDatabase
        val today = LocalDate.now()
        val expiredIds = mutableListOf<Int>()
        db.rawQuery(
            "SELECT $R_ID, $R_START, $R_DURATION FROM $T_RENTALS WHERE $R_STATUS = ?",
            arrayOf(RentalStatus.ACTIVE)
        ).use {
            while (it.moveToNext()) {
                val endDate = runCatching {
                    LocalDate.parse(it.getString(1)).plusDays(it.getInt(2).toLong())
                }.getOrNull()
                if (endDate != null && today.isAfter(endDate)) expiredIds.add(it.getInt(0))
            }
        }
        if (expiredIds.isEmpty()) return
        db.beginTransaction()
        try {
            val cv = ContentValues().apply { put(R_STATUS, RentalStatus.COMPLETED) }
            expiredIds.forEach { id ->
                db.update(T_RENTALS, cv, "$R_ID = ?", arrayOf(id.toString()))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /** Daftar sewa Active milik user (untuk tab My Rental). */
    fun getActiveRentals(userId: Int): List<RentalItem> {
        completeExpiredRentals()
        return queryRentalItems(
            "r.$R_USER_ID = ? AND r.$R_STATUS = ?",
            arrayOf(userId.toString(), RentalStatus.ACTIVE)
        )
    }

    /**
     * Riwayat sewa user (Active + Completed), terbaru ke terlama.
     * [vehicleNameFilter] memfilter berdasarkan nama kendaraan (boleh kosong).
     */
    fun getRentalHistory(userId: Int, vehicleNameFilter: String = ""): List<RentalItem> {
        completeExpiredRentals()
        return if (vehicleNameFilter.isBlank()) {
            queryRentalItems("r.$R_USER_ID = ?", arrayOf(userId.toString()))
        } else {
            queryRentalItems(
                "r.$R_USER_ID = ? AND v.$V_MODEL LIKE ?",
                arrayOf(userId.toString(), "%${vehicleNameFilter.trim()}%")
            )
        }
    }

    /** @return jumlah baris yang berubah (1 jika berhasil). */
    fun updateRentalDuration(rentalId: Int, newDuration: Int): Int {
        val cv = ContentValues().apply { put(R_DURATION, newDuration) }
        return writableDatabase.update(T_RENTALS, cv, "$R_ID = ?", arrayOf(rentalId.toString()))
    }

    /** Hapus fisik dari database. */
    fun deleteRental(rentalId: Int): Int {
        return writableDatabase.delete(T_RENTALS, "$R_ID = ?", arrayOf(rentalId.toString()))
    }

    // =====================================================================
    // Helper internal
    // =====================================================================

    private fun queryRentalItems(where: String, args: Array<String>): List<RentalItem> {
        val sql = """
            SELECT r.$R_ID, r.$R_VEHICLE_ID, r.$R_USER_ID, r.$R_DURATION,
                   r.$R_START, r.$R_STATUS, v.$V_MODEL, v.$V_BRAND, v.$V_IMAGE
            FROM $T_RENTALS r
            JOIN $T_VEHICLE v ON v.$V_ID = r.$R_VEHICLE_ID
            WHERE $where
            ORDER BY r.$R_START DESC, r.$R_ID DESC
        """.trimIndent()
        val result = mutableListOf<RentalItem>()
        readableDatabase.rawQuery(sql, args).use {
            while (it.moveToNext()) {
                result.add(
                    RentalItem(
                        rentalId = it.getInt(0),
                        vehicleId = it.getInt(1),
                        userId = it.getInt(2),
                        duration = it.getInt(3),
                        startDate = it.getString(4),
                        status = it.getString(5),
                        modelName = it.getString(6),
                        brand = it.getString(7) ?: "",
                        image = it.getString(8) ?: ""
                    )
                )
            }
        }
        return result
    }

    private fun Cursor.toUser() = User(
        userId = getInt(getColumnIndexOrThrow(U_ID)),
        username = getString(getColumnIndexOrThrow(U_USERNAME)),
        password = getString(getColumnIndexOrThrow(U_PASSWORD)),
        phoneNumber = getString(getColumnIndexOrThrow(U_PHONE))
    )

    private fun Cursor.toVehicle() = Vehicle(
        vehicleId = getInt(getColumnIndexOrThrow(V_ID)),
        modelName = getString(getColumnIndexOrThrow(V_MODEL)),
        type = getString(getColumnIndexOrThrow(V_TYPE)) ?: "",
        brand = getString(getColumnIndexOrThrow(V_BRAND)) ?: "",
        pricePerDay = getInt(getColumnIndexOrThrow(V_PRICE)),
        transmission = getString(getColumnIndexOrThrow(V_TRANSMISSION)) ?: "",
        image = getString(getColumnIndexOrThrow(V_IMAGE)) ?: "",
        description = getString(getColumnIndexOrThrow(V_DESC)) ?: ""
    )
}
