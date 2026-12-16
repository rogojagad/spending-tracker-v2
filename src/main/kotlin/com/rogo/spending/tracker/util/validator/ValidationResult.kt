package com.rogo.spending.tracker.util.validator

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
