package rs.edu.raf.rma.movies.firstScreen

import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.networking.model.GenreApiModel
import rs.edu.raf.rma.networking.model.MovieListItemApiModel

interface MoviesListContract {

    data class UIState(
        val movies: List<MovieEntity> = emptyList(),
        val isLoading: Boolean = true,
        val imageBaseUrl: String = "",
        val error: Throwable? = null,
        val filters: MoviesListContract.MoviesFilterUiState = MoviesFilterUiState(),
        val genres: List<GenreApiModel> = emptyList(),
        val isFilterOpen: Boolean = false
    )

    data class MoviesFilterUiState(
        val sortBy: String? = "rating",
        val query: String = "",
        val genreId: Int? = null,
        val maxYear: String = "",
        val minYear: String = "",
        val minRating: Float? = null,
    )

    sealed class FilterEvent{
        data class OnFiltersChanged(
            val filters: MoviesFilterUiState
        ) : FilterEvent()

    }

}