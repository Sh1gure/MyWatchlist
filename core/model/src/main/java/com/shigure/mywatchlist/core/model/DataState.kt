package com.shigure.mywatchlist.core.model

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data object NotConnected : DataState<Nothing>
    data class Success<T>(val data: T, val isOffline: Boolean = false) : DataState<T>
    data class Error<T>(val message: String, val cachedData: T? = null) : DataState<T>
}
