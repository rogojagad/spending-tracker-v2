package com.rogo.spending.tracker.exception

class SpendingTrackerException(
    error: Error,
    message: String? = null,
) : RuntimeException("${error.code} - ${message ?: error.message}")

enum class Error(
    val code: String,
    val message: String,
) {
    // Client error
    INVALID_PAYLOAD("STEC0001", "Invalid payload"),
    INVALID_CATEGORY_OR_SOURCE_ID("STEC0002", "Invalid category or source id"),
    CATEGORY_NOT_FOUND("STEC0003", "Invalid category id"),
    SOURCE_NOT_FOUND("STEC0004", "Invalid source id"),
    CREATED_AT_START_DATE_IS_AFTER_END_DATE("STEC0005", "Created at start date is after end date"),

    // System Error
    INTERNAL_ERROR("STES0001", "Internal server error"),
}
