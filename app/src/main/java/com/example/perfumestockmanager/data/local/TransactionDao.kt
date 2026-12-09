package com.example.perfumestockmanager.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query(
        """
        SELECT *
        FROM decant_transactions
        WHERE ownerUid = :ownerUid
        ORDER BY createdAt DESC
        """
    )
    fun observeAllTransactions(ownerUid: String): Flow<List<DecantTransactionEntity>>

    @Query("UPDATE decant_transactions SET ownerUid = :ownerUid WHERE ownerUid = ''")
    suspend fun claimLegacyTransactions(ownerUid: String)

    @Insert
    suspend fun insertTransaction(transaction: DecantTransactionEntity)
}
