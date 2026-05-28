package rs.edu.raf.rma.movies.repository

import kotlinx.coroutines.flow.Flow
import rs.edu.raf.rma.database.dao.MovieDao
import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.database.entity.MovieWithDetails
import rs.edu.raf.rma.database.mapper.asCastEntity
import rs.edu.raf.rma.database.mapper.asDetailsEntity
import rs.edu.raf.rma.database.mapper.asEntity
import rs.edu.raf.rma.database.mapper.asMovieEntity
import rs.edu.raf.rma.networking.MoviesApi
import rs.edu.raf.rma.networking.model.GenreApiModel
import rs.edu.raf.rma.networking.model.MovieImagesApiModel
import rs.edu.raf.rma.networking.model.PersonSummaryApiModel
import rs.edu.raf.rma.networking.model.VideoApiModel

class MoviesRepoImpl(
    private val api: MoviesApi,
    private val movieDao: MovieDao
) : MoviesRepository {

    override fun observeMovies(): Flow<List<MovieEntity>> {
        return movieDao.observeMovies()
    }

    override fun observeMovieDetails(id: String): Flow<MovieWithDetails?> {
        return movieDao.observeMovieWithDetails(id)
    }

    override suspend fun fetchMovies(
        sortBy: String?,
        query: String?,
        genreId: Int?,
        minYear: Int?,
        maxYear: Int?,
        minRating: Float?
    ) {
        val remoteMovies = api.getMovies(
            sortBy = sortBy,
            query = query,
            genreId = genreId,
            minYear = minYear,
            maxYear = maxYear,
            minRating = minRating
        ).items


        movieDao.clearCurrentCatalog()

        movieDao.upsertMovies(
            remoteMovies.mapIndexed { index, movie ->
                movie.asEntity(catalogOrder = index)
            }
        )
    }

    override suspend fun fetchMovieDetails(id: String) {
        val remoteMovie = api.getMovie(id)

        val oldMovie = movieDao.getMovieByImdbId(id)

        movieDao.upsertMovie(
            remoteMovie.asMovieEntity(oldMovie)
        )

        movieDao.upsertMovieDetails(
            remoteMovie.asDetailsEntity()
        )
    }
    /// API POZIVI ISPRAVITI

    override suspend fun getImageBaseUrl(): String {
        return api.getConfig()
            .first { it.key == "image_base_url" }
            .value
    }

    override suspend fun getGenres(): List<GenreApiModel> {
        return api.getGenres()
    }

    override suspend fun getCast(id: String): List<PersonSummaryApiModel> {
        val remoteCast = api.getCast(id).items

        movieDao.upsertCast(
            remoteCast.map {
                it.asCastEntity(id.hashCode())
            }
        )

        return remoteCast
    }

    override suspend fun getImages(id: String): MovieImagesApiModel {
        return api.getImages(id)
    }

    override suspend fun getVideos(id: String): List<VideoApiModel> {
        return api.getVideos(id)
    }
    ///

    override suspend fun toggleFavorite(movieId: String, isFavorite: Boolean) {
        movieDao.setFavorite(movieId, isFavorite)

        runCatching {
            if (isFavorite) {
                api.addFavorite(movieId)
            } else {
                api.removeFavorite(movieId)
            }
        }.onFailure { throwable ->
            movieDao.setFavorite(movieId, !isFavorite)
            throw throwable
        }
    }

    override suspend fun toggleWatchlist(movieId: String, isWatchlist: Boolean) {
        movieDao.setWatchlist(movieId, isWatchlist)

        runCatching {
            if (isWatchlist) {
                api.addWatchlist(movieId)
            } else {
                api.removeWatchlist(movieId)
            }
        }.onFailure { throwable ->
            movieDao.setWatchlist(movieId, !isWatchlist)
            throw throwable
        }
    }

    override fun observeFavorites(): Flow<List<MovieEntity>> {
        return movieDao.observeFavorites()
    }

    override fun observeWatchlist(): Flow<List<MovieEntity>> {
        return movieDao.observeWatchlist()
    }

    override suspend fun syncFavorites() {
        val remoteFavorites = api.getFavorites()

        movieDao.replaceFavorites(
            remoteFavorites.map { it.asEntity() }
        )
    }

    override suspend fun syncWatchlist() {
        val remoteWatchlist = api.getWatchlist()

        movieDao.replaceWatchlist(
            remoteWatchlist.map { it.asEntity() }
        )
    }

    override suspend fun clearUserMovieData() {
        movieDao.clearUserMovieData()
    }
}