package com.example.plantcare.data

import androidx.annotation.DrawableRes
import com.example.plantcare.R
import com.example.plantcare.model.Plant

/**
 * Data contoh untuk demo. Foto berupa ilustrasi bawaan aplikasi, ditandai dengan
 * fotoPath berawalan "res:" (mis. "res:monstera"). ID tetap sehingga menekan tombol
 * "Isi data contoh" berkali-kali tidak membuat data ganda.
 */
object SampleData {

    const val PHOTO_PREFIX = "res:"
    private const val DAY_MILLIS = 86_400_000L

    private class Sample(
        val key: String,
        val nama: String,
        val jenis: String,
        val lokasi: String,
        val interval: Int,
        val jam: String,
        val daysAgo: Int,
        val catatan: String,
        @DrawableRes val drawable: Int
    )

    private val samples = listOf(
        Sample("monstera", "Monstera", "Hias", "Ruang Tamu", 7, "08:00", 7,
            "Suka cahaya terang tidak langsung. Lap daunnya seminggu sekali.", R.drawable.plant_monstera),
        Sample("lidah_mertua", "Lidah Mertua", "Hias", "Kamar", 14, "07:30", 10,
            "Tahan kering. Siram hanya saat tanah benar-benar kering.", R.drawable.plant_lidah_mertua),
        Sample("kaktus", "Kaktus Mini", "Hias", "Meja Kerja", 10, "09:00", 12,
            "Siram sedikit saja dan jauhkan dari tempat lembap.", R.drawable.plant_kaktus),
        Sample("cabai", "Cabai Rawit", "Sayur", "Teras", 2, "16:00", 1,
            "Butuh sinar matahari penuh. Beri pupuk sebulan sekali.", R.drawable.plant_cabai),
        Sample("tomat", "Tomat Cherry", "Sayur", "Teras", 2, "16:30", 3,
            "Pasang ajir supaya batang tidak roboh saat berbuah.", R.drawable.plant_tomat),
        Sample("kemangi", "Kemangi", "Herbal", "Dapur", 2, "06:30", 2,
            "Petik daun bagian atas agar tumbuh bercabang.", R.drawable.plant_kemangi),
        Sample("mint", "Mint", "Herbal", "Balkon", 3, "07:00", 2,
            "Tumbuh cepat, pangkas rutin supaya tidak terlalu lebat.", R.drawable.plant_mint),
        Sample("lavender", "Lavender", "Herbal", "Jendela", 5, "08:30", 1,
            "Perlu banyak cahaya dan tanah yang drainasenya baik.", R.drawable.plant_lavender),
        Sample("stroberi", "Stroberi", "Buah", "Balkon", 2, "07:00", 0,
            "Jaga tanah tetap lembap tapi tidak becek.", R.drawable.plant_stroberi)
    )

    fun isSamplePhoto(path: String): Boolean = path.startsWith(PHOTO_PREFIX)

    @DrawableRes
    fun drawableFor(path: String): Int? =
        samples.firstOrNull { PHOTO_PREFIX + it.key == path }?.drawable

    fun build(now: Long = System.currentTimeMillis()): List<Plant> =
        samples.mapIndexed { index, s ->
            Plant(
                id = "sample_" + s.key,
                nama = s.nama,
                jenis = s.jenis,
                lokasi = s.lokasi,
                intervalSiramHari = s.interval,
                jamSiram = s.jam,
                terakhirDisiram = now - s.daysAgo * DAY_MILLIS,
                fotoPath = PHOTO_PREFIX + s.key,
                catatan = s.catatan,
                createdAt = now - index * 1000L
            )
        }
}
