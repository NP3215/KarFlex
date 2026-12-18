package com.example.karflex.data

/** Tabel Users */
data class User(
    val userId: Int,
    val username: String,
    val password: String,
    val phoneNumber: String
)

/** Tabel Vehicle */
data class Vehicle(
    val vehicleId: Int,
    val modelName: String,
    val type: String,
    val brand: String,
    val pricePerDay: Int,
    val transmission: String,
    val image: String,
    val description: String
)

/** Tabel Rentals (apa adanya) */
data class Rental(
    val rentalId: Int,
    val vehicleId: Int,
    val userId: Int,
    val duration: Int,
    val startDate: String, // format yyyy-MM-dd
    val status: String     // "Active" atau "Completed"
)

/**
 * Hasil JOIN Rentals + Vehicle, dipakai untuk RecyclerView
 * di My Rental dan Rental History.
 */
data class RentalItem(
    val rentalId: Int,
    val vehicleId: Int,
    val userId: Int,
    val duration: Int,
    val startDate: String,
    val status: String,
    val modelName: String,
    val brand: String,
    val image: String
)

object RentalStatus {
    const val ACTIVE = "Active"
    const val COMPLETED = "Completed"
}
