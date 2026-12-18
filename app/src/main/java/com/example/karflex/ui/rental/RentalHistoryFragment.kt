package com.example.karflex.ui.rental

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karflex.data.DummyData
import com.example.karflex.databinding.FragmentRentalHistoryBinding

/**
 * Tab Rental History. Saat ini memakai DATA DUMMY, logika asli diisi Anggota 3.
 */
class RentalHistoryFragment : Fragment() {

    private var _binding: FragmentRentalHistoryBinding? = null
    private val binding get() = _binding!!
    private val adapter = RentalHistoryAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRentalHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = adapter

        loadHistory("")
        binding.etSearch.doAfterTextChanged { loadHistory(it?.toString().orEmpty()) }
    }

    private fun loadHistory(filter: String) {
        // TODO (Anggota 3): ganti dengan
        // db.getRentalHistory(SessionManager(requireContext()).getUserId(), filter)
        // (sudah terurut terbaru ke terlama dan memfilter nama kendaraan)
        val list = DummyData.rentals
            .filter { filter.isBlank() || it.modelName.contains(filter.trim(), ignoreCase = true) }
            .sortedByDescending { it.startDate }

        adapter.submit(list)
        binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
