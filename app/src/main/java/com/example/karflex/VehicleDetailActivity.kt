package com.example.karflex

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.karflex.data.DummyData
import com.example.karflex.databinding.ActivityVehicleDetailBinding
import com.example.karflex.util.ImageUtil
import com.example.karflex.util.applySystemBarsPadding
import com.example.karflex.util.toRupiah

/**
 * Halaman detail kendaraan. Saat ini memakai DATA DUMMY, logika asli diisi Anggota 2.
 * Dibuka dengan Intent yang membawa EXTRA_VEHICLE_ID.
 */
class VehicleDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_VEHICLE_ID = "extra_vehicle_id"
    }

    private lateinit var binding: ActivityVehicleDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityVehicleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        binding.toolbar.setNavigationOnClickListener { finish() }

        // TODO (Anggota 2): ganti dengan db.getVehicleById(vehicleId) dan db.isVehicleRented(vehicleId)
        val vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)
        val vehicle = DummyData.vehicles.find { it.vehicleId == vehicleId }
        if (vehicle == null) {
            finish()
            return
        }

        with(binding) {
            ImageUtil.setVehicleImage(ivVehicle, vehicle.image)
            tvModel.text = vehicle.modelName
            tvBrand.text = vehicle.brand
            tvPrice.text = "${vehicle.pricePerDay.toRupiah()} / day"
            tvTransmission.text = vehicle.transmission
            tvType.text = vehicle.type
            tvDescription.text = vehicle.description

            // Jika sedang disewa: sembunyikan form, tampilkan pemberitahuan
            val rented = vehicle.vehicleId in DummyData.rentedVehicleIds
            layoutRentForm.visibility = if (rented) View.GONE else View.VISIBLE
            tvRentedNotice.visibility = if (rented) View.VISIBLE else View.GONE

            btnRent.setOnClickListener {
                val input = etDuration.text.toString().trim()
                when {
                    input.isEmpty() -> toast("Duration must be filled")
                    input.toIntOrNull()?.let { it > 0 } != true ->
                        toast("Duration must be a number greater than 0")
                    else -> {
                        // TODO (Anggota 2): db.insertRental(vehicle.vehicleId, userId,
                        // input.toInt(), LocalDate.now().toString()), lalu kembali ke Home
                        toast("Rental saved (dummy)")
                    }
                }
            }
        }
    }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
