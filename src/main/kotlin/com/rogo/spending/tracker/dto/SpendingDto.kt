package com.rogo.spending.tracker.dto

import com.rogo.spending.tracker.entity.Spending
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

// Request
data class CreateSpendingRequest(
    val amount: BigDecimal,
    val description: String,
    val categoryId: String,
    val sourceId: String,
)

data class GetManySpendingsRequest(
    val categoryId: String,
    val sourceId: String,
    val descriptionKeywords: List<String>,
    val createdAt: DateRangeFilter,
) {
    data class DateRangeFilter(
        val fromInclusive: LocalDate,
        val toExclusive: LocalDate,
    )
}

// Response
data class SpendingResponse(
    val id: String,
    val amount: BigDecimal,
    val description: String,
    val categoryId: String,
    val sourceId: String,
    val createdAt: Instant,
) {
    companion object {
        fun fromSpending(spending: Spending): SpendingResponse =
            SpendingResponse(
                id = spending.id.toString(),
                amount = spending.amount,
                description = spending.description,
                categoryId = spending.category.id.toString(),
                sourceId = spending.source.id.toString(),
                createdAt = spending.createdAt!!,
            )
    }
}
