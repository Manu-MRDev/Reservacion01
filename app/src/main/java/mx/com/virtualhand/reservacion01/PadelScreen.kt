package mx.com.virtualhand.reservacion01

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.com.virtualhand.reservacion01.domain.PadelReserva
import mx.com.virtualhand.reservacion01.data.PadelRepository
import mx.com.virtualhand.reservacion01.domain.PadelUseCase

/* ===================================================================== */
/* ============================ VIEWMODEL =============================== */
/* ===================================================================== */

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

/* ===================================================================== */
/* ======================== VIEWMODEL FACTORY =========================== */
/* ===================================================================== */

class PadelViewModelFactory(
    private val useCase: PadelUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PadelViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PadelViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

/* ===================================================================== */
/* ============================ SCREEN ================================= */
/* ===================================================================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PadelScreen(nav: NavController) {

    // 🔥 DEPENDENCIAS CREADAS CORRECTAMENTE
    val db = FirebaseFirestore.getInstance()
    val repository = remember { PadelRepository(db) }
    val useCase = remember { PadelUseCase(repository) }

    val viewModel: PadelViewModel = viewModel(
        factory = PadelViewModelFactory(useCase)
    )

    val reservas by viewModel.reservas.collectAsState()

    var showForm by remember { mutableStateOf(false) }
    var current by remember { mutableStateOf<PadelReserva?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reservas Pádel") },
                navigationIcon = {
                    TextButton(onClick = { nav.popBackStack() }) {
                        Text("Atrás")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp)
        ) {

            Button(onClick = {
                current = null
                showForm = true
            }) {
                Text("Agregar Reserva")
            }

            Spacer(Modifier.height(16.dp))

            LazyColumn {
                items(reservas) { reserva ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                current = reserva
                                showForm = true
                            }
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Cancha ${reserva.cancha}")
                            Text("${reserva.fecha} - ${reserva.hora}")
                            Text(reserva.nombreUsuario)
                        }

                        IconButton(onClick = {
                            viewModel.deleteReserva(reserva.id)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                        }
                    }
                    Divider()
                }
            }
        }

        if (showForm) {
            PadelForm(
                reserva = current,
                onSave = { reserva ->
                    viewModel.saveReserva(reserva)
                    showForm = false
                    current = null
                },
                onCancel = {
                    showForm = false
                    current = null
                }
            )
        }
    }
}

/* ===================================================================== */
/* ============================ FORM =================================== */
/* ===================================================================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PadelForm(
    reserva: PadelReserva?,
    onSave: (PadelReserva) -> Unit,
    onCancel: () -> Unit
) {
    var cancha by remember { mutableStateOf(reserva?.cancha?.toString() ?: "1") }
    var fecha by remember { mutableStateOf(reserva?.fecha ?: "") }
    var hora by remember { mutableStateOf(reserva?.hora ?: "") }
    var nombre by remember { mutableStateOf(reserva?.nombreUsuario ?: "") }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            tonalElevation = 6.dp,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                Text(
                    text = if (reserva == null) "Agregar Reserva Pádel" else "Editar Reserva Pádel",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = cancha,
                    onValueChange = { cancha = it },
                    label = { Text("Cancha (1 o 2)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = fecha,
                    onValueChange = { fecha = it },
                    label = { Text("Fecha (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = hora,
                    onValueChange = { hora = it },
                    label = { Text("Hora (HH:MM)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del jugador") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(onClick = onCancel) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = {
                            if (fecha.isNotEmpty() && hora.isNotEmpty()) {
                                onSave(
                                    PadelReserva(
                                        id = reserva?.id ?: "",
                                        cancha = cancha.toIntOrNull() ?: 1,
                                        fecha = fecha,
                                        hora = hora,
                                        nombreUsuario = nombre
                                    )
                                )
                            }
                        }
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}