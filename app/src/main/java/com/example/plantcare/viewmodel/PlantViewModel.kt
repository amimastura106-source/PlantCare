package com.example.plantcare.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.plantcare.data.PlantRepository
import com.example.plantcare.data.PlantsLiveData
import com.example.plantcare.data.SampleData
import com.example.plantcare.data.UiState
import com.example.plantcare.model.Plant
import com.example.plantcare.util.PhotoUtils
import com.example.plantcare.util.ReminderScheduler
import com.example.plantcare.util.firestoreErrorMessage
import com.google.firebase.auth.FirebaseAuth

class PlantViewModel(application: Application) : AndroidViewModel(application) {

    private val app: Application = application
    private val uid: String = FirebaseAuth.getInstance().currentUser?.uid ?: "unknown"
    private val repository = PlantRepository(uid)

    private val plantsLiveData = PlantsLiveData(repository.query()) { e ->
        firestoreErrorMessage(app, e)
    }

    val state: LiveData<UiState> = plantsLiveData

    /** Pencarian dan filter disimpan di sini agar bertahan saat layar diputar. */
    var query: String = ""
    var jenis: String = ""

    fun retry() = plantsLiveData.restart()

    fun newId(): String = repository.newId()

    fun addPlant(plant: Plant) {
        repository.add(plant) { e -> showError(e) }
        ReminderScheduler.schedule(app, plant)
    }

    /** Mengisi data contoh (ID tetap, aman ditekan berulang kali). */
    fun addSamples() {
        repository.addAll(SampleData.build()) { e -> showError(e) }
    }

    fun updatePlant(plant: Plant) {
        repository.update(plant) { e -> showError(e) }
        ReminderScheduler.schedule(app, plant)
    }

    fun markWatered(plant: Plant) {
        val now = System.currentTimeMillis()
        repository.markWatered(plant.id, now) { e -> showError(e) }
        ReminderScheduler.schedule(app, plant.copy(terakhirDisiram = now))
    }

    fun delete(plant: Plant) {
        repository.delete(plant.id) { e -> showError(e) }
        ReminderScheduler.cancel(app, plant.id)
        PhotoUtils.delete(plant.fotoPath)
    }

    private fun showError(e: Exception) {
        Toast.makeText(app, firestoreErrorMessage(app, e), Toast.LENGTH_LONG).show()
    }
}
