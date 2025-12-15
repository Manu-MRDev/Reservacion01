package mx.com.virtualhand.reservacion01.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import mx.com.virtualhand.reservacion01.domain.PadelReserva

class PadelRepository(private val db: FirebaseFirestore) {

    private val collection = db.collection("padel_reservas")

    fun addOrUpdateReserva(reserva: PadelReserva, onComplete: (Boolean) -> Unit) {
        val docRef =
            if (reserva.id.isEmpty()) collection.document()
            else collection.document(reserva.id)

        docRef.set(reserva.copy(id = docRef.id))
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getReservasRealtime() = callbackFlow<List<PadelReserva>> {
        val listener: ListenerRegistration =
            collection.addSnapshotListener { snapshot, _ ->
                val list = snapshot?.toObjects(PadelReserva::class.java) ?: emptyList()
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