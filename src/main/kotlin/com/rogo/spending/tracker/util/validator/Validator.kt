package com.rogo.spending.tracker.util.validator

interface Validator<T> {
    fun validate(toValidate: T): ValidationResult
}
