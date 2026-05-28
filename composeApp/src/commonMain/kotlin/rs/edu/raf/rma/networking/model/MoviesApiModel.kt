package rs.edu.raf.rma.networking.model

import kotlinx.serialization.Serializable

@Serializable
data class MovieDetailsApiModel(
    val imdbId: String,
    val tmdbId: Int? = null,
    val title: String,
    val originalTitle: String? = null,
    val overview: String? = null,
    val tagline: String? = null,
    val releaseDate: String? = null,
    val year: Int? = null,
    val runtime: Int? = null,
    val budget: Long? = null,
    val revenue: Long? = null,
    val languageCode: String? = null,
    val popularity: Double? = null,
    val imdbRating: Double? = null,
    val imdbVotes: Int? = null,
    val tmdbRating: Double? = null,
    val tmdbVotes: Int? = null,
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val homepage: String? = null,
    val genres: List<GenreApiModel> = emptyList(),
    val collection: MovieCollectionApiModel? = null,
)

@Serializable
data class MovieCollectionApiModel(
    val id: Int,
    val name: String,
    val posterPath: String? = null,
    val backdropPath: String? = null,
)

@Serializable
data class MovieListItemApiModel(
    val imdbId: String,
    val title: String,
    val year: Int? = null,
    val imdbRating: Float? = null,
    val imdbVotes: Int? = null,
    val popularity: Double? = null,
    val posterPath: String? = null,
    val genres: List<GenreApiModel> = emptyList()
)

@Serializable
data class GenreApiModel(
    val id: Int,
    val name: String
)

@Serializable
data class PersonSummaryApiModel(
    val imdbId: String,
    val name: String,
    val professions: String?,
    val department: String?,
    val profilePath: String? = null,
)

@Serializable
data class MovieImageApiModel(
    val filePath: String,
    val width: Int? = null,
    val height: Int? = null,
    val voteAverage: Float? = null,
    val language: String? = null,
)

@Serializable
data class MovieImagesApiModel(
    val posters: List<MovieImageApiModel> = emptyList(),
    val backdrops: List<MovieImageApiModel> = emptyList(),
    val logos: List<MovieImageApiModel> = emptyList(),
)

@Serializable
data class VideoApiModel(
    val key: String,
    val site: String,
    val name: String? = null,
    val type: String? = null,
    val official: Boolean? = null,
    val publishedAt: String? = null,
)

@Serializable
data class ProductionCompanyApiModel(
    val id: Int,
    val name: String,
    val logoPath: String?,
    val originCountry: String?,
)

@Serializable
data class PersonApiModel(
    val imdbId: String,
    val tmdbId: Int? = null,
    val name: String,
    val birthYear: Int? = null,
    val deathYear: Int? = null,
    val professions: String? = null,
    val department: String? = null,
    val popularity: Float? = null,
    val profilePath: String? = null,
    val gender: Int? = null,
)

@Serializable
data class PersonDetailsApiModel(
    val person: PersonApiModel,
    val movies: List<MovieListItemApiModel> = emptyList(),
)

@Serializable
data class CollectionDetailApiModel(
    val collection: MovieCollectionApiModel,
    val movies: List<MovieListItemApiModel> = emptyList(),
)

@Serializable
data class ConfigEntryApiModel(
    val key: String,
    val value: String,
)