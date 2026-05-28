package rs.edu.raf.rma.movies.favorites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import rs.edu.raf.rma.database.entity.MovieEntity

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    onMovieClick: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()

    when {
        state.isLoading && state.movies.isEmpty() -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        state.error != null && state.movies.isEmpty() -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Error: ${state.error!!.message}")
            }
        }

        state.movies.isEmpty() -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No favorite movies.")
            }
        }

        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.movies) { movie ->
                    FavoriteMovieItem(
                        movie = movie,
                        imageBaseUrl = state.imageBaseUrl,
                        onClick = { onMovieClick(movie.imdbId) },
                        onRemoveClick = { viewModel.removeFavorite(movie) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteMovieItem(
    movie: MovieEntity,
    imageBaseUrl: String,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    val posterUrl = movie.posterPath?.let {
        "${imageBaseUrl.trimEnd('/')}/w342/${it.trimStart('/')}"
    }

    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),

        leadingContent = {
            AsyncImage(
                model = posterUrl,
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(72.dp)
            )
        },

        headlineContent = {
            Text(
                text = movie.title,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },

        supportingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Star, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("${movie.rating ?: "-"} • ${movie.releaseDate?.take(4) ?: "-"}")
            }
        },

        trailingContent = {
            IconButton(onClick = onRemoveClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove favorite"
                )
            }
        }
    )
}