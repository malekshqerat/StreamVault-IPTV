package com.streamvault.app.ui.design

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * beOUT 1.8.2 themes: an accent (the two ribbon colours) and a ground (the dark backgrounds), picked in
 * Settings › Appearance. [AppColors] reads them as Compose state, so the whole app changes at once.
 */
object BeoutTheme {
    data class Accent(val id: String, val violet: Color, val fuchsia: Color)

    data class Ground(
        val id: String,
        val canvas: Color,
        val elevated: Color,
        val surface: Color,
        val surfaceElevated: Color,
        val emphasis: Color,
        val accent: Color
    )

    val accents = listOf(
        Accent("royal", Color(0xFF6D4BC9), Color(0xFFB87BF4)),
        Accent("fuchsia", Color(0xFF8B5CF6), Color(0xFFE879F9)),
        Accent("violet", Color(0xFF6D28D9), Color(0xFFA78BFA)),
        Accent("sky", Color(0xFF2563EB), Color(0xFF38BDF8)),
        Accent("mint", Color(0xFF059669), Color(0xFF34D399)),
        Accent("sunset", Color(0xFFEA580C), Color(0xFFFFB547)),
        Accent("rose", Color(0xFFE11D48), Color(0xFFFB7185))
    )

    val grounds = listOf(
        Ground("royal", Color(0xFF0B0817), Color(0xFF120E22), Color(0xFF18132D), Color(0xFF201A3A), Color(0xFF2C2450), Color(0xFF3A2F66)),
        Ground("warm", Color(0xFF0A0708), Color(0xFF120D10), Color(0xFF171116), Color(0xFF1E161D), Color(0xFF2A1F29), Color(0xFF382837)),
        Ground("night", Color(0xFF07090F), Color(0xFF0D111A), Color(0xFF121722), Color(0xFF18202D), Color(0xFF222B3B), Color(0xFF2E3A4E)),
        Ground("black", Color(0xFF000000), Color(0xFF0B0B0B), Color(0xFF121212), Color(0xFF1A1A1A), Color(0xFF252525), Color(0xFF323232))
    )

    var accent by mutableStateOf(accents.first())
        private set
    var ground by mutableStateOf(grounds.first())
        private set

    private const val PREFS = "beout_theme"

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        accent = accents.firstOrNull { it.id == prefs.getString("accent2", null) } ?: accents.first()
        ground = grounds.firstOrNull { it.id == prefs.getString("ground2", null) } ?: grounds.first()
    }

    fun setAccent(context: Context, id: String) {
        accent = accents.firstOrNull { it.id == id } ?: return
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("accent2", id).apply()
    }

    fun setGround(context: Context, id: String) {
        ground = grounds.firstOrNull { it.id == id } ?: return
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("ground2", id).apply()
    }
}
