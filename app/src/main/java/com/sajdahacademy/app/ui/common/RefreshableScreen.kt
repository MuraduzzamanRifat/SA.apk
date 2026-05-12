package com.sajdahacademy.app.ui.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sajdahacademy.app.ui.components.ErrorState
import com.sajdahacademy.app.ui.components.LoadingState

/* The standard chrome every data screen uses, so they all behave
   identically:

   - TopAppBar with the given title. Its windowInsets are ZEROED on
     purpose: the parent nav-shell Scaffold already consumed the system
     insets and handed them down as `contentPadding`, which we apply as
     a Modifier here. If the inner TopAppBar also added the status-bar
     inset we'd get double top/side spacing.
   - PullToRefreshBox — swipe-down re-runs the ViewModel's load().
     Mobile users expect this on anything feed-shaped; without it the
     only way to refresh was the error-state retry button.
   - Loading / Error+retry dispatch on UiState. The Success branch is
     the caller's `content` (with an optional `emptyContent` when the
     data is an empty collection).

   Note on the refresh spinner: LoadableViewModel doesn't distinguish
   "initial load" from "pull refresh", so PullToRefreshBox shows its
   indicator whenever state == Loading. On the very first load the
   centered LoadingState shows underneath; that overlap is brief and
   acceptable. If it bothers us later, split UiState.Loading into
   Loading/Refreshing. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> RefreshableScreen(
    title: String,
    vm: LoadableViewModel<T>,
    contentPadding: PaddingValues,
    emptyCheck: (T) -> Boolean = { false },
    emptyContent: @Composable () -> Unit = {},
    content: @Composable (T) -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.padding(contentPadding),
    ) { inner ->
        Surface(
            Modifier.fillMaxSize().padding(inner),
            color = MaterialTheme.colorScheme.background,
        ) {
            PullToRefreshBox(
                isRefreshing = state is UiState.Loading,
                onRefresh = vm::reload,
                modifier = Modifier.fillMaxSize(),
            ) {
                when (val s = state) {
                    is UiState.Loading -> LoadingState()
                    is UiState.Error -> ErrorState(s.message, onRetry = vm::reload)
                    is UiState.Success ->
                        if (emptyCheck(s.data)) emptyContent() else content(s.data)
                }
            }
        }
    }
}
