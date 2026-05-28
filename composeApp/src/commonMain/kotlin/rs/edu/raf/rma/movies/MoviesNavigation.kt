package rs.edu.raf.rma.movies

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.koin.compose.viewmodel.koinViewModel
import rs.edu.raf.rma.movies.favorites.FavoritesScreen
import rs.edu.raf.rma.movies.favorites.FavoritesViewModel
import rs.edu.raf.rma.movies.firstScreen.MoviesListScreen
import rs.edu.raf.rma.movies.firstScreen.MoviesListViewModel
import rs.edu.raf.rma.movies.moviedetails.MovieDetailsScreen
import rs.edu.raf.rma.movies.moviedetails.MovieDetailsViewModel
import rs.edu.raf.rma.movies.profile.ProfileScreen
import rs.edu.raf.rma.movies.profile.ProfileViewModel
import rs.edu.raf.rma.movies.watchlist.WatchlistScreen
import rs.edu.raf.rma.movies.watchlist.WatchlistViewModel
import rs.edu.raf.rma.quiz.QuizScreen
import rs.edu.raf.rma.quiz.QuizViewModel

@Composable
fun MoviesNavigation(
    startDestination: String
) {
    val navController = rememberNavController()

    val items = listOf(
        "movies" to "Movies",
        "favorites" to "Favorites",
        "watchlist" to "Watchlist",
        "profile" to "Profile",
        "quiz" to "Quiz",
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEach { (route, label) ->
                    NavigationBarItem(
                        selected = false,
                        onClick = {
                            navController.navigate(route) {
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(label)
                        }
                    )
                }
            }
        }
    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("movies") {
                val viewModel = koinViewModel<MoviesListViewModel>()
                MoviesListScreen(
                    moviesListViewModel = viewModel,
                    onMovieClick = {
                        navController.navigate("movie_details/$it")
                    }
                )
            }

            composable(
                route = "movie_details/{movieId}",
                arguments = listOf(
                    navArgument("movieId") {
                        type = NavType.StringType
                    }
                )
            ) {
                val viewModel = koinViewModel<MovieDetailsViewModel>()
                MovieDetailsScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.navigateUp() }
                )
            }

            composable("favorites") {
                val viewModel = koinViewModel<FavoritesViewModel>()
                FavoritesScreen(
                    viewModel = viewModel,
                    onMovieClick = {
                        navController.navigate("movie_details/$it")
                    }
                )
            }

            composable("watchlist") {
                val viewModel = koinViewModel<WatchlistViewModel>()
                WatchlistScreen(
                    viewModel = viewModel,
                    onMovieClick = {
                        navController.navigate("movie_details/$it")
                    }
                )
            }

            composable("profile") {
                val viewModel = koinViewModel<ProfileViewModel>()

                ProfileScreen(
                    viewModel = viewModel
                )
            }

            composable("profile") {
                val viewModel = koinViewModel<ProfileViewModel>()

                ProfileScreen(
                    viewModel = viewModel
                )
            }

            composable("quiz") {
                val viewModel = koinViewModel<QuizViewModel>()

                QuizScreen(
                    viewModel = viewModel,
                    onFinish = {
                        navController.navigate("movies") {
                            popUpTo("quiz") {
                                inclusive = true
                            }
                        }
                    }
                )
            }
        }
    }
}
