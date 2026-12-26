package com.rahatgul.shiftmate.data.remote

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import com.rahatgul.shiftmate.data.model.Incident
import com.rahatgul.shiftmate.data.model.Shift
import com.rahatgul.shiftmate.data.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thin wrapper around Firebase. Repositories depend on this class only,
 * so Firebase APIs never leak into ViewModels or UI code.
 */
@Singleton
class FirebaseDataSource @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    val currentUid: String? get() = auth.currentUser?.uid

    suspend fun signIn(email: String, password: String): String {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        return result.user?.uid ?: error("Sign-in succeeded but no user returned")
    }

    fun signOut() = auth.signOut()

    suspend fun fetchUser(uid: String): User? =
        firestore.collection("users").document(uid).get().await()
            .toObject(User::class.java)?.copy(uid = uid)

    /** Real-time shifts for one officer, as a Flow. */
    fun observeOfficerShifts(officerId: String): Flow<List<Shift>> = callbackFlow {
        val registration: ListenerRegistration = firestore.collection("shifts")
            .whereEqualTo("officerId", officerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val shifts = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Shift::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(shifts.sortedBy { it.startTime })
            }
        awaitClose { registration.remove() }
    }

    /** Real-time shifts for all officers (manager view). */
    fun observeAllShifts(): Flow<List<Shift>> = callbackFlow {
        val registration = firestore.collection("shifts")
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val shifts = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Shift::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(shifts.sortedBy { it.startTime })
            }
        awaitClose { registration.remove() }
    }

    suspend fun saveShift(shift: Shift) {
        firestore.collection("shifts").document(shift.id)
            .set(shift.copy(syncPending = false)).await()
    }

    fun observeIncidents(): Flow<List<Incident>> = callbackFlow {
        val registration = firestore.collection("incidents")
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val incidents = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Incident::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(incidents.sortedByDescending { it.createdAt })
            }
        awaitClose { registration.remove() }
    }

    suspend fun saveIncident(incident: Incident) {
        firestore.collection("incidents").document(incident.id)
            .set(incident.copy(syncPending = false, localPhotoPath = null)).await()
    }

    /** Uploads an incident photo and returns its download URL. */
    suspend fun uploadIncidentPhoto(incidentId: String, localPath: String): String {
        val ref = storage.reference.child("incidents/$incidentId.jpg")
        ref.putFile(Uri.fromFile(File(localPath))).await()
        return ref.downloadUrl.await().toString()
    }
}
