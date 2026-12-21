package com.example.karflex.ui.browse

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.karflex.R
import com.example.karflex.data.Vehicle
import com.example.karflex.databinding.ItemVehicleBinding
import com.example.karflex.util.ImageUtil
import com.example.karflex.util.toRupiah
class VehicleAdapter(
    private val items: List<Vehicle>,
    private val rentedIds: Set<Int>,
    private val onClick: (Vehicle) -> Unit
) : RecyclerView.Adapter<VehicleAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemVehicleBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemVehicleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val vehicle = items[position]
        with(holder.binding) {
            tvModel.text = vehicle.modelName
            tvBrand.text = vehicle.brand
            tvTransmission.text = vehicle.transmission
            tvPrice.text = "${vehicle.pricePerDay.toRupiah()} / day"
            ImageUtil.setVehicleImage(ivVehicle, vehicle.image)

            val rented = vehicle.vehicleId in rentedIds
            val ctx = root.context
            root.setCardBackgroundColor(
                if (rented) ContextCompat.getColor(ctx, R.color.kf_rented_card)
                else ContextCompat.getColor(ctx, R.color.white)
            )
            root.strokeColor = ContextCompat.getColor(
                ctx, if (rented) R.color.kf_rented else R.color.kf_outline_variant
            )
            tvRentedBadge.visibility = if (rented) View.VISIBLE else View.GONE

            root.setOnClickListener { onClick(vehicle) }
        }
    }
}
