package com.example.karflex.ui.rental

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.karflex.data.RentalItem
import com.example.karflex.databinding.ItemMyRentalBinding
import com.example.karflex.util.ImageUtil

/**
 * Adapter daftar sewa aktif (layout: item_my_rental).
 * - Tombol Update menampilkan/menyembunyikan input durasi.
 * - Tombol Save memvalidasi durasi lalu memanggil [onSaveDuration].
 * - Tombol Cancel memanggil [onCancel] (dialog konfirmasi ditangani pemanggil).
 */
class MyRentalAdapter(
    private val items: List<RentalItem>,
    private val onSaveDuration: (RentalItem, Int) -> Unit,
    private val onCancel: (RentalItem) -> Unit
) : RecyclerView.Adapter<MyRentalAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemMyRentalBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemMyRentalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvModel.text = item.modelName
            tvBrand.text = item.brand
            tvStartDate.text = "Start: ${item.startDate}"
            tvDuration.text = "Duration: ${item.duration} days"
            ImageUtil.setVehicleImage(ivVehicle, item.image)

            // Item bisa didaur ulang, jadi selalu mulai dari kondisi tertutup
            layoutEditDuration.visibility = View.GONE
            etDuration.text.clear()

            btnUpdate.setOnClickListener {
                layoutEditDuration.visibility =
                    if (layoutEditDuration.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            }

            btnSaveDuration.setOnClickListener {
                val days = etDuration.text.toString().trim().toIntOrNull()
                if (days == null || days <= 0) {
                    Toast.makeText(
                        root.context, "Duration must be a number greater than 0", Toast.LENGTH_SHORT
                    ).show()
                } else {
                    onSaveDuration(item, days)
                }
            }

            btnCancel.setOnClickListener { onCancel(item) }
        }
    }
}
