package rs.edu.raf.rma.movies.repository

import kotlinx.coroutines.flow.Flow
import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.database.entity.MovieWithDetails
import rs.edu.raf.rma.networking.model.ConfigEntryApiModel
import rs.edu.raf.rma.networking.model.GenreApiModel
import rs.edu.raf.rma.networking.model.MovieDetailsApiModel
import rs.edu.raf.rma.networking.model.MovieImagesApiModel
import rs.edu.raf.rma.networking.model.MovieListItemApiModel
import rs.edu.raf.rma.networking.model.PaginatedResponse
import rs.edu.raf.rma.networking.model.PersonSummaryApiModel
import rs.edu.raf.rma.networking.model.VideoApiModel

interface MoviesRepository{

    fun observeMovies(): Flow<List<MovieEntity>>

    fun observeMovieDetails(id: String): Flow<MovieWithDetails?>

    suspend fun fetchMovies(
        sortBy: String?,
        query: String?,
        genreId: Int?,
        minYear: Int?,
        maxYear: Int?,
        minRating: Float?
    )

    suspend fun fetchMovieDetails(id: String)

    suspend fun getImageBaseUrl(): String

    suspend fun getGenres(): List<GenreApiModel>

    suspend fun getCast(id: String): List<PersonSummaryApiModel>

    suspend fun getImages(id: String): MovieImagesApiModel

    suspend fun getVideos(id: String): List<VideoApiModel>

    suspend fun toggleFavorite(movieId: String, isFavorite: Boolean)

    suspend fun toggleWatchlist(movieId: String, isWatchlist: Boolean)

    fun observeFavorites(): Flow<List<MovieEntity>>

    fun observeWatchlist(): Flow<List<MovieEntity>>

    suspend fun syncFavorites()

    suspend fun syncWatchlist()

    suspend fun clearUserMovieData()

}
