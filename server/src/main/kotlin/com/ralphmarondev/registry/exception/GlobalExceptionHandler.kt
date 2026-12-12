package com.ralphmarondev.registry.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

data class ApiErrorResponse(
    val status: Int,
    val error: String,
    val message: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(InvalidCredentialsException::class)
    fun handleInvalidCredentials(ex: InvalidCredentialsException): ResponseEntity<ApiErrorResponse> {
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.message ?: "Invalid credentials.")
    }

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFound(ex: ResourceNotFoundException): ResponseEntity<ApiErrorResponse> {
        return buildResponse(HttpStatus.NOT_FOUND, ex.message ?: "Resource not found.")
    }

    @ExceptionHandler(ResourceAlreadyExistsException::class)
    fun handleResourceAlreadyExists(ex: ResourceAlreadyExistsException): ResponseEntity<ApiErrorResponse> {
        return buildResponse(HttpStatus.CONFLICT, ex.message ?: "Resource already exists.")
    }

    @ExceptionHandler(PasswordEncodingException::class)
    fun handlePasswordEncoding(ex: PasswordEncodingException): ResponseEntity<ApiErrorResponse> {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.message ?: "Password encoding failed.")
    }

    private fun buildResponse(status: HttpStatus, message: String): ResponseEntity<ApiErrorResponse> {
        val body = ApiErrorResponse(
            status = status.value(),
            error = status.reasonPhrase,
            message = message
        )
        return ResponseEntity.status(status).body(body)
    }
}