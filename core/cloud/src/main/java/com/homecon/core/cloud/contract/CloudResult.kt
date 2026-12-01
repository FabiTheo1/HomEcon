package com.homecon.core.cloud.contract

sealed interface CloudResult<out T> {
    data class Success<T>(val data: T) : CloudResult<T>
    data class Error(
        val message: String,
        val isConflict: Boolean = false,
    ) : CloudResult<Nothing>
}
