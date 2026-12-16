package com.rogo.spending.tracker.util.validator.spending

import com.rogo.spending.tracker.dto.CreateSpendingRequest
import com.rogo.spending.tracker.entity.CategoryRepository
import com.rogo.spending.tracker.entity.SourceRepository
import com.rogo.spending.tracker.util.validator.CategoryValidator
import com.rogo.spending.tracker.util.validator.SourceValidator
import com.rogo.spending.tracker.util.validator.ValidationResult
import com.rogo.spending.tracker.util.validator.Validator
import org.springframework.stereotype.Component

@Component
class BulkCreateSpendingValidator(
    private val categoryRepository: CategoryRepository,
    private val sourceRepository: SourceRepository,
) : Validator<List<CreateSpendingRequest>> {
    private val validators = listOf(CategoryValidator(categoryRepository), SourceValidator(sourceRepository))

    override fun validate(toValidate: List<CreateSpendingRequest>): ValidationResult =
        toValidate.foldIndexed(ValidationResult.ok()) { idx, acc, request ->
            acc.merge(
                validators.fold(ValidationResult.ok()) { acc, validator ->
                    acc.merge(validator.validate(request, idx))
                },
            )
        }
}
