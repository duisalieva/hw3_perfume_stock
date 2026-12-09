package com.example.perfumestockmanager.data.local

import androidx.room3.Embedded
import androidx.room3.Relation

data class PerfumeWithTransactions(
    @Embedded
    val perfume: PerfumeEntity,

    @Relation(
        parentColumns = ["id"],
        entityColumns = ["perfumeId"]
    )
    val transactions: List<DecantTransactionEntity>
)
