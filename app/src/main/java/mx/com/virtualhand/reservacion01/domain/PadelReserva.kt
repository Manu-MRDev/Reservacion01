package mx.com.virtualhand.reservacion01.domain

data class PadelReserva(
    val id: String = "",
    val cancha: Int = 1,          // Cancha 1 o 2
    val fecha: String = "",       // "2025-03-10"
    val hora: String = "",        // "18:00"
    val nombreUsuario: String = ""
)