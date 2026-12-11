package com.santiagosoler.tallerclase6.model

import androidx.compose.ui.graphics.vector.ImageVector

data class DestinoColombia(
    val id: Int,
    val nombre: String,
    val categoria: String,
    val descripcion: String,
    val datoExtra: String,
    val ubicacion: String,
    val icono: ImageVector
)
