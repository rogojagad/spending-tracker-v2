package com.rogo.spending.tracker.util.validator.bulkcreate

import com.rogo.spending.tracker.dto.CreateSpendingRequest
import com.rogo.spending.tracker.entity.CategoryRepository
import com.rogo.spending.tracker.entity.SourceRepository
import com.rogo.spending.tracker.util.validator.ValidationResult
import com.rogo.spending.tracker.util.validator.Validator
import org.springframework.stereotype.Component

@Component
class BulkCreateSpendingValidator(
    private val categoryRepository: CategoryRepository,
    private val sourceRepository: SourceRepository,
) : Validator<List<CreateSpendingRequest>> {
    private val validators = listOf(CategoryValidator(categoryRepository), SourceValidator(sourceRepository))

    // not optimized due to N database call for each source and category, where N is number of records
    // but bulk add is at most 10 records per addition, preferring simplicity to performance for now
    override fun validate(toValidate: List<CreateSpendingRequest>): ValidationResult =
        toValidate.foldIndexed(ValidationResult.ok()) { idx, acc, request ->
            acc.merge(
                validators.fold(ValidationResult.ok()) { acc, validator ->
                    acc.merge(validator.validate(request, idx))
                },
            )
        }
}
