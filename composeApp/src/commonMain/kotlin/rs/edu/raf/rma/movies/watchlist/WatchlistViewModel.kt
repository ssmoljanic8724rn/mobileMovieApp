package rs.edu.raf.rma.movies.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.movies.repository.MoviesRepository

class WatchlistViewModel(
    private val moviesRepository: MoviesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(WatchlistContract.UiState())
    val state = _state.asStateFlow()

    private fun setState(
        reducer: WatchlistContract.UiState.() -> WatchlistContract.UiState
    ) {
        _state.getAndUpdate(reducer)
    }

    init {
        observeWatchlist()
        loadImageBaseUrl()
        syncWatchlist()
    }

    private fun observeWatchlist() {
        viewModelScope.launch {
            moviesRepository.observeWatchlist().collect { movies ->
                setState {
                    copy(
                        movies = movies,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun syncWatchlist() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }

            val result = withContext(Dispatchers.IO) {
                runCatching {
                    moviesRepository.syncWatchlist()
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

    fun removeFromWatchlist(movie: MovieEntity) {
        viewModelScope.launch {
            runCatching {
                moviesRepository.toggleWatchlist(
                    movieId = movie.imdbId,
                    isWatchlist = false
                )
            }.onFailure { throwable ->
                setState {
                    copy(error = throwable)
                }
            }
        }
    }
}