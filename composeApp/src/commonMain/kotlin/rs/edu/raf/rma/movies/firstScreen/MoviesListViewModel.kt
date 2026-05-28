package rs.edu.raf.rma.movies.firstScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rs.edu.raf.rma.movies.repository.MoviesRepository
import kotlin.runCatching

class MoviesListViewModel(
    private val moviesRepository: MoviesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MoviesListContract.UIState())
    val state = _state.asStateFlow()

    private fun setState(
        reducer: MoviesListContract.UIState.() -> MoviesListContract.UIState
    ) {
        _state.getAndUpdate(reducer)
    }

    init {
        observeMovies()
        refreshMovies(state.value.filters)
        loadGenres()
        loadImageBaseUrl()
    }

    fun onEvent(event: MoviesListContract.FilterEvent) {
        when (event) {
            is MoviesListContract.FilterEvent.OnFiltersChanged -> {
                setState {
                    copy(filters = event.filters)
                }
            }
        }
    }

    fun applyFilters() {
        setState {
            copy(isFilterOpen = false)
        }

        refreshMovies(state.value.filters)
    }

    fun clearFilters() {
        val emptyFilters = MoviesListContract.MoviesFilterUiState()

        setState {
            copy(
                filters = emptyFilters,
                isFilterOpen = false
            )
        }

        refreshMovies(emptyFilters)
    }

    fun toggleFilters() {
        setState {
            copy(isFilterOpen = !isFilterOpen)
        }
    }

    private fun observeMovies() {
        viewModelScope.launch {
            moviesRepository.observeMovies().collect { movies ->
                setState {
                    copy(
                        movies = movies,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun refreshMovies(filters: MoviesListContract.MoviesFilterUiState) {
        viewModelScope.launch {
            setState {
                copy(
                    isLoading = true,
                    error = null
                )
            }

            val result = withContext(Dispatchers.IO) {
                runCatching {
                    moviesRepository.fetchMovies(
                        sortBy = filters.sortBy,
                        query = filters.query,
                        genreId = filters.genreId,
                        minYear = filters.minYear.toIntOrNull(),
                        maxYear = filters.maxYear.toIntOrNull(),
                        minRating = filters.minRating
                    )
                }
            }

            result.onFailure { throwable ->
                setState {
                    copy(
                        isLoading = false,
                        error = throwable
                    )
                }
            }
        }
    }

    private fun loadGenres() {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    moviesRepository.getGenres()
                }
            }

            result.onSuccess { genres ->
                setState {
                    copy(genres = genres)
                }
            }

            result.onFailure { throwable ->
                setState {
                    copy(error = throwable)
                }
            }
        }
    }

    private fun loadImageBaseUrl() {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    moviesRepository.getImageBaseUrl()
                }
            }

            result.onSuccess { imageBaseUrl ->
                setState {
                    copy(imageBaseUrl = imageBaseUrl)
                }
            }

            result.onFailure { throwable ->
                setState {
                    copy(error = throwable)
                }
            }
        }
    }

    fun getActiveFiltersCount(): Int {
        val f = state.value.filters

        var count = 0

        if (f.genreId != null) count++
        if (f.minYear.isNotEmpty()) count++
        if (f.maxYear.isNotEmpty()) count++
        if (f.minRating != null) count++
        if (f.query.isNotEmpty()) count++

        return count
    }
}