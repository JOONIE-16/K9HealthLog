package com.yoonie.k9healthlog.data

data class HealthEvent(
    val id: Int = 0,
    val title: String,           // "Cojera pata trasera"
    val description: String,     // detalle del evento
    val category: String,        // "Médico" | "Dieta" | "Síntomas"
    val date: String,            // "2025-03-26"
    val status: String = "Activo", // "Activo" | "En mejora" | "Resuelto"
    // ── Campos de alerta ──────────────────
    val alertEnabled: Boolean = false,
    val alertType: String = "minutos antes",  // "en el momento", "minutos antes", "horas antes", "días antes", "semanas antes"
    val alertAmount: Int = 15                 // cuántos minutos/horas/días/semanas antes
)
