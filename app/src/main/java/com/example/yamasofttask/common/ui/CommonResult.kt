package com.example.yamasofttask.common.ui

sealed class CommonResult<out T> {
    data class Success<T>(val data: T) : CommonResult<T>()
    data class Error(val error: AppError) : CommonResult<Nothing>()
    object Loading : CommonResult<Nothing>()
}
