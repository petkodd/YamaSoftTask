package com.example.yamasofttask.common.ui

sealed class ErrorType {
    object Network : ErrorType()
    object Database : ErrorType()
    object Unknown : ErrorType()
}
