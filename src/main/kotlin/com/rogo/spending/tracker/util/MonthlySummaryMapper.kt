package com.rogo.spending.tracker.util

import com.rogo.spending.tracker.dto.GetMonthlySummaryResponse
import com.rogo.spending.tracker.entity.GetMonthlySummaryProjection
import java.math.BigDecimal

object MonthlySummaryMapper {
    fun mapToGetSummaryResponse(summary: List<GetMonthlySummaryProjection>): List<GetMonthlySummaryResponse> =
        summary.groupBy { it.month }.map { (month, summary) ->
            val totalAmount =
                summary.fold(BigDecimal.ZERO) { acc, item ->
                    acc.plus(item.amount)
                }
            GetMonthlySummaryResponse(
                month = month,
                total = totalAmount,
                summaries = summary.map { GetMonthlySummaryResponse.AmountForCategory(it.amount, it.categoryName) },
            )
        }
}
