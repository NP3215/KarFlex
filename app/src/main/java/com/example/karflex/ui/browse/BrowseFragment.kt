
package com.example.karflex.ui.browse

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.example.karflex.VehicleDetailActivity
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.data.Vehicle
import com.example.karflex.databinding.FragmentBrowseBinding

class BrowseFragment : Fragment() {

    private var _binding: FragmentBrowseBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper

    companion object {
        private const val VEHICLE_URL =
            "https://gist.githubusercontent.com/axelkrnwn/01c506ac60735f553af951e550634b59/raw/8fee440d075c30a8232301812e1edec0d8a4d9cb/karflex.json"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBrowseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext())

        binding.rvVehicles.layoutManager = LinearLayoutManager(requireContext())

        if (db.isVehicleTableEmpty()) {
            fetchVehicles()
        } else {
            displayVehicles()
        }
    }

    private fun fetchVehicles() {
        val queue = Volley.newRequestQueue(requireContext())

        val request = JsonArrayRequest(
            Request.Method.GET,
            VEHICLE_URL,
            null,
            { response ->

                val vehicles = mutableListOf<Vehicle>()

                try {
                    for (i in 0 until response.length()) {
                        val jsonVehicle = response.getJSONObject(i)

                        val vehicle = Vehicle(
                            vehicleId = jsonVehicle.getInt("id"),
                            modelName = jsonVehicle.getString("model_name"),
                            type = jsonVehicle.getString("type"),
                            brand = jsonVehicle.getString("brand"),
                            pricePerDay = jsonVehicle.getInt("price_per_day"),
                            transmission = jsonVehicle.getString("transmission"),
                            image = jsonVehicle.getString("image_name"),
                            description = jsonVehicle.getString("description")
                        )

                        vehicles.add(vehicle)
                    }

                    db.insertVehicles(vehicles)
                    displayVehicles()

                } catch (e: Exception) {
                    Toast.makeText(
                        requireContext(),
                        "Failed to process vehicle data: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            {
                Toast.makeText(
                    requireContext(),
                    "Failed to fetch vehicle data. Please check your internet connection.",
                    Toast.LENGTH_LONG
                ).show()
            }
        )

        queue.add(request)
    }

    private fun displayVehicles() {
        val vehicles = db.getAllVehicles()

        val rentedIds = vehicles
            .filter { db.isVehicleRented(it.vehicleId) }
            .map { it.vehicleId }
            .toSet()

        binding.rvVehicles.adapter = VehicleAdapter(
            vehicles,
            rentedIds
        ) { vehicle ->

            val intent = Intent(
                requireContext(),
                VehicleDetailActivity::class.java
            ).apply {
                putExtra(
                    VehicleDetailActivity.EXTRA_VEHICLE_ID,
                    vehicle.vehicleId
                )
            }

            startActivity(intent)
        }

        binding.tvEmpty.visibility =
            if (vehicles.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
