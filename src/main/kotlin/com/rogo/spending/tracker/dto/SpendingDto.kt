package com.rogo.spending.tracker.dto

import com.rogo.spending.tracker.entity.Spending
import com.rogo.spending.tracker.util.Constants.JAKARTA_TIMEZONE
import com.rogo.spending.tracker.util.toInstant
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

// Request
data class CreateSpendingRequest(
    @field:Positive(message = "`amount` must be positive")
    val amount: BigDecimal,
    @field:NotBlank(message = "`description` cannot be blank")
    val description: String,
    val categoryId: UUID,
    val sourceId: UUID,
)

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

// Misc
data class GetManySpendingsParam(
    val createdAt: DateRangeFilter, // must not be null to avoid DB dump, at the very least, we must specify time-range
    val categoryId: String? = null,
    val sourceId: String? = null,
    val descriptionKeywords: List<String>? = null,
) {
    data class DateRangeFilter(
        val fromInclusive: LocalDate = LocalDate.now(ZoneId.of(JAKARTA_TIMEZONE)),
        val toExclusive: LocalDate = LocalDate.now(ZoneId.of(JAKARTA_TIMEZONE)).plusDays(1),
    ) {
        val fromInclusiveInstant: Instant get() = fromInclusive.toInstant()
        val toExclusiveInstant: Instant get() = toExclusive.toInstant()
    }

    companion object {
        fun from(
            fromInclusive: LocalDate? = null,
            toExclusive: LocalDate? = null,
            categoryId: String?,
            sourceId: String?,
        ): GetManySpendingsParam =
            GetManySpendingsParam(
                categoryId = categoryId,
                sourceId = sourceId,
                createdAt =
                    if (fromInclusive != null &&
                        toExclusive != null
                    ) {
                        DateRangeFilter(fromInclusive, toExclusive)
                    } else {
                        DateRangeFilter()
                    },
            )
    }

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
