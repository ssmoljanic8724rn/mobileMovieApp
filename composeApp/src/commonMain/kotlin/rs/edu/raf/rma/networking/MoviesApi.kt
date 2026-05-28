package rs.edu.raf.rma.networking

import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query
import rs.edu.raf.rma.networking.model.CollectionDetailApiModel
import rs.edu.raf.rma.networking.model.ConfigEntryApiModel
import rs.edu.raf.rma.networking.model.GenreApiModel
import rs.edu.raf.rma.networking.model.MovieDetailsApiModel
import rs.edu.raf.rma.networking.model.MovieImagesApiModel
import rs.edu.raf.rma.networking.model.MovieListItemApiModel
import rs.edu.raf.rma.networking.model.PaginatedResponse
import rs.edu.raf.rma.networking.model.PersonDetailsApiModel
import rs.edu.raf.rma.networking.model.PersonSummaryApiModel
import rs.edu.raf.rma.networking.model.ProductionCompanyApiModel
import rs.edu.raf.rma.networking.model.VideoApiModel

interface MoviesApi {

    @GET("movies")
    suspend fun getMovies(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 30,
        @Query("query") query: String? = null,
        @Query("genre_id") genreId: Int? = null,
        @Query("min_year") minYear: Int? = null,
        @Query("max_year") maxYear: Int? = null,
        @Query("min_rating") minRating: Float? = null,
        @Query("sort_by") sortBy: String? = null,
        @Query("sort_order") sortOrder: String? = null,
    ): PaginatedResponse<MovieListItemApiModel>

    @GET("movies/{id}")
    suspend fun getMovie(@Path("id") id: String): MovieDetailsApiModel

    @GET("movies/{id}/cast")
    suspend fun getCast(
        @Path("id") id: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): PaginatedResponse<PersonSummaryApiModel>

    @GET("movies/{id}/images")
    suspend fun getImages(@Path("id") id: String): MovieImagesApiModel

    @GET("movies/{id}/videos")
    suspend fun getVideos(@Path("id") id: String): List<VideoApiModel>

    @GET("movies/{id}/companies")
    suspend fun getCompanies(@Path("id") id: String): List<ProductionCompanyApiModel>

    @GET("genres")
    suspend fun getGenres(): List<GenreApiModel>

    @GET("collections/{id}")
    suspend fun getCollection(@Path("id") id: Int): CollectionDetailApiModel

    @GET("config")
    suspend fun getConfig(): List<ConfigEntryApiModel>

    @GET("people/{id}")
    suspend fun getPerson(@Path("id") id: String): PersonDetailsApiModel


    @POST("me/favorites/{movie_id}")
    suspend fun addFavorite(@Path("movie_id") movieId: String)

    @DELETE("me/favorites/{movie_id}")
    suspend fun removeFavorite(@Path("movie_id") movieId: String)

    @POST("me/watchlist/{movie_id}")
    suspend fun addWatchlist(@Path("movie_id") movieId: String)

    @DELETE("me/watchlist/{movie_id}")
    suspend fun removeWatchlist(@Path("movie_id") movieId: String)

    @GET("me/favorites")
    suspend fun getFavorites(): List<MovieListItemApiModel>

    @GET("me/watchlist")
    suspend fun getWatchlist(): List<MovieListItemApiModel>
}