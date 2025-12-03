package com.luisleite.minhaescala.ui.utils

import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt

data class ColorShade(val name: String, val hex: String) {

    val color: Color
        get() {
            val colorString = hex.removePrefix("#")

            val argbString = "FF$colorString"

            return Color(argbString.toLong(radix = 16))
        }
}


object ColorsPalette {
    val palette: Map<String, List<ColorShade>> = mapOf(
        "Gray" to listOf(
            ColorShade("400", "#A3A3A3"),
            ColorShade("500", "#737373"),
            ColorShade("600", "#525252"),
            ColorShade("700", "#404040"),
            ColorShade("800", "#262626")
        ),
        "Red" to listOf(
            ColorShade("400", "#F87171"),
            ColorShade("500", "#EF4444"),
            ColorShade("600", "#DC2626"),
            ColorShade("700", "#B91C1C"),
            ColorShade("800", "#991B1B")
        ),
        "Orange" to listOf(
            ColorShade("400", "#FB923C"),
            ColorShade("500", "#F97316"),
            ColorShade("600", "#EA580C"),
            ColorShade("700", "#C2410C"),
            ColorShade("800", "#9A3412")
        ),
        "Amber" to listOf(
            ColorShade("400", "#FACC15"),
            ColorShade("500", "#EAB308"),
            ColorShade("600", "#CA8A04"),
            ColorShade("700", "#A16207"),
            ColorShade("800", "#854D0E")
        ),
        "Green" to listOf(
            ColorShade("400", "#4ADE80"),
            ColorShade("500", "#22C55E"),
            ColorShade("600", "#16A34A"),
            ColorShade("700", "#15803D"),
            ColorShade("800", "#166534")
        ),
        "Teal" to listOf(
            ColorShade("400", "#2DD4BF"),
            ColorShade("500", "#14B8A6"),
            ColorShade("600", "#0D9488"),
            ColorShade("700", "#0F766E"),
            ColorShade("800", "#115E59")
        ),
        "Blue" to listOf(
            ColorShade("400", "#60A5FA"),
            ColorShade("500", "#3B82F6"),
            ColorShade("600", "#2563EB"),
            ColorShade("700", "#1D4ED8"),
            ColorShade("800", "#1E40AF")
        ),
        "Indigo" to listOf(
            ColorShade("400", "#818CF8"),
            ColorShade("500", "#6366F1"),
            ColorShade("600", "#4F46E5"),
            ColorShade("700", "#4338CA"),
            ColorShade("800", "#3730A3")
        ),
        "Purple" to listOf(
            ColorShade("400", "#A78BFA"),
            ColorShade("500", "#8B5CF6"),
            ColorShade("600", "#7C3AED"),
            ColorShade("700", "#6D28D9"),
            ColorShade("800", "#5B21B6")
        ),
        "Pink" to listOf(
            ColorShade("400", "#F472B6"),
            ColorShade("500", "#EC4899"),
            ColorShade("600", "#DB2777"),
            ColorShade("700", "#BE185D"),
            ColorShade("800", "#9D174D")
        )
    )
}