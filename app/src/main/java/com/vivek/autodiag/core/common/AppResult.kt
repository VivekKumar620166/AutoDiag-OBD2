package com.vivek.autodiag.core.common

sealed interface AppError {
    data class BluetoothUnavailable(val reason: String) : AppError
    data class FrameDecodeFailed(val rawFrame: String) : AppError
    data class Storage(val detail: String) : AppError
}

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}
