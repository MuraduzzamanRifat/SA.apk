package com.sajdahacademy.app.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/* Tiny load-state primitive every screen ViewModel reuses, so the
   "loading / error / data" handling looks identical screen-to-screen.
   Errors carry a Bengali message (the repos already translate Supabase
   errors). */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
}

/* Base ViewModel for a screen that loads one blob of data from a
   suspend `Result<T>` source and exposes it as UiState, with retry. */
abstract class LoadableViewModel<T> : ViewModel() {
    private val _state = MutableStateFlow<UiState<T>>(UiState.Loading)
    val state: StateFlow<UiState<T>> = _state.asStateFlow()

    /** Subclass implements the actual fetch. */
    protected abstract suspend fun load(): Result<T>

    init { reload() }

    fun reload() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = load().fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "ডেটা লোড করা যায়নি। আবার চেষ্টা করুন।") },
            )
        }
    }
}
