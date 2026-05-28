package rs.edu.raf.rma.database.entity

import androidx.room.Embedded
import androidx.room.Relation

data class MovieWithDetails(

    @Embedded
    val movie: MovieEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "movieId"
    )
    val details: MovieDetailsEntity?
)