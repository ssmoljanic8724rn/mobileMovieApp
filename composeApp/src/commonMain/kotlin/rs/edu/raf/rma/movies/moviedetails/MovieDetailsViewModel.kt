package rs.edu.raf.rma.movies.moviedetails

import androidx.lifecycle.SavedStateHandle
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

class MovieDetailsViewModel(
    private val moviesRepository: MoviesRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(MovieDetailsContract.UiState())
    val state = _state.asStateFlow()

    private val movieId: String = savedStateHandle.get<String>("movieId") ?: ""

    private fun setState(
        reducer: MovieDetailsContract.UiState.() -> MovieDetailsContract.UiState
    ) {
        _state.getAndUpdate(reducer)
    }

    init {
        if (movieId.isBlank()) {
            setState {
                copy(
                    isLoading = false,
                    error = IllegalArgumentException("Movie id is missing")
                )
            }
        } else {
            observeMovieDetails()
            refreshMovieDetails()
            loadImageBaseUrl()
            loadOptionalData()
        }
    }

    private fun observeMovieDetails() {
        viewModelScope.launch {
            moviesRepository.observeMovieDetails(movieId).collect { movie ->
                setState {
                    copy(
                        details = movie,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun refreshMovieDetails() {
        viewModelScope.launch {
            setState {
                copy(
                    isLoading = true,
                    error = null
                )
            }

            val result = withContext(Dispatchers.IO) {
                runCatching {
                    moviesRepository.fetchMovieDetails(movieId)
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

    private fun loadOptionalData() {
        viewModelScope.launch {
            val imagesResult = withContext(Dispatchers.IO) {
                runCatching {
                    moviesRepository.getImages(movieId)
                }
            }

            imagesResult.onSuccess { images ->
                setState {
                    copy(images = images)
                }
            }

            val videosResult = withContext(Dispatchers.IO) {
                runCatching {
                    moviesRepository.getVideos(movieId)
                }
            }

            videosResult.onSuccess { videos ->
                setState {
                    copy(videos = videos)
                }
            }

            val castResult = withContext(Dispatchers.IO) {
                runCatching {
                    moviesRepository.getCast(movieId)
                }
            }

            castResult.onSuccess { cast ->
                setState {
                    copy(cast = cast)
                }
            }
        }
    }

    fun toggleFavorite() {
        val currentMovie = state.value.details?.movie ?: return
        val newValue = !currentMovie.isFavorite

        viewModelScope.launch {
            runCatching {
                moviesRepository.toggleFavorite(
                    movieId = currentMovie.imdbId,
                    isFavorite = newValue
                )
            }.onFailure { throwable ->
                setState {
                    copy(error = throwable)
                }
            }
        }
    }

    fun toggleWatchlist() {
        val currentMovie = state.value.details?.movie ?: return
        val newValue = !currentMovie.isWatchlist

        viewModelScope.launch {
            runCatching {
                moviesRepository.toggleWatchlist(
                    movieId = currentMovie.imdbId,
                    isWatchlist = newValue
                )
            }.onFailure { throwable ->
                setState {
                    copy(error = throwable)
                }
            }
        }
    }
}