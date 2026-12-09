package com.example.perfumestockmanager.data.cloud

import android.content.Context
import com.example.perfumestockmanager.data.auth.FirebaseProvider
import com.example.perfumestockmanager.data.auth.awaitResult
import com.example.perfumestockmanager.data.local.PerfumeEntity
import com.google.firebase.firestore.FirebaseFirestore

class UserPerfumeCloudDataSource(context: Context) {
    private val firestore: FirebaseFirestore? = FirebaseProvider.firestore(context)

    private fun collection(uid: String) = requireNotNull(firestore) {
        "Firebase is not configured. Add app/google-services.json and enable Firestore."
    }.collection("users")
        .document(uid)
        .collection("perfumes")

    suspend fun fetchPerfumes(uid: String): List<CloudPerfume> {
        val snapshot = collection(uid).get().awaitResult()
        return snapshot.documents.mapNotNull { document ->
            document.toObject(CloudPerfume::class.java)?.copy(
                remoteId = document.id
            )
        }
    }

    /**
     * Firestore has its own local persistence. A write is placed into the Firebase queue immediately
     * and is synchronized with the server when the network is available.
     */
    fun queueSave(uid: String, perfume: PerfumeEntity) {
        if (perfume.remoteId.isBlank()) return
        collection(uid)
            .document(perfume.remoteId)
            .set(perfume.toCloudPerfume())
    }

    fun queueDelete(uid: String, remoteId: String) {
        if (remoteId.isBlank()) return
        collection(uid)
            .document(remoteId)
            .delete()
    }
}

fun PerfumeEntity.toCloudPerfume(): CloudPerfume = CloudPerfume(
    remoteId = remoteId,
    brand = brand,
    name = name,
    concentration = concentration,
    volumeMl = volumeMl,
    remainingMl = remainingMl,
    fragranceFamily = fragranceFamily,
    topNotes = topNotes,
    heartNotes = heartNotes,
    baseNotes = baseNotes,
    status = status,
    updatedAt = System.currentTimeMillis()
)

fun CloudPerfume.toEntity(ownerUid: String, localId: Int = 0): PerfumeEntity = PerfumeEntity(
    id = localId,
    ownerUid = ownerUid,
    remoteId = remoteId,
    brand = brand,
    name = name,
    concentration = concentration,
    volumeMl = volumeMl,
    remainingMl = remainingMl,
    fragranceFamily = fragranceFamily,
    topNotes = topNotes,
    heartNotes = heartNotes,
    baseNotes = baseNotes,
    status = status
)
