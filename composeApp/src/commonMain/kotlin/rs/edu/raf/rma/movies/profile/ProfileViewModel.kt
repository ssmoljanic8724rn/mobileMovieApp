package rs.edu.raf.rma.movies.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rs.edu.raf.rma.core.auth.repository.AuthRepository
import rs.edu.raf.rma.movies.repository.MoviesRepository
import rs.edu.raf.rma.quiz.repository.QuizRepository

class ProfileViewModel(
    private val profileApi: ProfileApi,
    private val authRepository: AuthRepository,
    private val moviesRepository: MoviesRepository,
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileContract.UiState())
    val state = _state.asStateFlow()

    private fun setState(
        reducer: ProfileContract.UiState.() -> ProfileContract.UiState
    ) {
        _state.getAndUpdate(reducer)
    }

    init {
        observeCounts()
        observeQuizStats()
        loadProfile()
    }

    private fun observeCounts() {
        viewModelScope.launch {
            moviesRepository.observeFavorites().collect { favorites ->
                setState {
                    copy(favoriteCount = favorites.size)
                }
            }
        }

        viewModelScope.launch {
            moviesRepository.observeWatchlist().collect { watchlist ->
                setState {
                    copy(watchlistCount = watchlist.size)
                }
            }
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            setState {
                copy(
                    isLoading = true,
                    error = null
                )
            }

            val result = withContext(Dispatchers.IO) {
                runCatching {
                    profileApi.getMe()
                }
            }

            result.onSuccess { user ->
                setState {
                    copy(
                        user = user,
                        isLoading = false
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

    private fun observeQuizStats() {
        viewModelScope.launch {
            quizRepository.observeStats().collect { stats ->
                setState {
                    copy(
                        bestQuizScore = stats?.bestScore ?: 0.0,
                        playedQuizzes = stats?.playedCount ?: 0
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            moviesRepository.clearUserMovieData()
            authRepository.logout()
        }
    }
}