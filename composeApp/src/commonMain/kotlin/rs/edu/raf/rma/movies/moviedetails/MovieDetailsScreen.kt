package rs.edu.raf.rma.movies.moviedetails

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults.verticalArrangement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import rs.edu.raf.rma.networking.model.GenreApiModel
import rs.edu.raf.rma.networking.model.MovieDetailsApiModel
import rs.edu.raf.rma.networking.model.PersonSummaryApiModel
import rs.edu.raf.rma.networking.model.VideoApiModel
import kotlin.math.round
import kotlin.math.roundToInt

@Composable
fun MovieDetailsScreen(
    viewModel: MovieDetailsViewModel,
    onBackClick: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    MovieDetailsContent(
        state = state,
        onBackClick = onBackClick,
        onFavoriteClick = viewModel::toggleFavorite,
        onWatchlistClick = viewModel::toggleWatchlist
    )


}

@Composable
fun MovieDetailsContent(
    state: MovieDetailsContract.UiState,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onWatchlistClick: () -> Unit
) {
    val backdropPaths = state.images?.backdrops
        ?.mapNotNull { it.filePath }
        ?.take(5)
        ?: emptyList()

    when {
        state.isLoading && state.details == null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        state.details == null && state.error != null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Error: ${state.error?.message}")
            }
        }

        state.details != null -> {
            val movieWithDetails = state.details
            val movie = movieWithDetails.movie
            val details = movieWithDetails.details

            val backdropUrl = buildBackdropUrl(
                baseUrl = state.imageBaseUrl,
                path = details?.backdropPath
            )

            val posterUrl = buildPosterUrl(
                baseUrl = state.imageBaseUrl,
                path = movie.posterPath
            )

            val trailerUrl = getTrailerUrl(state.videos)
            val uriHandler = LocalUriHandler.current

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                MovieHeaderSection(
                    backdropUrl = backdropUrl,
                    posterUrl = posterUrl,
                    onPlayClick = {
                        if (trailerUrl != null) {
                            uriHandler.openUri(trailerUrl)
                        }
                    },
                    onBackClick = onBackClick
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${movie.releaseDate?.take(4) ?: "-"} • ${details?.runtime ?: "-"} min",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    MovieRatingsSection(
                        imdbRating = movie.rating,
                        voteCount = details?.imdbVotes,
                        tmdbRating = details?.tmdbRating
                    )
                    //
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(onClick = onFavoriteClick) {
                            Text(
                                if (movie.isFavorite) "Remove Favorite" else "Add Favorite"
                            )
                        }

                        Button(onClick = onWatchlistClick) {
                            Text(
                                if (movie.isWatchlist) "Remove Watchlist" else "Add Watchlist"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    MovieOverview(details?.overview)

                    Spacer(modifier = Modifier.height(16.dp))

                    MovieInfoBadgesSection(
                        budget = details?.budget,
                        revenue = details?.revenue,
                        language = details?.languageCode,
                        popularity = movie.popularity
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    MovieBackdropsSection(
                        imageBaseUrl = state.imageBaseUrl,
                        backdrops = backdropPaths
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    MovieCastSection(
                        imageBaseUrl = state.imageBaseUrl,
                        cast = state.cast
                    )
                }
            }
        }
    }
}



fun buildBackdropUrl(baseUrl: String, path: String?): String? {
    if (path == null) return null
    return "${baseUrl.trimEnd('/')}/original/${path.trimStart('/')}"
}

fun buildPosterUrl(baseUrl: String, path: String?): String? {
    if (path == null) return null
    return "${baseUrl.trimEnd('/')}/w500/${path.trimStart('/')}"
}

@Composable
fun MovieHeaderSection(
    backdropUrl: String?,
    posterUrl: String?,
    onPlayClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .systemBarsPadding()
    ) {

        AsyncImage(
            model = backdropUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            contentScale = ContentScale.Crop
        )

        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .clip(CircleShape)

        ){
            Icon(
                imageVector = Icons.Default.ArrowBackIosNew,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        IconButton(
            onClick = onPlayClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 78.dp)
                .size(64.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play trailer",
                modifier = Modifier.fillMaxSize()
            )
        }


        AsyncImage(
            model = posterUrl,
            contentDescription = null,
            modifier = Modifier
                .width(120.dp)
                .height(180.dp)
                .align(Alignment.BottomStart)
                .padding(start = 16.dp),
            contentScale = ContentScale.Crop
        )
    }
}


@Composable
fun MovieRatingsSection(
    imdbRating: Double?,
    voteCount: Int?,
    tmdbRating: Double?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        RatingItem(
            icon = Icons.Default.Star,
            text = imdbRating?.formatOneDecimal() ?: "-",
            color = Color(0xFFFFC107)
        )

        RatingItem(
            icon = Icons.Default.Person,
            text = voteCount?.toString() ?: "-",
            color = Color.Gray
        )

        RatingItem(
            icon = Icons.Default.Star,
            text = tmdbRating?.formatOneDecimal() ?: "-",
            color = Color.Blue
        )
    }
}

@Composable
fun RatingItem(
    icon: ImageVector,
    text: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

fun Double.formatOneDecimal(): String {
    return (round(this * 10) / 10).toString()
}

@Composable
fun GenresRow(
    genres: List<GenreApiModel>
) {
    FlowRow{
        genres.forEach { genre ->
            GenreChip(name = genre.name)
            Spacer(modifier = Modifier.width(6.dp))
        }
    }
}

@Composable
fun GenreChip(
    name: String
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.LightGray)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = name,
            fontSize = 12.sp,
            color = Color.Black
        )
    }
}

@Composable
fun MovieOverview(
    details: String?
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally

    ){
        Text(details?:"")
    }
}

@Composable
fun MovieInfoBadgesSection(
    budget: Long?,
    revenue: Long?,
    language: String?,
    popularity: Double?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Info",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoBadge(
                label = "Budget",
                value = formatMoney(budget),
                modifier = Modifier.weight(1f)
            )

            InfoBadge(
                label = "Revenue",
                value = formatMoney(revenue),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoBadge(
                label = "Language",
                value = language?.uppercase() ?: "-",
                modifier = Modifier.weight(1f)
            )

            InfoBadge(
                label = "Popularity",
                value = popularity?.formatOneDecimal() ?: "-",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun InfoBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

fun formatMoney(value: Long?): String {
    if (value == null || value == 0L) return "-"

    return when {
        value >= 1_000_000_000 -> "$${(value / 100_000_000.0).roundToInt() / 10.0}B"
        value >= 1_000_000 -> "$${(value / 100_000.0).roundToInt() / 10.0}M"
        value >= 1_000 -> "$${(value / 100.0).roundToInt() / 10.0}K"
        else -> "$$value"
    }
}

@Composable
fun MovieBackdropsSection(
    imageBaseUrl: String,
    backdrops: List<String>
) {
    if (backdrops.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Gallery",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            backdrops.forEach { path ->

                val imageUrl = buildBackdropUrl(imageBaseUrl, path)

                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .width(240.dp)
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}



fun buildProfileUrl(baseUrl: String, path: String?): String? {
    if (path == null) return null
    return "${baseUrl.trimEnd('/')}/w185/${path.trimStart('/')}"
}

@Composable
fun CastItem(
    imageBaseUrl: String,
    actor: PersonSummaryApiModel
) {
    val profileUrl = buildProfileUrl(imageBaseUrl, actor.profilePath)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = profileUrl,
            contentDescription = actor.name,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = actor.name,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun MovieCastSection(
    imageBaseUrl: String,
    cast: List<PersonSummaryApiModel>
) {
    val topCast = cast.take(10)

    if (topCast.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Cast",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        topCast.forEach { actor ->
            CastItem(
                imageBaseUrl = imageBaseUrl,
                actor = actor
            )
        }
    }
}

fun getTrailerUrl(videos: List<VideoApiModel>): String? {
    val trailer = videos.firstOrNull {
        it.site == "YouTube" && it.type == "Trailer"
    }

    return if (trailer != null) {
        "https://www.youtube.com/watch?v=${trailer.key}"
    } else {
        null
    }
}