package com.example.karflex.data

/**
 * DATA CONTOH untuk memperlihatkan tampilan sebelum logika asli jadi.
 * Nanti GANTI pemakaiannya dengan data dari DatabaseHelper:
 *  - DummyData.vehicles            -> db.getAllVehicles()
 *  - DummyData.rentedVehicleIds    -> db.isVehicleRented(id)
 *  - DummyData.rentals             -> db.getActiveRentals(userId) / db.getRentalHistory(userId, filter)
 * Setelah semua diganti, file ini boleh dihapus.
 */
object DummyData {

    val vehicles = listOf(
        Vehicle(
            1, "Avanza", "MPV", "Toyota", 350_000, "Manual", "avanza.jpg",
            "Comfortable 7-seater family car with plenty of luggage space. Great for city trips and holidays."
        ),
        Vehicle(
            2, "Brio RS", "Hatchback", "Honda", 300_000, "Automatic", "brio.jpg",
            "Sporty and fuel-efficient city car. Easy to park and fun to drive."
        ),
        Vehicle(
            3, "Vario 160", "Scooter", "Honda", 120_000, "Automatic", "honda.jpg",
            "Lightweight scooter with a powerful engine. The perfect choice to beat the traffic."
        ),
        Vehicle(
            4, "NMAX", "Scooter", "Yamaha", 150_000, "Automatic", "yamaha.jpg",
            "Premium maxi scooter with a spacious seat and a large windshield for long rides."
        ),
        Vehicle(
            5, "Avanza Veloz", "MPV", "Toyota", 400_000, "Automatic", "avanza.jpg",
            "Top-spec Avanza with an automatic transmission and extra comfort features."
        ),
        Vehicle(
            6, "Brio Satya", "Hatchback", "Honda", 260_000, "Manual", "brio.jpg",
            "Affordable and economical hatchback for daily use."
        )
    )

    /** Kendaraan dianggap sedang disewa jika ada rental Active untuknya. */
    val rentedVehicleIds: Set<Int>
        get() = rentals.filter { it.status == RentalStatus.ACTIVE }.map { it.vehicleId }.toSet()

    /** Riwayat sewa milik user contoh (UserID 1). */
    val rentals = listOf(
        RentalItem(1, 1, 1, 3, "2026-12-17", RentalStatus.ACTIVE, "Avanza", "Toyota", "avanza.jpg"),
        RentalItem(2, 3, 1, 2, "2026-12-18", RentalStatus.ACTIVE, "Vario 160", "Honda", "honda.jpg"),
        RentalItem(3, 4, 1, 5, "2026-12-01", RentalStatus.COMPLETED, "NMAX", "Yamaha", "yamaha.jpg"),
        RentalItem(4, 2, 1, 7, "2026-11-20", RentalStatus.COMPLETED, "Brio RS", "Honda", "brio.jpg"),
        RentalItem(5, 6, 1, 1, "2026-11-05", RentalStatus.COMPLETED, "Brio Satya", "Honda", "brio.jpg")
    )
}
