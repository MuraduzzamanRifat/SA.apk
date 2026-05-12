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
   errors). UiState is covariant so UiState.Loading / UiState.Error
   (parameterised over Nothing) slot into any UiState<T>. */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
}

/* Base ViewModel for a screen that loads one blob of data and exposes
   it as UiState, with retry.

   The loader is a CONSTRUCTOR PARAMETER, not an abstract method,
   deliberately:

   1. `init { reload() }` here would otherwise call an abstract method
      while the subclass is still half-constructed. viewModelScope uses
      Dispatchers.Main.immediate, so `launch { }` runs eagerly when
      already on the main thread (which is when VMs are built) — the
      coroutine body would read the subclass's `repo` field before its
      constructor assigned it → NPE. A `loader` param of THIS class is
      assigned before THIS class's init block, so it's safe to use.

   2. Concrete VMs can then declare a true no-arg constructor
      (`class FooViewModel : LoadableViewModel<...>({ ... })`), which
      is what androidx's default ViewModel factory needs — Kotlin
      doesn't synthesize a public no-arg ctor just because params have
      defaults, so `viewModel<FooViewModel>()` would throw otherwise. */
abstract class LoadableViewModel<T>(
    private val loader: suspend () -> Result<T>,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<T>>(UiState.Loading)
    val state: StateFlow<UiState<T>> = _state.asStateFlow()

    init { reload() }

    fun reload() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = loader().fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "ডেটা লোড করা যায়নি। আবার চেষ্টা করুন।") },
            )
        }
    }
}
