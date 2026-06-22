package com.example.ecodaily.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class RetoCategory(val label: String, val icon: ImageVector, val color: Color) {
    AGUA("Agua", Icons.Filled.WaterDrop, Color(0xFF29B6F6)),
    MOVILIDAD("Movilidad", Icons.Filled.DirectionsBus, Color(0xFF7E57C2)),
    RESIDUOS("Residuos", Icons.Filled.Recycling, Color(0xFF26A69A)),
    ENERGIA("Energía", Icons.Filled.Bolt, Color(0xFFF9A825)),
    NATURALEZA("Naturaleza", Icons.Filled.Park, Color(0xFF66BB6A))
}

data class Reto(
    val id: Int, val titulo: String, val descripcion: String, val puntos: Int, val categoria: RetoCategory,
    val completado: Boolean = false,
    val aguaSalvada: Int = 0, val co2Evitado: Int = 0, val residuosReciclados: Int = 0
)

data class RankingEntry(val userId: String, val nombre: String, val ecoPoints: Int, val avatarEmoji: String, val esUsuarioActual: Boolean = false)
data class Achievement(val icon: ImageVector, val title: String, val description: String, val unlocked: Boolean)