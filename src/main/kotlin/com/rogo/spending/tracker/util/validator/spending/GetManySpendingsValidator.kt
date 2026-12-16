package com.rogo.spending.tracker.util.validator.spending

import com.rogo.spending.tracker.dto.GetManySpendingsRequest
import com.rogo.spending.tracker.entity.CategoryRepository
import com.rogo.spending.tracker.entity.SourceRepository
import com.rogo.spending.tracker.exception.Error
import com.rogo.spending.tracker.exception.SpendingTrackerException
import com.rogo.spending.tracker.util.validator.ValidationResult
import com.rogo.spending.tracker.util.validator.Validator
import org.springframework.stereotype.Component

@Component
class GetManySpendingsValidator(
    private val categoryRepository: CategoryRepository,
    private val sourceRepository: SourceRepository,
) : Validator<GetManySpendingsRequest> {
    override fun validate(toValidate: GetManySpendingsRequest): ValidationResult {
        categoryRepository.findById(toValidate.categoryId).orElseThrow { SpendingTrackerException(Error.CATEGORY_NOT_FOUND) }
        sourceRepository.findById(toValidate.sourceId).orElseThrow { SpendingTrackerException(Error.SOURCE_NOT_FOUND) }

        if (toValidate.createdAt.fromInclusive.isAfter(toValidate.createdAt.toExclusive)) {
            throw SpendingTrackerException(
                Error.CREATED_AT_START_DATE_IS_AFTER_END_DATE,
            )
        }

        return ValidationResult.ok()
    }
}
