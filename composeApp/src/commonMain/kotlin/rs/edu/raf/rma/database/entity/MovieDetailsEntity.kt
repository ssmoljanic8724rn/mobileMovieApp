package rs.edu.raf.rma.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "movie_details",
    foreignKeys = [
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movieId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MovieDetailsEntity(

    @PrimaryKey
    val movieId: Int,

    val overview: String?,

    val backdropPath: String?,

    val runtime: Int?,

    val budget: Long?,

    val revenue: Long?,

    val languageCode: String?,

    val imdbVotes: Int?,

    val tmdbRating: Double?
)