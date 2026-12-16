package com.rogo.spending.tracker.util.validator

import com.rogo.spending.tracker.dto.CreateSpendingRequest

interface ItemValidator {
    fun getFieldToValidate(): String

    fun validate(
        item: CreateSpendingRequest,
        idx: Int,
    ): ValidationResult
}

interface Validator<T> {
    fun validate(toValidate: T): ValidationResult
}
