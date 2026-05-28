package rs.edu.raf.rma.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import rs.edu.raf.rma.database.entity.MovieCastEntity
import rs.edu.raf.rma.database.entity.MovieDetailsEntity
import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.database.entity.MovieWithDetails

@Dao
interface MovieDao {

    @Query("SELECT * FROM movies WHERE isVisibleInCatalog = 1 ORDER BY catalogOrder ASC")
    fun observeMovies(): Flow<List<MovieEntity>>

    @Query("UPDATE movies SET isVisibleInCatalog = 0")
    suspend fun clearCurrentCatalog()

    @Query("SELECT * FROM movies WHERE imdbId = :id LIMIT 1")
    fun observeMovieByImdbId(id: String): Flow<MovieEntity?>

    @Query("SELECT * FROM movies WHERE imdbId = :id LIMIT 1")
    suspend fun getMovieByImdbId(id: String): MovieEntity?

    @Upsert
    suspend fun upsertMovies(movies: List<MovieEntity>)

    @Upsert
    suspend fun upsertMovie(movie: MovieEntity)

    @Transaction
    @Query("SELECT * FROM movies WHERE imdbId = :id LIMIT 1")
    fun observeMovieWithDetails(id: String): Flow<MovieWithDetails?>

    @Upsert
    suspend fun upsertMovieDetails(
        details: MovieDetailsEntity
    )

    @Query("UPDATE movies SET isFavorite = :isFavorite WHERE imdbId = :movieId")
    suspend fun setFavorite(movieId: String, isFavorite: Boolean)

    @Query("UPDATE movies SET isWatchlist = :isWatchlist WHERE imdbId = :movieId")
    suspend fun setWatchlist(movieId: String, isWatchlist: Boolean)

    @Query("SELECT * FROM movies WHERE isFavorite = 1")
    fun observeFavorites(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE isWatchlist = 1")
    fun observeWatchlist(): Flow<List<MovieEntity>>

    @Query("UPDATE movies SET isFavorite = 0")
    suspend fun clearFavorites()

    @Query("UPDATE movies SET isWatchlist = 0")
    suspend fun clearWatchlist()

    @Transaction
    suspend fun replaceFavorites(movies: List<MovieEntity>) {
        clearFavorites()
        upsertMovies(movies)
        movies.forEach { movie ->
            setFavorite(movie.imdbId, true)
        }
    }

    @Transaction
    suspend fun replaceWatchlist(movies: List<MovieEntity>) {
        clearWatchlist()
        upsertMovies(movies)
        movies.forEach { movie ->
            setWatchlist(movie.imdbId, true)
        }
    }

    @Query("""
    SELECT * FROM movies
    WHERE posterPath IS NOT NULL
       OR imdbId IS NOT NULL
    """)
    suspend fun getMoviesForQuiz(): List<MovieEntity>

    @Query("UPDATE movies SET isFavorite = 0, isWatchlist = 0")
    suspend fun clearUserMovieData()

    @Upsert
    suspend fun upsertCast(cast: List<MovieCastEntity>)

    @Query("SELECT * FROM movie_cast WHERE movieId = :movieId")
    suspend fun getMovieCast(movieId: Int): List<MovieCastEntity>

    @Query("SELECT * FROM movie_cast")
    suspend fun getAllCast(): List<MovieCastEntity>
}


