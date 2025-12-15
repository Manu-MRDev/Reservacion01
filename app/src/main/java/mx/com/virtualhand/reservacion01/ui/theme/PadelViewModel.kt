package mx.com.virtualhand.reservacion01.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.com.virtualhand.reservacion01.domain.PadelReserva
import mx.com.virtualhand.reservacion01.domain.PadelUseCase

class PadelViewModel(
    private val useCase: PadelUseCase
) : ViewModel() {

    private val _reservas = MutableStateFlow<List<PadelReserva>>(emptyList())
    val reservas: StateFlow<List<PadelReserva>> = _reservas

    init {
        viewModelScope.launch {
            useCase.getReservasRealtime().collect {
                _reservas.value = it
            }
        }
    }

    fun saveReserva(reserva: PadelReserva) {
        useCase.saveReserva(reserva) { }
    }

    fun deleteReserva(id: String) {
        useCase.deleteReserva(id) { }
    }
}