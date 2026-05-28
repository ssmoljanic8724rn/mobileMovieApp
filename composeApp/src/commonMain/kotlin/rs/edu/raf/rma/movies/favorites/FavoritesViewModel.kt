package rs.edu.raf.rma.movies.favorites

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

class FavoritesViewModel(
    private val moviesRepository: MoviesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FavoritesContract.UiState())
    val state = _state.asStateFlow()

    private fun setState(reducer: FavoritesContract.UiState.() -> FavoritesContract.UiState) {
        _state.getAndUpdate(reducer)
    }

    init {
        observeFavorites()
        loadImageBaseUrl()
        syncFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            moviesRepository.observeFavorites().collect { movies ->
                setState {
                    copy(
                        movies = movies,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun syncFavorites() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }

            val result = withContext(Dispatchers.IO) {
                runCatching {
                    moviesRepository.syncFavorites()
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
                setState { copy(imageBaseUrl = imageBaseUrl) }
            }
        }
    }

    fun removeFavorite(movie: MovieEntity) {
        viewModelScope.launch {
            runCatching {
                moviesRepository.toggleFavorite(
                    movieId = movie.imdbId,
                    isFavorite = false
                )
            }.onFailure { throwable ->
                setState { copy(error = throwable) }
            }
        }
    }
}