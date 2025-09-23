package com.example.yamasofttask.common.ui

sealed class AppError(override val message: String? = null):Throwable() {
    data class NetworkError(override val message: String? = null) : AppError(message)
    data class DatabaseError(override val message: String? = null) : AppError(message)
    data class UnknownError(override val message: String? = null) : AppError(message)
}
