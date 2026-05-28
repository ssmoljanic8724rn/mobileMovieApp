package rs.edu.raf.rma.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey
    val id: Int,

    val imdbId: String,
    val title: String,
    val posterPath: String?,
    val releaseDate: String?,
    val rating: Double?,
    val popularity: Double?,

    val isFavorite: Boolean = false,
    val isWatchlist: Boolean = false,

    val isVisibleInCatalog: Boolean = true,
    val catalogOrder: Int = 0,
)