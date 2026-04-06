package com.yoonie.k9healthlog.data

data class HealthEvent(
    val id: Int = 0,
    val title: String,           // "Cojera pata trasera"
    val description: String,     // detalle del evento
    val category: String,        // "Médico" | "Dieta" | "Síntomas"
    val date: String,            // "2025-03-26"
    val status: String = "Activo" // "Activo" | "En mejora" | "Resuelto"
)
