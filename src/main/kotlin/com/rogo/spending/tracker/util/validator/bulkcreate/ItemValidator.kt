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
        when (categoryRepository.findById(item.categoryId.toString()).isEmpty) {
            true -> ValidationResult.fail(getFieldToValidate(), Error.CATEGORY_NOT_FOUND.message, idx)
            else -> ValidationResult.ok()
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
        when (sourceRepository.findById(item.sourceId.toString()).isEmpty) {
            true -> ValidationResult.fail(getFieldToValidate(), Error.SOURCE_NOT_FOUND.message, idx)
            else -> ValidationResult.ok()
        }
}
