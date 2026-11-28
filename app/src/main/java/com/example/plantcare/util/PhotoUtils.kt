package com.example.plantcare.util

import android.content.Context
import android.net.Uri
import android.widget.ImageView
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.example.plantcare.R
import com.example.plantcare.data.SampleData
import java.io.File

object PhotoUtils {

    private fun photoDir(context: Context): File {
        val dir = File(context.filesDir, "plants")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun newPhotoFile(context: Context): File =
        File(photoDir(context), "plant_${System.currentTimeMillis()}.jpg")

    fun uriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    /** Menyalin gambar pilihan galeri ke penyimpanan aplikasi. */
    fun copyToApp(context: Context, source: Uri): File? {
        return try {
            val target = newPhotoFile(context)
            val input = context.contentResolver.openInputStream(source) ?: return null
            input.use { stream ->
                target.outputStream().use { out -> stream.copyTo(out) }
            }
            target
        } catch (e: Exception) {
            null
        }
    }

    fun delete(path: String) {
        if (path.isBlank() || SampleData.isSamplePhoto(path)) return
        try {
            File(path).delete()
        } catch (e: Exception) {
            // abaikan
        }
    }

    fun load(view: ImageView, path: String) {
        val sampleRes = SampleData.drawableFor(path)
        if (sampleRes != null) {
            Glide.with(view).clear(view)
            view.setImageResource(sampleRes)
            return
        }
        if (path.isBlank() || !File(path).exists()) {
            Glide.with(view).clear(view)
            view.setImageResource(R.drawable.ic_plant_placeholder)
            return
        }
        Glide.with(view)
            .load(File(path))
            .placeholder(R.drawable.ic_plant_placeholder)
            .error(R.drawable.ic_plant_placeholder)
            .centerCrop()
            .into(view)
    }
}
