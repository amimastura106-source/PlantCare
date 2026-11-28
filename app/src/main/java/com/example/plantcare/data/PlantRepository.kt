package com.example.plantcare.data

import com.example.plantcare.model.Plant
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class PlantRepository(uid: String) {

    private val collection = FirebaseFirestore.getInstance()
        .collection("users")
        .document(uid)
        .collection("plants")

    fun query(): Query = collection.orderBy("createdAt", Query.Direction.DESCENDING)

    fun newId(): String = collection.document().id

    fun add(plant: Plant, onError: (Exception) -> Unit) {
        collection.document(plant.id).set(plant)
            .addOnFailureListener { e -> onError(e) }
    }

    fun addAll(plants: List<Plant>, onError: (Exception) -> Unit) {
        val batch = FirebaseFirestore.getInstance().batch()
        plants.forEach { plant -> batch.set(collection.document(plant.id), plant) }
        batch.commit().addOnFailureListener { e -> onError(e) }
    }

    /** Hanya memperbarui kolom yang bisa diedit, supaya riwayat siram tidak tertimpa. */
    fun update(plant: Plant, onError: (Exception) -> Unit) {
        val fields = mapOf<String, Any>(
            "nama" to plant.nama,
            "jenis" to plant.jenis,
            "lokasi" to plant.lokasi,
            "intervalSiramHari" to plant.intervalSiramHari,
            "jamSiram" to plant.jamSiram,
            "fotoPath" to plant.fotoPath,
            "catatan" to plant.catatan
        )
        collection.document(plant.id).update(fields)
            .addOnFailureListener { e -> onError(e) }
    }

    fun markWatered(id: String, time: Long, onError: (Exception) -> Unit) {
        collection.document(id).update("terakhirDisiram", time)
            .addOnFailureListener { e -> onError(e) }
    }

    fun delete(id: String, onError: (Exception) -> Unit) {
        collection.document(id).delete()
            .addOnFailureListener { e -> onError(e) }
    }
}
