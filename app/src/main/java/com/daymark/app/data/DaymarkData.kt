package com.daymark.app.data

import android.content.Context
import android.net.Uri
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

const val PRESENT = "PRESENT"
const val ABSENT = "ABSENT"

data class DayRecord(
    val date: LocalDate,
    val status: String,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class DaymarkSettings(
    val theme: String = "DARK",
    val accent: String = "MINT",
    val navStyle: String = "MORPH",
    val glassEnabled: Boolean = true,
    val refraction: Float = 0.18f,
    val blur: Float = 2.5f,
    val radius: Int = 28,
    val motion: String = "SPRING",
    val haptics: Boolean = true
)

class DaymarkRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("daymark_local", Context.MODE_PRIVATE)

    fun records(): List<DayRecord> = prefs.all.mapNotNull { (key, raw) ->
        if (!key.startsWith(ENTRY_PREFIX) || raw !is String) return@mapNotNull null
        runCatching {
            val date = LocalDate.parse(key.removePrefix(ENTRY_PREFIX))
            val json = JSONObject(raw)
            val status = json.optString("status", "")
            if (status != PRESENT && status != ABSENT) return@runCatching null
            DayRecord(date, status, json.optString("note", ""), json.optLong("updatedAt", 0L))
        }.getOrNull()
    }.sortedByDescending { it.date }

    fun record(date: LocalDate): DayRecord? {
        val raw = prefs.getString(ENTRY_PREFIX + date, null) ?: return null
        return runCatching {
            val json = JSONObject(raw)
            val status = json.optString("status", "")
            if (status != PRESENT && status != ABSENT) null
            else DayRecord(date, status, json.optString("note", ""), json.optLong("updatedAt", 0L))
        }.getOrNull()
    }

    fun save(record: DayRecord) {
        val json = JSONObject().apply {
            put("status", record.status)
            put("note", record.note)
            put("updatedAt", record.updatedAt)
        }
        prefs.edit().putString(ENTRY_PREFIX + record.date, json.toString()).apply()
    }

    fun remove(date: LocalDate) {
        prefs.edit().remove(ENTRY_PREFIX + date).apply()
    }

    fun settings(): DaymarkSettings = DaymarkSettings(
        theme = prefs.getString("setting_theme", "DARK") ?: "DARK",
        accent = prefs.getString("setting_accent", "MINT") ?: "MINT",
        navStyle = prefs.getString("setting_nav", "MORPH") ?: "MORPH",
        glassEnabled = prefs.getBoolean("setting_glass", true),
        refraction = prefs.getFloat("setting_refraction", 0.18f),
        blur = prefs.getFloat("setting_blur", 2.5f),
        radius = prefs.getInt("setting_radius", 28),
        motion = prefs.getString("setting_motion", "SPRING") ?: "SPRING",
        haptics = prefs.getBoolean("setting_haptics", true)
    )

    fun saveSettings(settings: DaymarkSettings) {
        prefs.edit()
            .putString("setting_theme", settings.theme)
            .putString("setting_accent", settings.accent)
            .putString("setting_nav", settings.navStyle)
            .putBoolean("setting_glass", settings.glassEnabled)
            .putFloat("setting_refraction", settings.refraction)
            .putFloat("setting_blur", settings.blur)
            .putInt("setting_radius", settings.radius)
            .putString("setting_motion", settings.motion)
            .putBoolean("setting_haptics", settings.haptics)
            .apply()
    }

    fun resetAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val ENTRY_PREFIX = "entry_"
    }
}

object DaymarkExporter {
    private val dateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy")

    fun writeCsv(context: Context, uri: Uri, records: List<DayRecord>): Boolean = runCatching {
        context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { writer ->
            writer.appendLine("Date,Attendance,Training notes")
            records.sortedBy { it.date }.forEach { record ->
                writer.append(csv(record.date.format(dateFormatter)))
                    .append(',').append(csv(if (record.status == PRESENT) "Present" else "Absent"))
                    .append(',').append(csv(record.note))
                    .appendLine()
            }
        } ?: error("Unable to open the selected file")
        true
    }.getOrDefault(false)

    fun writePdf(context: Context, uri: Uri, records: List<DayRecord>): Boolean = runCatching {
        val document = PdfDocument()
        val sorted = records.sortedBy { it.date }
        val rowsPerPage = 28
        val pageCount = maxOf(1, (sorted.size + rowsPerPage - 1) / rowsPerPage)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(20, 45, 51)
            textSize = 22f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(95, 112, 119)
            textSize = 10f
        }
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(20, 45, 51)
            textSize = 10f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(41, 54, 60)
            textSize = 9f
        }
        repeat(pageCount) { pageIndex ->
            val info = PdfDocument.PageInfo.Builder(595, 842, pageIndex + 1).create()
            val page = document.startPage(info)
            val canvas: Canvas = page.canvas
            canvas.drawColor(android.graphics.Color.rgb(249, 251, 250))
            canvas.drawText("DAYMARK", 42f, 56f, titlePaint)
            canvas.drawText("INDUSTRIAL TRAINING ATTENDANCE LOGBOOK", 42f, 75f, subPaint)
            canvas.drawText("Generated ${LocalDate.now().format(dateFormatter)}", 42f, 93f, subPaint)
            canvas.drawLine(42f, 108f, 553f, 108f, subPaint)
            canvas.drawText("DATE", 42f, 132f, headPaint)
            canvas.drawText("STATUS", 190f, 132f, headPaint)
            canvas.drawText("TRAINING NOTES", 275f, 132f, headPaint)
            val start = pageIndex * rowsPerPage
            val end = minOf(sorted.size, start + rowsPerPage)
            var y = 155f
            if (start == end) {
                canvas.drawText("No attendance records yet.", 42f, y, bodyPaint)
            } else {
                for (index in start until end) {
                    val row = sorted[index]
                    canvas.drawLine(42f, y - 11f, 553f, y - 11f, subPaint)
                    canvas.drawText(row.date.format(dateFormatter), 42f, y + 3f, bodyPaint)
                    canvas.drawText(if (row.status == PRESENT) "Present" else "Absent", 190f, y + 3f, bodyPaint)
                    val note = row.note.replace('\n', ' ').take(46)
                    canvas.drawText(if (note.isBlank()) "—" else note, 275f, y + 3f, bodyPaint)
                    y += 23f
                }
            }
            canvas.drawText("Page ${pageIndex + 1} of $pageCount", 480f, 810f, subPaint)
            document.finishPage(page)
        }
        context.contentResolver.openOutputStream(uri)?.use { document.writeTo(it) }
            ?: error("Unable to open the selected file")
        document.close()
        true
    }.getOrDefault(false)

    private fun csv(value: String): String = "\"${value.replace("\"", "\"\"")}\""
}
