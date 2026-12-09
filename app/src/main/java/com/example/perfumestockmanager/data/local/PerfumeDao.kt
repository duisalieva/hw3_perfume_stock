package com.example.perfumestockmanager.data.local

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PerfumeDao {

    @Transaction
    @Query("SELECT * FROM perfumes WHERE ownerUid = :ownerUid ORDER BY brand, name")
    fun observePerfumesWithTransactions(ownerUid: String): Flow<List<PerfumeWithTransactions>>

    @Query("SELECT * FROM perfumes WHERE ownerUid = :ownerUid ORDER BY brand, name")
    suspend fun getPerfumesForOwner(ownerUid: String): List<PerfumeEntity>

    @Query("SELECT * FROM perfumes WHERE ownerUid = '' ORDER BY id")
    suspend fun getLegacyPerfumes(): List<PerfumeEntity>

    @Query("SELECT * FROM perfumes WHERE ownerUid = :ownerUid AND remoteId = :remoteId LIMIT 1")
    suspend fun getByRemoteId(ownerUid: String, remoteId: String): PerfumeEntity?

    @Insert
    suspend fun insertPerfume(perfume: PerfumeEntity): Long

    @Update
    suspend fun updatePerfume(perfume: PerfumeEntity)

    @Delete
    suspend fun deletePerfume(perfume: PerfumeEntity)
}
