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
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

/* ===================================================================== */
/* ============================ DOMAIN ================================= */
/* ===================================================================== */

data class BasquetReserva(
    val id: String = "",
    val cancha: Int = 1,
    val fecha: String = "",
    val hora: String = "",
    val nombreUsuario: String = ""
)

/* ===================================================================== */
/* ============================ REPOSITORY ============================== */
/* ===================================================================== */

class BasquetRepository(private val db: FirebaseFirestore) {

    private val collection = db.collection("basquet_reservas")

    fun addOrUpdateReserva(reserva: BasquetReserva, onComplete: (Boolean) -> Unit) {
        val docRef =
            if (reserva.id.isEmpty()) collection.document()
            else collection.document(reserva.id)

        docRef.set(reserva.copy(id = docRef.id))
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getReservasRealtime() = callbackFlow<List<BasquetReserva>> {
        val listener: ListenerRegistration =
            collection.addSnapshotListener { snapshot, _ ->
                val list = snapshot?.toObjects(BasquetReserva::class.java) ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun deleteReserva(id: String, onComplete: (Boolean) -> Unit) {
        collection.document(id)
            .delete()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }
}

/* ===================================================================== */
/* ============================ USE CASE ================================ */
/* ===================================================================== */

class BasquetUseCase(private val repository: BasquetRepository) {

    fun saveReserva(reserva: BasquetReserva, onComplete: (Boolean) -> Unit) {
        repository.addOrUpdateReserva(reserva, onComplete)
    }

    fun getReservasRealtime() = repository.getReservasRealtime()

    fun deleteReserva(id: String, onComplete: (Boolean) -> Unit) {
        repository.deleteReserva(id, onComplete)
    }
}

/* ===================================================================== */
/* ============================ VIEWMODEL =============================== */
/* ===================================================================== */

class BasquetViewModel(
    private val useCase: BasquetUseCase
) : ViewModel() {

    private val _reservas = MutableStateFlow<List<BasquetReserva>>(emptyList())
    val reservas: StateFlow<List<BasquetReserva>> = _reservas

    init {
        viewModelScope.launch {
            useCase.getReservasRealtime().collect {
                _reservas.value = it
            }
        }
    }

    fun saveReserva(reserva: BasquetReserva) {
        useCase.saveReserva(reserva) { }
    }

    fun deleteReserva(id: String) {
        useCase.deleteReserva(id) { }
    }
}

/* ===================================================================== */
/* ======================== VIEWMODEL FACTORY =========================== */
/* ===================================================================== */

class BasquetViewModelFactory(
    private val useCase: BasquetUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BasquetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BasquetViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel")
    }
}

/* ===================================================================== */
/* ============================ SCREEN ================================= */
/* ===================================================================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasquetScreen(nav: NavController) {

    val db = FirebaseFirestore.getInstance()
    val repository = remember { BasquetRepository(db) }
    val useCase = remember { BasquetUseCase(repository) }

    val viewModel: BasquetViewModel = viewModel(
        factory = BasquetViewModelFactory(useCase)
    )

    val reservas by viewModel.reservas.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var current by remember { mutableStateOf<BasquetReserva?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reservas Básquetbol") },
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
                        modifier = Modifier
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
            BasquetForm(
                reserva = current,
                onSave = {
                    viewModel.saveReserva(it)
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
fun BasquetForm(
    reserva: BasquetReserva?,
    onSave: (BasquetReserva) -> Unit,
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
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                Text(
                    text = if (reserva == null)
                        "Agregar Reserva Básquetbol"
                    else
                        "Editar Reserva Básquetbol",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = cancha,
                    onValueChange = { cancha = it },
                    label = { Text("Número de cancha") },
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
                                    BasquetReserva(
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
