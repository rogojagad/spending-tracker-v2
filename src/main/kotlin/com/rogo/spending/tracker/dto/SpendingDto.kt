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
    val categoryId: String? = null,
    val sourceId: String? = null,
    val descriptionKeywords: List<String>? = null,
    val createdAt: DateRangeFilter,
) {
    data class DateRangeFilter(
        val fromInclusive: LocalDate = LocalDate.now(),
        val toExclusive: LocalDate = LocalDate.now().plusDays(1),
    )

    fun descriptionKeywordsVectorQuery(): String =
        this.descriptionKeywords
            ?.map {
                val split = it.split(" ")
                when (split.size == 1) {
                    true -> it
                    else -> split.joinToString { " <-> " }
                }
            }?.joinToString { " | " } ?: ""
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

data class GetMonthlySummaryResponse(
    val month: LocalDate,
    val summaries: List<AmountForCategory>,
    val total: BigDecimal,
) {
    data class AmountForCategory(
        val amount: BigDecimal,
        val categoryName: String,
    )
}
