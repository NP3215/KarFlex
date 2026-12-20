
package com.example.karflex

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.ActivityVehicleDetailBinding
import com.example.karflex.util.ImageUtil
import com.example.karflex.util.SessionManager
import com.example.karflex.util.applySystemBarsPadding
import com.example.karflex.util.toRupiah
import java.time.LocalDate

class VehicleDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_VEHICLE_ID = "extra_vehicle_id"
    }

    private lateinit var binding: ActivityVehicleDetailBinding
    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityVehicleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        db = DatabaseHelper(this)
        session = SessionManager(this)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        val vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)

        if (vehicleId == -1) {
            toast("Vehicle not found")
            finish()
            return
        }

        val vehicle = db.getVehicleById(vehicleId)

        if (vehicle == null) {
            toast("Vehicle not found")
            finish()
            return
        }

        displayVehicle(vehicle)

        val rented = db.isVehicleRented(vehicle.vehicleId)

        binding.layoutRentForm.visibility =
            if (rented) View.GONE else View.VISIBLE

        binding.tvRentedNotice.visibility =
            if (rented) View.VISIBLE else View.GONE

        binding.btnRent.setOnClickListener {
            rentVehicle(vehicle.vehicleId)
        }
    }

    private fun displayVehicle(
        vehicle: com.example.karflex.data.Vehicle
    ) {
        with(binding) {
            ImageUtil.setVehicleImage(ivVehicle, vehicle.image)

            tvModel.text = vehicle.modelName
            tvBrand.text = vehicle.brand
            tvPrice.text = "${vehicle.pricePerDay.toRupiah()} / day"
            tvTransmission.text = vehicle.transmission
            tvType.text = vehicle.type
            tvDescription.text = vehicle.description
        }
    }

    private fun rentVehicle(vehicleId: Int) {
        val input = binding.etDuration.text.toString().trim()

        when {
            input.isEmpty() -> {
                toast("Duration must be filled")
                return
            }

            input.toIntOrNull()?.let { it > 0 } != true -> {
                toast("Duration must be a number greater than 0")
                return
            }
        }

        val userId = session.getUserId()

        if (userId == -1) {
            toast("Please login first")
            finish()
            return
        }

        // Check again in case another rental was created
        if (db.isVehicleRented(vehicleId)) {
            toast("This vehicle is already rented")
            binding.layoutRentForm.visibility = View.GONE
            binding.tvRentedNotice.visibility = View.VISIBLE
            return
        }

        val duration = input.toInt()

        val result = db.insertRental(
            vehicleId = vehicleId,
            userId = userId,
            duration = duration,
            startDate = LocalDate.now().toString()
        )

        if (result != -1L) {
            toast("Rental successfully created!")
            finish()
        } else {
            toast("Failed to create rental")
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
