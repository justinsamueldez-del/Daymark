package com.daymark.app

import android.content.Context
import java.time.LocalDate

object AttendanceStore {
    private const val PREFS = "daymark_attendance"
    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun get(context: Context, date: String): String =
        prefs(context).getString(date, "UNMARKED") ?: "UNMARKED"

    fun set(context: Context, date: String, status: String) {
        prefs(context).edit().putString(date, status).apply()
    }

    fun today(): String = LocalDate.now().toString()

    fun all(context: Context): Map<String, String> =
        prefs(context).all.mapNotNull { (key, value) ->
            if (value is String && value in listOf("PRESENT", "ABSENT")) key to value else null
        }.toMap()

    fun count(context: Context, status: String): Int =
        all(context).values.count { it == status }
}
