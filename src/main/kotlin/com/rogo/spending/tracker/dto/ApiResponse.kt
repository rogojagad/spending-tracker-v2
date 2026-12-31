package com.rogo.spending.tracker.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.rogo.spending.tracker.exception.Error

@JsonInclude(JsonInclude.Include.NON_EMPTY)
data class InvalidPayloadApiErrorResponse(
    val code: String,
    val message: String,
    val errors: List<InvalidPayloadDetail>? = null,
) {
    data class InvalidPayloadDetail(
        val path: String,
        val message: String,
    )

    companion object {
        fun from(
            error: Error,
            detail: List<InvalidPayloadDetail>,
        ): InvalidPayloadApiErrorResponse =
            InvalidPayloadApiErrorResponse(
                code = error.code,
                message = error.message,
                errors = detail,
            )
    }
}

data class ApiErrorResponse(
    val code: String,
    val message: String,
    val errors: Any? = null,
) {
    companion object {
        fun from(error: Error): ApiErrorResponse = ApiErrorResponse(code = error.code, message = error.message)
    }
}
