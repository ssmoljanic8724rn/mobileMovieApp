package rs.edu.raf.rma.database.entity


import androidx.room.Entity

@Entity(
    tableName = "movie_cast",
    primaryKeys = ["movieId", "personImdbId"]
)
data class MovieCastEntity(
    val movieId: Int,
    val personImdbId: String,
    val name: String,
    val profilePath: String?
)