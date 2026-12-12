package com.example.data.remote

import androidx.annotation.Keep
import com.example.data.model.SimplePurchase
import com.example.data.model.SimpleSale
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class BmSaleDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: String = "",
    val amount: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain() = SimpleSale(
        id = id.ifBlank { date },
        userId = userId,
        date = date.ifBlank { id },
        amount = amount,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Keep
@IgnoreExtraProperties
data class BmPurchaseDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: String = "",
    val amount: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain() = SimplePurchase(
        id = id.ifBlank { date },
        userId = userId,
        date = date.ifBlank { id },
        amount = amount,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
