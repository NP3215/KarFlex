package com.example.karflex.ui.rental

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.karflex.R
import com.example.karflex.data.RentalItem
import com.example.karflex.data.RentalStatus
import com.example.karflex.databinding.ItemRentalHistoryBinding
import com.example.karflex.util.ImageUtil

/**
 * Adapter riwayat sewa (layout: item_rental_history).
 * Status Active berwarna hijau, Completed berwarna abu-abu.
 */
class RentalHistoryAdapter : RecyclerView.Adapter<RentalHistoryAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemRentalHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    private var items: List<RentalItem> = emptyList()

    @SuppressLint("NotifyDataSetChanged")
    fun submit(newItems: List<RentalItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemRentalHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvModel.text = item.modelName
            tvBrand.text = item.brand
            tvStartDate.text = "Start: ${item.startDate}"
            tvDuration.text = "Duration: ${item.duration} days"
            tvStatus.text = item.status
            ImageUtil.setVehicleImage(ivVehicle, item.image)

            val colorRes = if (item.status == RentalStatus.ACTIVE) {
                R.color.kf_status_active
            } else {
                R.color.kf_status_completed
            }
            tvStatus.setTextColor(ContextCompat.getColor(root.context, colorRes))
        }
    }
}
