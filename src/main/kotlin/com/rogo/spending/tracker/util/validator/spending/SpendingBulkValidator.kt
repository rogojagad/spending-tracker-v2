package com.rogo.spending.tracker.util.validator.spending

import com.rogo.spending.tracker.dto.CreateSpendingRequest
import com.rogo.spending.tracker.entity.CategoryRepository
import com.rogo.spending.tracker.entity.SourceRepository
import org.springframework.stereotype.Component

interface ItemValidator {
    fun getFieldToValidate(): String

    fun validate(
        item: CreateSpendingRequest,
        idx: Int,
    ): ValidationResult
}

data class ValidationResult(
    val errors: List<Error>,
) {
    data class Error(
        val index: Int,
        val field: String,
        val message: String,
    )

    fun merge(other: ValidationResult): ValidationResult = ValidationResult(other.errors + this.errors)

    fun isOK(): Boolean = errors.isEmpty()

    companion object {
        fun ok() = ValidationResult(emptyList())

        fun fail(
            index: Int,
            field: String,
            message: String,
        ) = ValidationResult(listOf(Error(index, field, message)))
    }
}

@Component
class SpendingBulkValidator(
    private val categoryRepository: CategoryRepository,
    private val sourceRepository: SourceRepository,
) {
    private val validators = listOf(CategoryValidator(categoryRepository), SourceValidator(sourceRepository))

    fun validate(spendingRequests: List<CreateSpendingRequest>): ValidationResult =
        spendingRequests.foldIndexed(ValidationResult.ok()) { idx, acc, request ->
            acc.merge(
                validators.fold(ValidationResult.ok()) { acc, validator ->
                    acc.merge(validator.validate(request, idx))
                },
            )
        }
}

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
