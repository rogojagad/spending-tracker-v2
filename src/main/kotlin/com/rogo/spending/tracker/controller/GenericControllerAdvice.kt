package com.rogo.spending.tracker.controller

import com.rogo.spending.tracker.dto.ApiErrorResponse
import com.rogo.spending.tracker.dto.InvalidPayloadApiErrorResponse
import com.rogo.spending.tracker.exception.Error
import com.rogo.spending.tracker.exception.SpendingTrackerException
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.method.ParameterErrors
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.HandlerMethodValidationException
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@RestControllerAdvice
class GenericControllerAdvice {
    private val logger = KotlinLogging.logger {}

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HandlerMethodValidationException::class)
    fun handleTypeMismatch(e: HandlerMethodValidationException): ResponseEntity<InvalidPayloadApiErrorResponse> {
        val detail =
            e.parameterValidationResults.flatMapIndexed { index, result ->
                when (result) {
                    // field in one of the item is invalid
                    is ParameterErrors -> {
                        result.fieldErrors.map {
                            InvalidPayloadApiErrorResponse.InvalidPayloadDetail(
                                "$index.${it.field}",
                                it.defaultMessage!!,
                            )
                        }
                    }

                    // the param itself is invalid, eg. empty list
                    else ->
                        result.resolvableErrors.map {
                            InvalidPayloadApiErrorResponse.InvalidPayloadDetail(
                                "${result.methodParameter.parameterName}",
                                it.defaultMessage!!,
                            )
                        }
                }
            }

        return ResponseEntity.badRequest().body(InvalidPayloadApiErrorResponse.from(Error.INVALID_PAYLOAD, detail))
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(e: MethodArgumentTypeMismatchException): ResponseEntity<ApiErrorResponse> =
        ResponseEntity
            .badRequest()
            .body(ApiErrorResponse.from(Error.INVALID_PAYLOAD))
            .also {
                logger.warn { e }
            }

    @ExceptionHandler(SpendingTrackerException::class)
    fun handleBusinessException(e: SpendingTrackerException): ResponseEntity<ApiErrorResponse> =
        ResponseEntity(
            ApiErrorResponse(e.error.code, e.error.message, e.details),
            e.error.httpStatus,
        ).also { logger.warn { e } }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception::class)
    fun fallback(ex: Exception): ResponseEntity<ApiErrorResponse> =
        ResponseEntity.internalServerError().body(ApiErrorResponse.from(Error.INTERNAL_ERROR)).also { logger.error { ex } }
}
