
package com.example.karflex.ui.rental

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.data.RentalItem
import com.example.karflex.databinding.FragmentMyRentalBinding
import com.example.karflex.util.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MyRentalFragment : Fragment() {

    private var _binding: FragmentMyRentalBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private lateinit var adapter: MyRentalAdapter

    private val items = mutableListOf<RentalItem>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyRentalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext())
        session = SessionManager(requireContext())

        adapter = MyRentalAdapter(
            items,
            onSaveDuration = { item, days ->
                saveDuration(item, days)
            },
            onCancel = { item ->
                confirmCancel(item)
            }
        )

        binding.rvMyRental.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMyRental.adapter = adapter

        loadRentals()
    }

    override fun onResume() {
        super.onResume()

        if (::db.isInitialized) {
            loadRentals()
        }
    }

    private fun loadRentals() {
        val userId = session.getUserId()

        if (userId == -1) {
            items.clear()
            adapter.notifyDataSetChanged()
            updateEmptyState()
            return
        }

        items.clear()
        items.addAll(db.getActiveRentals(userId))

        adapter.notifyDataSetChanged()
        updateEmptyState()
    }

    private fun saveDuration(item: RentalItem, days: Int) {
        val result = db.updateRentalDuration(item.rentalId, days)

        if (result > 0) {
            Toast.makeText(
                requireContext(),
                "Duration updated successfully",
                Toast.LENGTH_SHORT
            ).show()

            loadRentals()
        } else {
            Toast.makeText(
                requireContext(),
                "Failed to update duration",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun confirmCancel(item: RentalItem) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Cancel rental")
            .setMessage(
                "Are you sure you want to cancel the rental of ${item.modelName}?"
            )
            .setNegativeButton("No", null)
            .setPositiveButton("Yes, cancel") { _, _ ->

                val result = db.deleteRental(item.rentalId)

                if (result > 0) {
                    Toast.makeText(
                        requireContext(),
                        "Rental cancelled successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadRentals()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Failed to cancel rental",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .show()
    }

    private fun updateEmptyState() {
        binding.tvEmpty.visibility =
            if (items.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
