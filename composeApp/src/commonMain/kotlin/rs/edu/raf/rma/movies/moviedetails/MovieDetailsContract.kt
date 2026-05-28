package rs.edu.raf.rma.movies.moviedetails

import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.database.entity.MovieWithDetails
import rs.edu.raf.rma.networking.model.MovieDetailsApiModel
import rs.edu.raf.rma.networking.model.MovieImagesApiModel
import rs.edu.raf.rma.networking.model.PersonSummaryApiModel
import rs.edu.raf.rma.networking.model.VideoApiModel

interface MovieDetailsContract {

    data class UiState(
        val details: MovieWithDetails? = null,
        val isLoading: Boolean = true,
        val error: Throwable? = null,
        val images: MovieImagesApiModel? = null,
        val videos: List<VideoApiModel> = emptyList(),
        val cast: List<PersonSummaryApiModel> = emptyList(),
        val imageBaseUrl: String = "",

    )
}