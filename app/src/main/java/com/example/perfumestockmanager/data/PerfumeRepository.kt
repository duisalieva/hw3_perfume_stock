package com.example.perfumestockmanager.data

import androidx.room3.withWriteTransaction
import com.example.perfumestockmanager.data.cloud.UserPerfumeCloudDataSource
import com.example.perfumestockmanager.data.cloud.toEntity
import com.example.perfumestockmanager.data.local.DecantTransactionEntity
import com.example.perfumestockmanager.data.local.MarketDao
import com.example.perfumestockmanager.data.local.PerfumeDao
import com.example.perfumestockmanager.data.local.PerfumeDatabase
import com.example.perfumestockmanager.data.local.PerfumeEntity
import com.example.perfumestockmanager.data.local.PerfumeWithTransactions
import com.example.perfumestockmanager.data.local.TransactionDao
import com.example.perfumestockmanager.data.remote.MarketApiService
import com.example.perfumestockmanager.domain.MarketProduct
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class PerfumeRepository(
    private val database: PerfumeDatabase,
    private val perfumeDao: PerfumeDao,
    private val transactionDao: TransactionDao,
    private val marketDao: MarketDao,
    private val apiService: MarketApiService,
    private val cloudDataSource: UserPerfumeCloudDataSource
) {

    private val activeOwnerUid = MutableStateFlow<String?>(null)

    val perfumesWithTransactions: Flow<List<PerfumeWithTransactions>> =
        activeOwnerUid.flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList())
            else perfumeDao.observePerfumesWithTransactions(uid)
        }

    val allTransactions: Flow<List<DecantTransactionEntity>> =
        activeOwnerUid.flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList())
            else transactionDao.observeAllTransactions(uid)
        }

    val cachedMarketProducts: Flow<List<MarketProduct>> =
        marketDao.observeMarketProducts().map { entities ->
            entities.map { it.toDomain() }
        }

    fun setActiveOwner(uid: String?) {
        activeOwnerUid.value = uid
    }

    /**
     * Called after sign-in/sign-up/session restore.
     * 1) exposes only this uid's local rows,
     * 2) claims rows created by the pre-account version of the app,
     * 3) queues local rows to Firestore,
     * 4) merges the remote collection back into Room.
     */
    suspend fun activateUser(uid: String): Int {
        setActiveOwner(uid)
        claimLegacyLocalData(uid)
        uploadLocalSnapshot(uid)
        return syncCollectionFromCloud(uid)
    }

    suspend fun syncCollectionFromCloud(uid: String): Int {
        val remotePerfumes = cloudDataSource.fetchPerfumes(uid)

        database.withWriteTransaction {
            remotePerfumes.forEach { cloudPerfume ->
                val existing = perfumeDao.getByRemoteId(uid, cloudPerfume.remoteId)
                if (existing == null) {
                    perfumeDao.insertPerfume(cloudPerfume.toEntity(ownerUid = uid))
                } else {
                    perfumeDao.updatePerfume(
                        cloudPerfume.toEntity(ownerUid = uid, localId = existing.id)
                    )
                }
            }
        }

        return remotePerfumes.size
    }

    suspend fun insertPerfume(uid: String, perfume: PerfumeEntity): PerfumeEntity {
        val prepared = perfume.copy(
            id = 0,
            ownerUid = uid,
            remoteId = perfume.remoteId.ifBlank { UUID.randomUUID().toString() }
        )
        val localId = perfumeDao.insertPerfume(prepared).toInt()
        val saved = prepared.copy(id = localId)
        cloudDataSource.queueSave(uid, saved)
        return saved
    }

    suspend fun updatePerfume(uid: String, perfume: PerfumeEntity): PerfumeEntity {
        val prepared = perfume.copy(
            ownerUid = uid,
            remoteId = perfume.remoteId.ifBlank { UUID.randomUUID().toString() }
        )
        perfumeDao.updatePerfume(prepared)
        cloudDataSource.queueSave(uid, prepared)
        return prepared
    }

    suspend fun deletePerfume(uid: String, perfume: PerfumeEntity) {
        perfumeDao.deletePerfume(perfume)
        cloudDataSource.queueDelete(uid, perfume.remoteId)
    }

    suspend fun addMarketToWishlist(uid: String, product: MarketProduct): Boolean {
        val remoteId = "market-${product.id}"
        if (perfumeDao.getByRemoteId(uid, remoteId) != null) return false

        val entity = PerfumeEntity(
            ownerUid = uid,
            remoteId = remoteId,
            brand = product.brand ?: "Unknown brand",
            name = product.title,
            concentration = null,
            volumeMl = 0,
            remainingMl = 0,
            fragranceFamily = product.category,
            topNotes = null,
            heartNotes = null,
            baseNotes = null,
            status = "wishlist"
        )
        val localId = perfumeDao.insertPerfume(entity).toInt()
        cloudDataSource.queueSave(uid, entity.copy(id = localId))
        return true
    }

    suspend fun recordDecant(
        uid: String,
        perfume: PerfumeEntity,
        amountMl: Int,
        priceKzt: Int
    ): PerfumeEntity {
        val updatedPerfume = perfume.copy(
            ownerUid = uid,
            remainingMl = perfume.remainingMl - amountMl
        )

        database.withWriteTransaction {
            perfumeDao.updatePerfume(updatedPerfume)
            transactionDao.insertTransaction(
                DecantTransactionEntity(
                    ownerUid = uid,
                    perfumeId = perfume.id,
                    perfumeName = "${perfume.brand} ${perfume.name}",
                    amountMl = amountMl,
                    priceKzt = priceKzt
                )
            )
        }

        cloudDataSource.queueSave(uid, updatedPerfume)
        return updatedPerfume
    }

    suspend fun refreshMarket(): Int {
        val response = apiService.getFragrances()
        if (response.products.isEmpty()) {
            throw IllegalStateException("Market API returned no products")
        }
        val updatedAt = System.currentTimeMillis()
        val entities = response.products.map { it.toEntity(updatedAt) }

        database.withWriteTransaction {
            marketDao.clearAll()
            marketDao.insertAll(entities)
        }

        return entities.size
    }

    private suspend fun claimLegacyLocalData(uid: String) {
        val legacy = perfumeDao.getLegacyPerfumes()
        database.withWriteTransaction {
            legacy.forEach { old ->
                perfumeDao.updatePerfume(
                    old.copy(
                        ownerUid = uid,
                        remoteId = old.remoteId.ifBlank { UUID.randomUUID().toString() }
                    )
                )
            }
            transactionDao.claimLegacyTransactions(uid)
        }
    }

    private suspend fun uploadLocalSnapshot(uid: String) {
        perfumeDao.getPerfumesForOwner(uid).forEach { local ->
            val prepared = if (local.remoteId.isBlank()) {
                val updated = local.copy(remoteId = UUID.randomUUID().toString())
                perfumeDao.updatePerfume(updated)
                updated
            } else {
                local
            }
            cloudDataSource.queueSave(uid, prepared)
        }
    }
}
