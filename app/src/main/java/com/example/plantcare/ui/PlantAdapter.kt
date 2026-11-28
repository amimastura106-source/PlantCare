package com.example.plantcare.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.plantcare.R
import com.example.plantcare.databinding.ItemPlantBinding
import com.example.plantcare.model.Plant
import com.example.plantcare.util.PhotoUtils
import com.example.plantcare.util.applyStatusPill
import com.example.plantcare.util.daysUntilDue
import com.example.plantcare.util.wateringProgress

class PlantAdapter(
    private val showWaterButton: Boolean,
    private val onClick: (Plant) -> Unit,
    private val onWater: (Plant) -> Unit
) : ListAdapter<Plant, PlantAdapter.PlantViewHolder>(DIFF) {

    class PlantViewHolder(val binding: ItemPlantBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlantViewHolder {
        val binding = ItemPlantBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PlantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlantViewHolder, position: Int) {
        val plant = getItem(position)
        val context = holder.itemView.context
        val b = holder.binding

        b.tvNama.text = plant.nama
        b.tvInfo.text = context.getString(R.string.plant_info_format, plant.jenis, plant.lokasi)
        applyStatusPill(b.tvStatus, plant)

        val due = plant.daysUntilDue() <= 0
        b.progressWater.setIndicatorColor(
            context.getColor(if (due) R.color.brand_dark else R.color.brand_primary)
        )
        b.progressWater.setProgressCompat(plant.wateringProgress(), false)
        PhotoUtils.load(b.imgPlant, plant.fotoPath)

        b.btnWater.isVisible = showWaterButton
        b.btnWater.setOnClickListener { onWater(plant) }
        b.root.setOnClickListener { onClick(plant) }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Plant>() {
            override fun areItemsTheSame(oldItem: Plant, newItem: Plant): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Plant, newItem: Plant): Boolean =
                oldItem == newItem
        }
    }
}
