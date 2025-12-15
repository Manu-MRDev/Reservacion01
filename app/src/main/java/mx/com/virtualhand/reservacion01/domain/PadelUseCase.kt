package mx.com.virtualhand.reservacion01.domain

import kotlinx.coroutines.flow.Flow
import mx.com.virtualhand.reservacion01.data.PadelRepository

class PadelUseCase(private val repository: PadelRepository) {

    fun saveReserva(reserva: PadelReserva, onComplete: (Boolean) -> Unit) {
        repository.addOrUpdateReserva(reserva, onComplete)
    }

    fun getReservasRealtime(): Flow<List<PadelReserva>> {
        return repository.getReservasRealtime()
    }

    fun deleteReserva(id: String, onComplete: (Boolean) -> Unit) {
        repository.deleteReserva(id, onComplete)
    }
}