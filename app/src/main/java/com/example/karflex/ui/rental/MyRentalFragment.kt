package com.example.karflex.ui.rental

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karflex.data.DummyData
import com.example.karflex.data.RentalItem
import com.example.karflex.data.RentalStatus
import com.example.karflex.databinding.FragmentMyRentalBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Tab My Rental. Saat ini memakai DATA DUMMY (perubahan hanya di layar, tidak tersimpan),
 * logika asli diisi Anggota 3.
 */
class MyRentalFragment : Fragment() {

    private var _binding: FragmentMyRentalBinding? = null
    private val binding get() = _binding!!

    private val items = mutableListOf<RentalItem>()
    private lateinit var adapter: MyRentalAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyRentalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // TODO (Anggota 3): ganti DummyData dengan data asli
        // userId = SessionManager(requireContext()).getUserId()
        // items = db.getActiveRentals(userId)  (status kadaluarsa otomatis jadi Completed)
        items.clear()
        items.addAll(DummyData.rentals.filter { it.status == RentalStatus.ACTIVE })

        adapter = MyRentalAdapter(
            items,
            onSaveDuration = { item, days -> saveDuration(item, days) },
            onCancel = { item -> confirmCancel(item) }
        )
        binding.rvMyRental.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMyRental.adapter = adapter
        updateEmptyState()
    }

    private fun saveDuration(item: RentalItem, days: Int) {
        // TODO (Anggota 3): db.updateRentalDuration(item.rentalId, days), lalu muat ulang daftar
        val index = items.indexOfFirst { it.rentalId == item.rentalId }
        if (index >= 0) {
            items[index] = item.copy(duration = days)
            adapter.notifyItemChanged(index)
            Toast.makeText(requireContext(), "Duration updated", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmCancel(item: RentalItem) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Cancel rental")
            .setMessage("Are you sure you want to cancel the rental of ${item.modelName}?")
            .setNegativeButton("No", null)
            .setPositiveButton("Yes, cancel") { _, _ ->
                // TODO (Anggota 3): db.deleteRental(item.rentalId), lalu muat ulang daftar
                val index = items.indexOfFirst { it.rentalId == item.rentalId }
                if (index >= 0) {
                    items.removeAt(index)
                    adapter.notifyItemRemoved(index)
                    updateEmptyState()
                }
            }
            .show()
    }

    private fun updateEmptyState() {
        binding.tvEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
