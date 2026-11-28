package com.example.plantcare.model

import com.google.firebase.firestore.DocumentId
import java.io.Serializable

/**
 * Data utama aplikasi: satu tanaman milik satu pengguna.
 * Disimpan di Firestore: users/{uid}/plants/{plantId}
 *
 * Semua properti punya nilai default supaya Firestore bisa membuat objek
 * lewat konstruktor kosong. Jangan menambah getter/fungsi turunan di sini
 * (akan ikut tersimpan ke Firestore) - logika turunan ada di util/PlantUtils.kt.
 */
data class Plant(
    @DocumentId var id: String = "",
    var nama: String = "",
    var jenis: String = "",
    var lokasi: String = "",
    var intervalSiramHari: Int = 3,
    var jamSiram: String = "07:00",
    var terakhirDisiram: Long = 0L,
    var fotoPath: String = "",
    var catatan: String = "",
    var createdAt: Long = 0L
) : Serializable
