package com.luisleite.minhaescala.ui.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.* // ou rounded, outlined
import androidx.compose.ui.graphics.vector.ImageVector

object IconRegistry {
    // Mapa de CHAVE (String para o Banco) -> ÍCONE (Visual)
    private val availableIcons = mapOf(
        "TROCA" to Icons.Default.SwapHoriz,
        "IMPORTANTE" to Icons.Default.Star,
        "EXTRA" to Icons.Default.Extension
        // Adicione quantos quiser aqui
    )

    fun getIcon(key: String?): ImageVector {
        return availableIcons[key] ?: Icons.Default.Circle // Ícone padrão caso não encontre
    }

    fun getAllKeys(): List<String> = availableIcons.keys.toList()

    fun getAllIcons(): Map<String, ImageVector> = availableIcons
}