package rs.edu.raf.rma.database.mapper

import rs.edu.raf.rma.database.entity.MovieCastEntity
import rs.edu.raf.rma.database.entity.MovieDetailsEntity
import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.networking.model.MovieDetailsApiModel
import rs.edu.raf.rma.networking.model.MovieListItemApiModel
import rs.edu.raf.rma.networking.model.PersonSummaryApiModel

fun MovieDetailsApiModel.asMovieEntity(
    oldMovie: MovieEntity? = null
): MovieEntity {
    return MovieEntity(
        id = imdbId.hashCode(),
        imdbId = imdbId,
        title = title,
        posterPath = posterPath,
        releaseDate = releaseDate,
        rating = imdbRating,
        popularity = popularity,
        isFavorite = oldMovie?.isFavorite ?: false,
        isWatchlist = oldMovie?.isWatchlist ?: false
    )
}

fun MovieListItemApiModel.asEntity(
    oldMovie: MovieEntity? = null,
    catalogOrder: Int = 0
): MovieEntity {
    return MovieEntity(
        id = imdbId.hashCode(),
        imdbId = imdbId,
        title = title,
        posterPath = posterPath,
        releaseDate = year?.toString(),
        rating = imdbRating?.toDouble(),
        popularity = popularity,
        isFavorite = oldMovie?.isFavorite ?: false,
        isWatchlist = oldMovie?.isWatchlist ?: false,
        isVisibleInCatalog = true,
        catalogOrder = catalogOrder
    )
}

fun MovieDetailsApiModel.asDetailsEntity(): MovieDetailsEntity {
    return MovieDetailsEntity(
        movieId = imdbId.hashCode(),
        overview = overview,
        backdropPath = backdropPath,
        runtime = runtime,
        budget = budget,
        revenue = revenue,
        languageCode = languageCode,
        imdbVotes = imdbVotes,
        tmdbRating = tmdbRating
    )
}

fun PersonSummaryApiModel.asCastEntity(
    movieId: Int
): MovieCastEntity {
    return MovieCastEntity(
        movieId = movieId,
        personImdbId = imdbId,
        name = name,
        profilePath = profilePath
    )
}