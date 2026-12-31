package com.rogo.spending.tracker.util.validator.bulkcreate

import com.rogo.spending.tracker.dto.CreateSpendingRequest
import com.rogo.spending.tracker.entity.CategoryRepository
import com.rogo.spending.tracker.entity.SourceRepository
import com.rogo.spending.tracker.exception.Error
import com.rogo.spending.tracker.util.validator.ValidationResult

interface ItemValidator {
    fun getFieldToValidate(): String

    fun validate(
        item: CreateSpendingRequest,
        idx: Int,
    ): ValidationResult
}

class CategoryValidator(
    private val categoryRepository: CategoryRepository,
) : ItemValidator {
    override fun getFieldToValidate(): String = CreateSpendingRequest::categoryId.name

    override fun validate(
        item: CreateSpendingRequest,
        idx: Int,
    ): ValidationResult =
        when (categoryRepository.existsById(item.categoryId)) {
            false -> ValidationResult.fail(getFieldToValidate(), Error.CATEGORY_NOT_FOUND.message, item.categoryId, idx)
            true -> ValidationResult.ok()
        }
}

class SourceValidator(
    private val sourceRepository: SourceRepository,
) : ItemValidator {
    override fun getFieldToValidate(): String = CreateSpendingRequest::sourceId.name

    override fun validate(
        item: CreateSpendingRequest,
        idx: Int,
    ): ValidationResult =
        when (sourceRepository.existsById(item.sourceId)) {
            false -> ValidationResult.fail(getFieldToValidate(), Error.SOURCE_NOT_FOUND.message, item.sourceId, idx)
            true -> ValidationResult.ok()
        }
}
