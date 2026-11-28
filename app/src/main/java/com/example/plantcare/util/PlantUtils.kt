package com.example.plantcare.util

import android.content.Context
import android.widget.TextView
import com.example.plantcare.R
import com.example.plantcare.model.Plant
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val DAY_MILLIS = 86_400_000.0

fun parseTime(jam: String): Pair<Int, Int> {
    val parts = jam.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 7
    val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
    return hour to minute
}

private fun startOfDay(millis: Long): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = millis
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

/** Waktu penyiraman berikutnya. Jika belum pernah disiram, jatuh tempo hari tanaman ditambahkan. */
fun Plant.nextDueMillis(): Long {
    val cal = Calendar.getInstance()
    if (terakhirDisiram > 0L) {
        cal.timeInMillis = terakhirDisiram
        cal.add(Calendar.DAY_OF_YEAR, intervalSiramHari)
    } else {
        cal.timeInMillis = if (createdAt > 0L) createdAt else System.currentTimeMillis()
    }
    val (hour, minute) = parseTime(jamSiram)
    cal.set(Calendar.HOUR_OF_DAY, hour)
    cal.set(Calendar.MINUTE, minute)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

/** Negatif = terlambat, 0 = hari ini, positif = beberapa hari lagi. */
fun Plant.daysUntilDue(now: Long = System.currentTimeMillis()): Int {
    val due = startOfDay(nextDueMillis())
    val today = startOfDay(now)
    return ((due - today) / DAY_MILLIS).roundToInt()
}

fun Plant.statusText(context: Context): String {
    val days = daysUntilDue()
    return when {
        days < 0 -> context.getString(R.string.status_overdue, -days)
        days == 0 -> context.getString(R.string.status_today)
        days == 1 -> context.getString(R.string.status_tomorrow)
        else -> context.getString(R.string.status_in_days, days)
    }
}

/** Persentase waktu sejak siram terakhir menuju jadwal berikutnya (0-100). */
fun Plant.wateringProgress(now: Long = System.currentTimeMillis()): Int {
    if (terakhirDisiram <= 0L) return 100
    val total = intervalSiramHari * 86_400_000L
    if (total <= 0L) return 100
    val percent = ((now - terakhirDisiram).toDouble() / total * 100).toInt()
    return percent.coerceIn(0, 100)
}

/** Pil status: merah muda penuh jika perlu disiram, lembut jika masih lama. */
fun applyStatusPill(view: TextView, plant: Plant) {
    val due = plant.daysUntilDue() <= 0
    view.text = plant.statusText(view.context)
    view.setBackgroundResource(if (due) R.drawable.bg_status_pill_due else R.drawable.bg_status_pill)
    view.setTextColor(view.context.getColor(if (due) R.color.white else R.color.brand_dark))
}

fun List<Plant>.countDueToday(): Int = count { it.daysUntilDue() == 0 }

fun List<Plant>.countOverdue(): Int = count { it.daysUntilDue() < 0 }

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(millis))

fun filterPlants(list: List<Plant>, query: String, jenis: String): List<Plant> {
    val keyword = query.trim()
    return list.filter { plant ->
        val matchJenis = jenis.isEmpty() || plant.jenis == jenis
        val matchQuery = keyword.isEmpty() ||
            plant.nama.contains(keyword, ignoreCase = true) ||
            plant.lokasi.contains(keyword, ignoreCase = true)
        matchJenis && matchQuery
    }.sortedBy { it.nextDueMillis() }
}
