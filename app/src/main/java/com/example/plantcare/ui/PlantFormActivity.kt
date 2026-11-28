package com.example.plantcare.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.core.view.isVisible
import com.example.plantcare.R
import com.example.plantcare.databinding.ActivityPlantFormBinding
import com.example.plantcare.model.Plant
import com.example.plantcare.util.PhotoUtils
import com.example.plantcare.util.parseTime
import com.example.plantcare.viewmodel.PlantViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.util.Locale

class PlantFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlantFormBinding
    private val viewModel: PlantViewModel by viewModels()

    private var editing: Plant? = null
    private var originalPhotoPath: String = ""
    private var photoPath: String = ""
    private var selectedJenis: String = ""
    private var jamSiram: String = "07:00"
    private var pendingCameraPath: String? = null

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val path = pendingCameraPath
            pendingCameraPath = null
            if (path != null) {
                if (success) setNewPhoto(path) else PhotoUtils.delete(path)
            }
        }

    // Izin kamera diminta saat runtime. Jika ditolak, pengguna tetap bisa memakai Galeri.
    private val cameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                launchCamera()
            } else {
                Snackbar.make(binding.root, R.string.camera_denied, Snackbar.LENGTH_LONG).show()
            }
        }

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                val file = PhotoUtils.copyToApp(this, uri)
                if (file != null) {
                    setNewPhoto(file.absolutePath)
                } else {
                    Snackbar.make(binding.root, R.string.photo_failed, Snackbar.LENGTH_LONG).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlantFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        editing = IntentCompat.getSerializableExtra(intent, EXTRA_PLANT, Plant::class.java)
        supportActionBar?.setTitle(
            if (editing == null) R.string.form_add_title else R.string.form_edit_title
        )
        binding.switchWatered.isVisible = editing == null

        val jenisAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            resources.getStringArray(R.array.jenis_array)
        )
        binding.actJenis.setAdapter(jenisAdapter)
        binding.actJenis.setOnItemClickListener { _, _, position, _ ->
            selectedJenis = jenisAdapter.getItem(position).orEmpty()
            binding.tilJenis.error = null
        }

        if (savedInstanceState == null) {
            val plant = editing
            if (plant != null) {
                binding.etNama.setText(plant.nama)
                binding.etLokasi.setText(plant.lokasi)
                binding.etInterval.setText(plant.intervalSiramHari.toString())
                binding.etCatatan.setText(plant.catatan)
                selectedJenis = plant.jenis
                jamSiram = plant.jamSiram
                photoPath = plant.fotoPath
                originalPhotoPath = plant.fotoPath
            } else {
                binding.etInterval.setText(DEFAULT_INTERVAL)
            }
        } else {
            selectedJenis = savedInstanceState.getString(KEY_JENIS) ?: ""
            jamSiram = savedInstanceState.getString(KEY_JAM) ?: "07:00"
            photoPath = savedInstanceState.getString(KEY_PHOTO) ?: ""
            originalPhotoPath = savedInstanceState.getString(KEY_ORIGINAL_PHOTO) ?: ""
            pendingCameraPath = savedInstanceState.getString(KEY_PENDING_CAMERA)
        }

        binding.actJenis.setText(selectedJenis, false)
        binding.etJam.setText(jamSiram)
        showPhoto()

        binding.etJam.setOnClickListener { showTimePicker() }
        binding.btnCamera.setOnClickListener { onCameraClicked() }
        binding.btnGallery.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        binding.btnSave.setOnClickListener { save() }

        onBackPressedDispatcher.addCallback(this) { cancelAndFinish() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_JENIS, selectedJenis)
        outState.putString(KEY_JAM, jamSiram)
        outState.putString(KEY_PHOTO, photoPath)
        outState.putString(KEY_ORIGINAL_PHOTO, originalPhotoPath)
        outState.putString(KEY_PENDING_CAMERA, pendingCameraPath)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun showPhoto() {
        PhotoUtils.load(binding.imgPhoto, photoPath)
    }

    private fun setNewPhoto(path: String) {
        // Hapus foto baru sebelumnya yang belum disimpan.
        if (photoPath.isNotBlank() && photoPath != originalPhotoPath) {
            PhotoUtils.delete(photoPath)
        }
        photoPath = path
        showPhoto()
    }

    private fun onCameraClicked() {
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) launchCamera() else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    private fun launchCamera() {
        val file = PhotoUtils.newPhotoFile(this)
        pendingCameraPath = file.absolutePath
        try {
            takePicture.launch(PhotoUtils.uriFor(this, file))
        } catch (e: ActivityNotFoundException) {
            pendingCameraPath = null
            Snackbar.make(binding.root, R.string.camera_unavailable, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun showTimePicker() {
        val (hour, minute) = parseTime(jamSiram)
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(hour)
            .setMinute(minute)
            .setTitleText(R.string.pick_time)
            .build()
        picker.addOnPositiveButtonClickListener {
            jamSiram = String.format(Locale.US, "%02d:%02d", picker.hour, picker.minute)
            binding.etJam.setText(jamSiram)
        }
        picker.show(supportFragmentManager, "time_picker")
    }

    private fun save() {
        binding.tilNama.error = null
        binding.tilJenis.error = null
        binding.tilLokasi.error = null
        binding.tilInterval.error = null

        val nama = binding.etNama.text?.toString()?.trim().orEmpty()
        val lokasi = binding.etLokasi.text?.toString()?.trim().orEmpty()
        val catatan = binding.etCatatan.text?.toString()?.trim().orEmpty()
        val interval = binding.etInterval.text?.toString()?.trim()?.toIntOrNull()

        var valid = true
        if (nama.isEmpty()) {
            binding.tilNama.error = getString(R.string.err_nama_empty)
            valid = false
        }
        if (selectedJenis.isEmpty()) {
            binding.tilJenis.error = getString(R.string.err_jenis_empty)
            valid = false
        }
        if (lokasi.isEmpty()) {
            binding.tilLokasi.error = getString(R.string.err_lokasi_empty)
            valid = false
        }
        if (interval == null || interval !in 1..365) {
            binding.tilInterval.error = getString(R.string.err_interval_invalid)
            valid = false
        }
        if (!valid || interval == null) return

        val current = editing
        if (current == null) {
            val now = System.currentTimeMillis()
            val plant = Plant(
                id = viewModel.newId(),
                nama = nama,
                jenis = selectedJenis,
                lokasi = lokasi,
                intervalSiramHari = interval,
                jamSiram = jamSiram,
                terakhirDisiram = if (binding.switchWatered.isChecked) now else 0L,
                fotoPath = photoPath,
                catatan = catatan,
                createdAt = now
            )
            viewModel.addPlant(plant)
        } else {
            val plant = current.copy(
                nama = nama,
                jenis = selectedJenis,
                lokasi = lokasi,
                intervalSiramHari = interval,
                jamSiram = jamSiram,
                fotoPath = photoPath,
                catatan = catatan
            )
            if (originalPhotoPath.isNotBlank() && originalPhotoPath != photoPath) {
                PhotoUtils.delete(originalPhotoPath)
            }
            viewModel.updatePlant(plant)
        }

        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun cancelAndFinish() {
        if (photoPath.isNotBlank() && photoPath != originalPhotoPath) {
            PhotoUtils.delete(photoPath)
        }
        finish()
    }

    companion object {
        private const val EXTRA_PLANT = "extra_plant"
        private const val DEFAULT_INTERVAL = "3"
        private const val KEY_JENIS = "key_jenis"
        private const val KEY_JAM = "key_jam"
        private const val KEY_PHOTO = "key_photo"
        private const val KEY_ORIGINAL_PHOTO = "key_original_photo"
        private const val KEY_PENDING_CAMERA = "key_pending_camera"

        fun newIntent(context: Context, plant: Plant?): Intent {
            val intent = Intent(context, PlantFormActivity::class.java)
            if (plant != null) intent.putExtra(EXTRA_PLANT, plant)
            return intent
        }
    }
}
