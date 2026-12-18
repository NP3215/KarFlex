package com.example.karflex

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karflex.data.DummyData
import com.example.karflex.databinding.ActivityRentalHistoryBinding
import com.example.karflex.ui.rental.RentalHistoryAdapter
import com.example.karflex.util.applySystemBarsPadding

/**
 * Halaman riwayat sewa. Saat ini memakai DATA DUMMY, logika asli diisi Anggota 3.
 */
class RentalHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRentalHistoryBinding
    private val adapter = RentalHistoryAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRentalHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter

        loadHistory("")
        binding.etSearch.doAfterTextChanged { loadHistory(it?.toString().orEmpty()) }
    }

    private fun loadHistory(filter: String) {
        // TODO (Anggota 3): ganti dengan
        // db.getRentalHistory(SessionManager(this).getUserId(), filter)
        // (sudah terurut terbaru ke terlama dan memfilter nama kendaraan)
        val list = DummyData.rentals
            .filter { filter.isBlank() || it.modelName.contains(filter.trim(), ignoreCase = true) }
            .sortedByDescending { it.startDate }

        adapter.submit(list)
        binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }
}
