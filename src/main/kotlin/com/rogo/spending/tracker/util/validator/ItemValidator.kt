package com.rogo.spending.tracker.util.validator

import com.rogo.spending.tracker.dto.CreateSpendingRequest
import com.rogo.spending.tracker.entity.CategoryRepository
import com.rogo.spending.tracker.entity.SourceRepository

class CategoryValidator(
    private val categoryRepository: CategoryRepository,
) : ItemValidator {
    override fun getFieldToValidate(): String = CreateSpendingRequest::categoryId.name

    override fun validate(
        item: CreateSpendingRequest,
        idx: Int,
    ): ValidationResult =
        when (categoryRepository.findById(item.categoryId).isEmpty) {
            true -> ValidationResult.fail(idx, getFieldToValidate(), "${item.categoryId} does not exist")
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
        when (sourceRepository.findById(item.sourceId).isEmpty) {
            true -> ValidationResult.fail(idx, getFieldToValidate(), "${item.sourceId} does not exist")
            else -> ValidationResult.ok()
        }
}
