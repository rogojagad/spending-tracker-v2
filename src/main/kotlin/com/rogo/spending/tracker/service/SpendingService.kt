package com.rogo.spending.tracker.service

import com.rogo.spending.tracker.dto.CreateSpendingRequest
import com.rogo.spending.tracker.entity.CategoryRepository
import com.rogo.spending.tracker.entity.SourceRepository
import com.rogo.spending.tracker.entity.Spending
import com.rogo.spending.tracker.entity.SpendingRepository
import com.rogo.spending.tracker.exception.Error
import com.rogo.spending.tracker.exception.SpendingTrackerException
import com.rogo.spending.tracker.util.validator.spending.BulkCreateSpendingValidator
import org.springframework.stereotype.Service

@Service
class SpendingService(
    private val spendingRepository: SpendingRepository,
    private val spendingBulkValidator: BulkCreateSpendingValidator,
    private val sourceRepository: SourceRepository,
    private val categoryRepository: CategoryRepository,
) {
    fun createMany(createSpendingRequests: List<CreateSpendingRequest>): List<Spending> {
        val result = spendingBulkValidator.validate(createSpendingRequests)
        if (!result.isOK()) throw SpendingTrackerException(Error.INVALID_CATEGORY_OR_SOURCE_ID)

        return spendingRepository.saveAll(
            createSpendingRequests.map {
                val source = sourceRepository.findById(it.sourceId).orElseThrow { throw SpendingTrackerException(Error.SOURCE_NOT_FOUND) }
                val category =
                    categoryRepository
                        .findById(
                            it.categoryId,
                        ).orElseThrow { throw SpendingTrackerException(Error.CATEGORY_NOT_FOUND) }

                Spending.from(it, category, source)
            },
        )
    }
}
