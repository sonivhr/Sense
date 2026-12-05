package com.sense.feature.search.impl.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sense.feature.search.impl.repository.Feature
import com.sense.feature.search.impl.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.concurrent.CancellationException
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: SearchRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val searchQuery = MutableStateFlow("")

    init {
        viewModelScope.launch {
            searchQuery
                .debounce(300.milliseconds)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    flow {
                        val trimmed = query.trim().lowercase()
                        if (trimmed.isBlank()) {
                            emit(emptyList<Feature>() to null)
                        } else {
                            _uiState.update { it.copy(isLoading = true) }
                            try {
                                val results = repository.search(trimmed)
                                emit(results to null)
                            } catch (error: CancellationException) {
                                throw error
                            } catch (error: Exception) {
                                emit(emptyList<Feature>() to (error.message ?: "Search failed"))
                            }
                        }
                    }
                }
                .collect { (results, errorMessage) ->
                    _uiState.update {
                        it.copy(
                            results = results,
                            isLoading = false,
                            errorMessage = errorMessage ?: ""
                        )
                    }
                }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        searchQuery.value = query
    }
}
