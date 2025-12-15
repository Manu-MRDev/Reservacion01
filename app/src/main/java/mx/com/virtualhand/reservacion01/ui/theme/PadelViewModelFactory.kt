package mx.com.virtualhand.reservacion01.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import mx.com.virtualhand.reservacion01.domain.PadelUseCase

class PadelViewModelFactory(
    private val useCase: PadelUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PadelViewModel::class.java)) {
            return PadelViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
