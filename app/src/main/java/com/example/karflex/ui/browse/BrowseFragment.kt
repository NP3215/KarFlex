package com.example.karflex.ui.browse

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karflex.VehicleDetailActivity
import com.example.karflex.data.DummyData
import com.example.karflex.databinding.FragmentBrowseBinding

/**
 * Tab Browse. Saat ini memakai DATA DUMMY, logika asli diisi Anggota 2.
 */
class BrowseFragment : Fragment() {

    private var _binding: FragmentBrowseBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBrowseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // TODO (Anggota 2): ganti DummyData dengan data asli
        // 1. Jika db.isVehicleTableEmpty(): ambil JSON dengan Volley, parse, lalu db.insertVehicles(list)
        // 2. vehicles = db.getAllVehicles()
        // 3. rentedIds = id kendaraan yang db.isVehicleRented(id) bernilai true
        val vehicles = DummyData.vehicles
        val rentedIds = DummyData.rentedVehicleIds

        binding.rvVehicles.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVehicles.adapter = VehicleAdapter(vehicles, rentedIds) { vehicle ->
            startActivity(
                Intent(requireContext(), VehicleDetailActivity::class.java)
                    .putExtra(VehicleDetailActivity.EXTRA_VEHICLE_ID, vehicle.vehicleId)
            )
        }
        binding.tvEmpty.visibility = if (vehicles.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
