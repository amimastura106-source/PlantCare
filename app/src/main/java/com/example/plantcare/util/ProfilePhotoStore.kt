package com.example.plantcare.util

import android.content.Context
import android.net.Uri
import java.io.File

/**
 * Menyimpan foto profil per pengguna di penyimpanan internal aplikasi
 * (files/profile/profile_<uid>.jpg). Foto disalin apa adanya sehingga
 * informasi rotasi (EXIF) tetap terbaca oleh Glide.
 */
object ProfilePhotoStore {

    private fun photoFile(context: Context, uid: String): File {
        val dir = File(context.filesDir, "profile")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "profile_$uid.jpg")
    }

    fun get(context: Context, uid: String): File? {
        val file = photoFile(context, uid)
        return if (file.exists() && file.length() > 0L) file else null
    }

    /** Menyalin gambar pilihan pengguna. Mengembalikan file hasil salinan, atau null jika gagal. */
    fun save(context: Context, uid: String, source: Uri): File? {
        return try {
            val target = photoFile(context, uid)
            val temp = File(target.parentFile, "temp_$uid.jpg")
            val input = context.contentResolver.openInputStream(source) ?: return null
            input.use { stream ->
                temp.outputStream().use { out -> stream.copyTo(out) }
            }
            if (temp.length() == 0L) {
                temp.delete()
                return null
            }
            if (target.exists()) target.delete()
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
            target
        } catch (e: Exception) {
            null
        }
    }

    fun delete(context: Context, uid: String) {
        try {
            photoFile(context, uid).delete()
        } catch (e: Exception) {
            // abaikan
        }
    }
}
