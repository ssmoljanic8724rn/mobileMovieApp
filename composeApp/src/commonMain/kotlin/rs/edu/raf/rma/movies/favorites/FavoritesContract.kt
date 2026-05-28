package rs.edu.raf.rma.movies.favorites

import rs.edu.raf.rma.database.entity.MovieEntity

interface FavoritesContract {

    data class UiState(
        val movies: List<MovieEntity> = emptyList(),
        val isLoading: Boolean = true,
        val error: Throwable? = null,
        val imageBaseUrl: String = ""
    )

}