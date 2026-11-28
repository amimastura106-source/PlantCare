package com.example.plantcare.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.plantcare.R
import com.example.plantcare.data.UiState
import com.example.plantcare.databinding.ActivityPlantDetailBinding
import com.example.plantcare.model.Plant
import com.example.plantcare.util.PhotoUtils
import com.example.plantcare.util.applyStatusPill
import com.example.plantcare.util.formatDate
import com.example.plantcare.util.nextDueMillis
import com.example.plantcare.util.statusText
import com.example.plantcare.viewmodel.PlantViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PlantDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlantDetailBinding
    private val viewModel: PlantViewModel by viewModels()

    private var plantId: String = ""
    private var currentPlant: Plant? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlantDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setTitle(R.string.detail_title)

        val id = intent.getStringExtra(EXTRA_PLANT_ID)
        if (id.isNullOrEmpty()) {
            finish()
            return
        }
        plantId = id

        binding.btnWater.setOnClickListener {
            currentPlant?.let { plant ->
                viewModel.markWatered(plant)
                Toast.makeText(
                    this, getString(R.string.msg_watered, plant.nama), Toast.LENGTH_SHORT
                ).show()
            }
        }
        binding.btnEdit.setOnClickListener {
            currentPlant?.let { plant ->
                startActivity(PlantFormActivity.newIntent(this, plant))
            }
        }
        binding.btnDelete.setOnClickListener { confirmDelete() }

        viewModel.state.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.progress.isVisible = true
                    binding.content.isVisible = false
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                    finish()
                }
                is UiState.Success -> {
                    val plant = state.plants.find { it.id == plantId }
                    if (plant == null) {
                        finish()
                    } else {
                        currentPlant = plant
                        bind(plant)
                    }
                }
            }
        }
    }

    private fun bind(plant: Plant) {
        binding.progress.isVisible = false
        binding.content.isVisible = true

        binding.tvNama.text = plant.nama
        applyStatusPill(binding.tvStatus, plant)
        binding.tvJenis.text = plant.jenis
        binding.tvLokasi.text = plant.lokasi
        binding.tvJadwal.text =
            getString(R.string.schedule_format, plant.intervalSiramHari, plant.jamSiram)
        binding.tvTerakhir.text =
            if (plant.terakhirDisiram > 0L) formatDate(plant.terakhirDisiram)
            else getString(R.string.never_watered)
        binding.tvBerikutnya.text = getString(
            R.string.next_format,
            formatDate(plant.nextDueMillis()),
            plant.jamSiram,
            plant.statusText(this)
        )
        binding.tvCatatan.text = plant.catatan.ifBlank { getString(R.string.notes_empty) }
        PhotoUtils.load(binding.imgPlant, plant.fotoPath)
    }

    private fun confirmDelete() {
        val plant = currentPlant ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, plant.nama))
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.delete(plant)
                Toast.makeText(this, R.string.plant_deleted, Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val EXTRA_PLANT_ID = "extra_plant_id"

        fun newIntent(context: Context, plantId: String): Intent =
            Intent(context, PlantDetailActivity::class.java).putExtra(EXTRA_PLANT_ID, plantId)
    }
}
