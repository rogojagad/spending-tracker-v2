package com.rogo.spending.tracker.util.validator.getmany

import com.rogo.spending.tracker.dto.GetManySpendingsParam
import com.rogo.spending.tracker.entity.CategoryRepository
import com.rogo.spending.tracker.entity.SourceRepository
import com.rogo.spending.tracker.exception.Error
import com.rogo.spending.tracker.util.validator.ValidationResult
import com.rogo.spending.tracker.util.validator.Validator
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component

@Component
class GetManySpendingsValidator(
    private val categoryRepository: CategoryRepository,
    private val sourceRepository: SourceRepository,
) : Validator<GetManySpendingsParam> {
    override fun validate(toValidate: GetManySpendingsParam): ValidationResult {
        val validationResult = ValidationResult.ok()

        toValidate.categoryId?.let {
            categoryRepository.findByIdOrNull(it)?.apply {
                validationResult.merge(
                    ValidationResult.fail(
                        GetManySpendingsParam::categoryId.name,
                        Error.CATEGORY_NOT_FOUND.message,
                        it,
                    ),
                )
            }
        }

        toValidate.sourceId?.let {
            sourceRepository.findByIdOrNull(it)?.apply {
                validationResult.merge(
                    ValidationResult.fail(
                        GetManySpendingsParam::sourceId.name,
                        Error.SOURCE_NOT_FOUND.message,
                        it,
                    ),
                )
            }
        }

        if (toValidate.createdAt.fromInclusive.isAfter(toValidate.createdAt.toExclusive)) {
            validationResult.merge(
                ValidationResult.fail(
                    GetManySpendingsParam::createdAt.name,
                    Error.CREATED_AT_START_DATE_IS_AFTER_END_DATE.message,
                    toValidate.createdAt.fromInclusive,
                ),
            )
        }

        return validationResult
    }
}
