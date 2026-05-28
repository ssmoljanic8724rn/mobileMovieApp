package rs.edu.raf.rma.movies.firstScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.SemanticsActions.OnClick
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.util.TableInfo
import coil3.compose.AsyncImage
import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.movies.moviedetails.formatOneDecimal
import rs.edu.raf.rma.networking.model.GenreApiModel
import rs.edu.raf.rma.networking.model.MovieListItemApiModel
import kotlin.math.roundToInt

@Composable
fun MoviesListScreen(
    moviesListViewModel: MoviesListViewModel,
    onMovieClick: (String) -> Unit
){

    val state by moviesListViewModel.state.collectAsState()
    val count = moviesListViewModel.getActiveFiltersCount()

    MoviesScreen(
        state = state,

        onSortSelected = { sort ->
            moviesListViewModel.onEvent(
                MoviesListContract.FilterEvent.OnFiltersChanged(
                    state.filters.copy(sortBy = sort)
                )
            )
            moviesListViewModel.applyFilters()
        },

        onFiltersClicked = {
            moviesListViewModel.toggleFilters()
        },

        onGenreClick = { genreId ->
            val newGenreId =
                if (state.filters.genreId == genreId) null else genreId

            moviesListViewModel.onEvent(
                MoviesListContract.FilterEvent.OnFiltersChanged(
                    state.filters.copy(genreId = newGenreId)
                )
            )
        },

        onApplyClick = {
            moviesListViewModel.applyFilters()
        },

        onMinYearChanged = { minYear ->
            moviesListViewModel.onEvent(
                MoviesListContract.FilterEvent.OnFiltersChanged(
                    state.filters.copy(minYear = minYear)
                )
            )
        },

        onMaxYearChanged = { maxYear ->
            moviesListViewModel.onEvent(
                MoviesListContract.FilterEvent.OnFiltersChanged(
                    state.filters.copy(maxYear = maxYear)
                )
            )
        },

        onRatingChanged = { rating ->
            moviesListViewModel.onEvent(
                MoviesListContract.FilterEvent.OnFiltersChanged(
                    state.filters.copy(minRating = rating)
                )
            )
        },

        onClearClicked = {
            moviesListViewModel.clearFilters()
        },

        onQueryChanged = { query ->
            moviesListViewModel.onEvent(
                MoviesListContract.FilterEvent.OnFiltersChanged(
                    state.filters.copy(query = query)
                )
            )
        },

        activeFiltersCount = count,
        onMovieClick = onMovieClick
    )

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoviesScreen(
    state: MoviesListContract.UIState,
   // onMovieClick: ((Id: Int) -> Unit)? = null,
    onSortSelected: (String) -> Unit,
    onFiltersClicked: () -> Unit,
    onGenreClick: (Int) -> Unit,
    onApplyClick: () -> Unit,
    onMinYearChanged: (String) -> Unit,
    onMaxYearChanged: (String) -> Unit,
    onRatingChanged: (Float) -> Unit,
    onClearClicked: () -> Unit,
    onQueryChanged: (String) -> Unit,
    activeFiltersCount: Int,
    onMovieClick: (String) -> Unit

    ){
    //val scrollState = rememberScrollState()
    var expanded by remember { mutableStateOf(false)}

    if(state.isFilterOpen) {
        MoviesFilterScreen(
            state,
            onGenreClick = onGenreClick,
            onApplyClick = onApplyClick,
            onMinYearChanged = onMinYearChanged,
            onMaxYearChanged = onMaxYearChanged,
            onRatingChanged = onRatingChanged,
            onClearClicked = onClearClicked,
            onQueryChanged = onQueryChanged,
            onFiltersClicked = onFiltersClicked,
        )
    }else {


        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Movies") },
                    actions = {
                        Box {
                            Button(onClick = { onFiltersClicked() }) {
                                Text("Filters")
                            }

                            if (activeFiltersCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .background(Color.Red, shape = CircleShape)
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        text = activeFiltersCount.toString(),
                                        color = Color.White,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                    }

                )
            },
            content = { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.LightGray)
                                    .clickable { expanded = true }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                val sortLabel = when (state.filters.sortBy) {
                                    "rating" -> "Rating"
                                    "year" -> "Year"
                                    "title" -> "Title"
                                    "popularity" -> "Popularity"
                                    else -> "Rating"
                                }

                                Text(text = "Sort: $sortLabel")

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(text = "▼")
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Rating") },
                                    onClick = {
                                        expanded = false
                                        onSortSelected("imdb_rating")
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Year") },
                                    onClick = {
                                        expanded = false
                                        onSortSelected("year")
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Title") },
                                    onClick = {
                                        expanded = false
                                        onSortSelected("title")
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Popularity") },
                                    onClick = {
                                        expanded = false
                                        onSortSelected("popularity")
                                    }
                                )
                            }
                        }

                        Text(
                            text = "${state.movies.size} movies",
                            color = Color.Gray
                        )
                    }

                    when {
                        state.isLoading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        state.error != null -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Error: ${state.error.message}")
                            }
                        }

                        state.movies.isEmpty() -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No movies found.")
                            }
                        }

                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(state.movies) { movie ->
                                    MovieListItem(
                                        movie = movie,
                                        imageBaseUrl = state.imageBaseUrl,
                                        onMovieClick = { onMovieClick(movie.imdbId)}
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
    }


}

@Composable
fun MovieListItem(
    movie: MovieEntity,
    imageBaseUrl: String,
    onMovieClick: () -> Unit
) {
    val posterUrl = movie.posterPath?.let { path ->
        "$imageBaseUrl/w342$path"
    }

    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onMovieClick),

        headlineContent = {
            Text(
                text = movie.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },

        supportingContent = {
            Column {
                Text(text = movie.releaseDate ?: "")

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = movie.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(100.dp)
                    )

                    Icon(
                        modifier = Modifier.size(24.dp),
                        imageVector = Icons.Default.Star,
                        contentDescription = movie.rating.toString(),
                        tint = Color.Blue,
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(text = movie.rating?.formatOneDecimal() ?: "-")
                }
            }
        }
    )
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



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoviesFilterScreen(
    state: MoviesListContract.UIState,
    onGenreClick: (Int) -> Unit,
    onApplyClick: () -> Unit,
    onMinYearChanged: (String) -> Unit,
    onMaxYearChanged: (String) -> Unit,
    onRatingChanged: (Float) -> Unit,
    onClearClicked: () -> Unit,
    onQueryChanged: (String) -> Unit,
    onFiltersClicked: () -> Unit
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filters") },
                navigationIcon = {
                    IconButton(onClick = { onFiltersClicked()}){
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = { onClearClicked() }

                    ) {
                        Text("Clear All")
                    }

                }
            )
        },

        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Search",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = state.filters.query,
                    onValueChange = { text ->
                        onQueryChanged(text)
                    },
                    label = { Text("Search") },
                    modifier = Modifier
                        .fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),


                )


                Text(
                    text = "Genres",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.genres.forEach { genre ->
                        GenreFilterChip(
                            genre = genre,
                            isSelected = state.filters.genreId == genre.id,
                            onGenreClick = { onGenreClick(genre.id) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Year range",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    OutlinedTextField(
                        value = state.filters.minYear,
                        onValueChange = { text ->
                            onMinYearChanged(text)

                        },
                        label = { Text("From") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    OutlinedTextField(
                        value = state.filters.maxYear,
                        onValueChange = { text ->
                            onMaxYearChanged(text)
                        },
                        label = { Text("To") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Rating: ${state.filters.minRating ?: 0f}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Slider(
                    value = state.filters.minRating ?: 0f,
                    onValueChange = { value ->
                        val rounded = (value * 2).roundToInt() / 2f
                        onRatingChanged(rounded)
                    },
                    valueRange = 0f..10f,
                    steps = 19
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onApplyClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Apply")
                }
            }
        }
    )
}

@Composable
fun GenreFilterChip(
    genre: GenreApiModel,
    isSelected: Boolean,
    onGenreClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(if (isSelected) Color.Blue else Color.LightGray)
            .clickable { onGenreClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(
            text = genre.name,
            fontSize = 12.sp,
            color = if (isSelected) Color.White else Color.Black
        )
    }
}