package com.example.karflex.data

data class User(
    val userId: Int,
    val username: String,
    val password: String,
    val phoneNumber: String
)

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

data class Rental(
    val rentalId: Int,
    val vehicleId: Int,
    val userId: Int,
    val duration: Int,
    val startDate: String,
    val status: String
)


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
