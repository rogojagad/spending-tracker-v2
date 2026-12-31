package com.rogo.spending.tracker.exception

import org.springframework.http.HttpStatus

class SpendingTrackerException(
    val error: Error,
    message: String? = null,
    val details: Any? = null,
    cause: Throwable? = null,
) : RuntimeException("${error.code} - ${message ?: error.message}", cause)

enum class Error(
    val code: String,
    val httpStatus: HttpStatus,
    val message: String,
) {
    // Client error
    INVALID_PAYLOAD("STEC0001", HttpStatus.BAD_REQUEST, "Invalid payload"),
    INVALID_CREATE_SPENDING_INPUT("STEC0002", HttpStatus.BAD_REQUEST, "Invalid create spending input"),
    CATEGORY_NOT_FOUND("STEC0003", HttpStatus.NOT_FOUND, "Category not found"),
    SOURCE_NOT_FOUND("STEC0004", HttpStatus.NOT_FOUND, "Source not found"),
    CREATED_AT_START_DATE_IS_AFTER_END_DATE("STEC0005", HttpStatus.BAD_REQUEST, "Created at start date is after end date"),
    INVALID_GET_SPENDING_PARAMS("STEC0006", HttpStatus.BAD_REQUEST, "Invalid get spending params"),

    // System Error
    INTERNAL_ERROR("STES0001", HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error"),
    UNCONFIGURED_PAYDAY("STES0002", HttpStatus.INTERNAL_SERVER_ERROR, "Payday configuration is not yet configured"),
    ;

    fun isClientError() = this.code.startsWith("STEC")
}
