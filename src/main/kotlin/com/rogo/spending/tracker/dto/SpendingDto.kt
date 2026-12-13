package com.rogo.spending.tracker.dto

import com.rogo.spending.tracker.entity.Spending
import java.math.BigDecimal
import java.time.Instant

data class CreateSpendingRequest(
    val amount: BigDecimal,
    val description: String,
    val categoryId: String,
    val sourceId: String,
)

data class CreateSpendingResponse(
    val id: String,
    val amount: BigDecimal,
    val description: String,
    val categoryId: String,
    val sourceId: String,
    val createdAt: Instant,
) {
    companion object {
        fun fromSpending(spending: Spending): CreateSpendingResponse =
            CreateSpendingResponse(
                id = spending.id.toString(),
                amount = spending.amount,
                description = spending.description,
                categoryId = spending.category.id.toString(),
                sourceId = spending.source.id.toString(),
                createdAt = spending.createdAt!!,
            )
    }
}
