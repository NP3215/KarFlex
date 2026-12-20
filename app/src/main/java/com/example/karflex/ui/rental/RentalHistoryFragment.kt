
package com.example.karflex.ui.rental

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.FragmentRentalHistoryBinding
import com.example.karflex.util.SessionManager

class RentalHistoryFragment : Fragment() {

    private var _binding: FragmentRentalHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    private val adapter = RentalHistoryAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRentalHistoryBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper(requireContext())
        session = SessionManager(requireContext())

        binding.rvHistory.layoutManager =
            LinearLayoutManager(requireContext())

        binding.rvHistory.adapter = adapter

        // Display all rental history initially
        loadHistory("")

        // Search whenever the user types
        binding.etSearch.doAfterTextChanged { text ->
            loadHistory(text?.toString().orEmpty())
        }
    }

    private fun loadHistory(filter: String) {

        val userId = session.getUserId()

        if (userId == -1) {
            adapter.submit(emptyList())
            binding.tvEmpty.visibility = View.VISIBLE
            return
        }

        val rentals = db.getRentalHistory(
            userId = userId,
            vehicleNameFilter = filter
        )

        adapter.submit(rentals)

        binding.tvEmpty.visibility =
            if (rentals.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onResume() {
        super.onResume()

        if (::db.isInitialized) {
            loadHistory(binding.etSearch.text.toString())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
