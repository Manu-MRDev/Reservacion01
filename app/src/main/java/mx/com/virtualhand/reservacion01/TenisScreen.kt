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

data class TenisReserva(
    val id: String = "",
    val cancha: Int = 1,          // Canchas 1 a 6
    val fecha: String = "",
    val hora: String = "",
    val nombreUsuario: String = ""
)

/* ===================================================================== */
/* ============================ REPOSITORY ============================== */
/* ===================================================================== */

class TenisRepository(private val db: FirebaseFirestore) {

    private val collection = db.collection("tenis_reservas")

    fun addOrUpdateReserva(reserva: TenisReserva, onComplete: (Boolean) -> Unit) {
        val doc =
            if (reserva.id.isEmpty()) collection.document()
            else collection.document(reserva.id)

        doc.set(reserva.copy(id = doc.id))
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getReservasRealtime() = callbackFlow<List<TenisReserva>> {
        val listener: ListenerRegistration =
            collection.addSnapshotListener { snapshot, _ ->
                val list = snapshot?.toObjects(TenisReserva::class.java) ?: emptyList()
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

class TenisUseCase(private val repository: TenisRepository) {

    fun saveReserva(reserva: TenisReserva, onComplete: (Boolean) -> Unit) {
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

class TenisViewModel(
    private val useCase: TenisUseCase
) : ViewModel() {

    private val _reservas = MutableStateFlow<List<TenisReserva>>(emptyList())
    val reservas: StateFlow<List<TenisReserva>> = _reservas

    init {
        viewModelScope.launch {
            useCase.getReservasRealtime().collect {
                _reservas.value = it
            }
        }
    }

    fun saveReserva(reserva: TenisReserva) {
        useCase.saveReserva(reserva) { }
    }

    fun deleteReserva(id: String) {
        useCase.deleteReserva(id) { }
    }
}

/* ===================================================================== */
/* ======================== VIEWMODEL FACTORY =========================== */
/* ===================================================================== */

class TenisViewModelFactory(
    private val useCase: TenisUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TenisViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TenisViewModel(useCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel")
    }
}

/* ===================================================================== */
/* ============================ SCREEN ================================= */
/* ===================================================================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenisScreen(nav: NavController) {

    val db = FirebaseFirestore.getInstance()
    val repository = remember { TenisRepository(db) }
    val useCase = remember { TenisUseCase(repository) }

    val viewModel: TenisViewModel = viewModel(
        factory = TenisViewModelFactory(useCase)
    )

    val reservas by viewModel.reservas.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var current by remember { mutableStateOf<TenisReserva?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reservas Tenis") },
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
            TenisForm(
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
fun TenisForm(
    reserva: TenisReserva?,
    onSave: (TenisReserva) -> Unit,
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
                    text = if (reserva == null) "Agregar Reserva Tenis" else "Editar Reserva Tenis",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = cancha,
                    onValueChange = { cancha = it },
                    label = { Text("Cancha (1 a 6)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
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

                    Button(onClick = {
                        if (fecha.isNotEmpty() && hora.isNotEmpty()) {
                            onSave(
                                TenisReserva(
                                    id = reserva?.id ?: "",
                                    cancha = cancha.toIntOrNull() ?: 1,
                                    fecha = fecha,
                                    hora = hora,
                                    nombreUsuario = nombre
                                )
                            )
                        }
                    }) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}
