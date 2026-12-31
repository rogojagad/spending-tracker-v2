package com.rogo.spending.tracker.util.validator

data class ValidationResult(
    val errors: List<Error>,
) {
    data class Error(
        val field: String,
        val message: String,
        val value: Any,
        val index: Int?,
    )

    fun merge(other: ValidationResult): ValidationResult = ValidationResult(other.errors + this.errors)

    fun isFailed(): Boolean = errors.isNotEmpty()

    companion object {
        fun ok() = ValidationResult(emptyList())

        fun fail(
            field: String,
            message: String,
            value: Any,
            index: Int? = null,
        ) = ValidationResult(listOf(Error(field, message, value, index)))
    }
}
