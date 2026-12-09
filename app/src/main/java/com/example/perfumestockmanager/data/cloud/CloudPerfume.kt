package com.example.perfumestockmanager.data.cloud

data class CloudPerfume(
    val remoteId: String = "",
    val brand: String = "",
    val name: String = "",
    val concentration: String? = null,
    val volumeMl: Int = 0,
    val remainingMl: Int = 0,
    val fragranceFamily: String? = null,
    val topNotes: String? = null,
    val heartNotes: String? = null,
    val baseNotes: String? = null,
    val status: String = "wishlist",
    val updatedAt: Long = 0L
)
