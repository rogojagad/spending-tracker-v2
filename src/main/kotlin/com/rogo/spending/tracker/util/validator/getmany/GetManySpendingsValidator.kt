package com.rogo.spending.tracker.util.validator.getmany

import com.rogo.spending.tracker.dto.GetManySpendingsRequest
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
) : Validator<GetManySpendingsRequest> {
    override fun validate(toValidate: GetManySpendingsRequest): ValidationResult {
        val validationResult = ValidationResult.ok()

        toValidate.categoryId?.let {
            categoryRepository.findByIdOrNull(it)?.apply {
                validationResult.merge(
                    ValidationResult.fail(
                        GetManySpendingsRequest::categoryId.name,
                        Error.CATEGORY_NOT_FOUND.message,
                    ),
                )
            }
        }

        toValidate.sourceId?.let {
            sourceRepository.findByIdOrNull(it)?.apply {
                validationResult.merge(
                    ValidationResult.fail(
                        GetManySpendingsRequest::sourceId.name,
                        Error.SOURCE_NOT_FOUND.message,
                    ),
                )
            }
        }

        if (toValidate.createdAt.fromInclusive.isAfter(toValidate.createdAt.toExclusive)) {
            validationResult.merge(
                ValidationResult.fail(GetManySpendingsRequest::createdAt.name, Error.CREATED_AT_START_DATE_IS_AFTER_END_DATE.message),
            )
        }

        return validationResult
    }
}
