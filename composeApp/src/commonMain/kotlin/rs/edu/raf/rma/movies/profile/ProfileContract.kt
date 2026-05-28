package rs.edu.raf.rma.movies.profile

import rs.edu.raf.rma.core.auth.model.AuthUserApiModel

interface ProfileContract {
    data class UiState(
        val user: AuthUserApiModel? = null,
        val favoriteCount: Int = 0,
        val watchlistCount: Int = 0,
        val isLoading: Boolean = true,
        val error: Throwable? = null,
        val bestQuizScore: Double = 0.0,
        val playedQuizzes: Int = 0
    )
}