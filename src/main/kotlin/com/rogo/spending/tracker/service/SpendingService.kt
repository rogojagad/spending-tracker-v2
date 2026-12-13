package com.rogo.spending.tracker.service

import com.rogo.spending.tracker.dto.CreateSpendingRequest
import com.rogo.spending.tracker.entity.CategoryRepository
import com.rogo.spending.tracker.entity.Spending
import com.rogo.spending.tracker.entity.SpendingRepository
import com.rogo.spending.tracker.util.validator.spending.SpendingBulkValidator
import com.rogo.spending.tracker.util.validator.spending.ValidationResult
import org.springframework.stereotype.Service

@Service
class SpendingService(
    private val categoryRepository: CategoryRepository,
    private val sourceRepository: CategoryRepository,
    private val spendingRepository: SpendingRepository,
    private val spendingBulkValidator: SpendingBulkValidator
) {
    fun createMany(spendings: List<CreateSpendingRequest>): List<Spending> {
        val result = spendingBulkValidator.validate(spendings)
        if (!result.isOK()) return emptyList() // TODO: throw standardized error
    }
}
