package com.example.plantcare.data

import androidx.lifecycle.MutableLiveData
import com.example.plantcare.model.Plant
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query

/**
 * LiveData yang mendengarkan Firestore hanya saat ada observer aktif.
 * Data terakhir tetap disimpan sehingga layar tidak berkedip saat kembali.
 */
class PlantsLiveData(
    private val query: Query,
    private val errorMapper: (Exception) -> String
) : MutableLiveData<UiState>(UiState.Loading) {

    private var registration: ListenerRegistration? = null

    override fun onActive() {
        attach()
    }

    override fun onInactive() {
        detach()
    }

    /** Dipakai tombol "Coba lagi" setelah terjadi error. */
    fun restart() {
        detach()
        value = UiState.Loading
        if (hasActiveObservers()) attach()
    }

    private fun attach() {
        if (registration != null) return
        registration = query.addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            if (error != null) {
                value = UiState.Error(errorMapper(error))
                return@addSnapshotListener
            }
            if (snapshot != null) {
                try {
                    val plants = snapshot.toObjects(Plant::class.java)
                    value = UiState.Success(plants, snapshot.metadata.isFromCache)
                } catch (e: Exception) {
                    value = UiState.Error(errorMapper(e))
                }
            }
        }
    }

    private fun detach() {
        registration?.remove()
        registration = null
    }
}
