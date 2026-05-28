package rs.edu.raf.rma.movies.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import rs.edu.raf.rma.movies.favorites.FavoritesViewModel
import rs.edu.raf.rma.movies.firstScreen.MoviesListViewModel
import rs.edu.raf.rma.movies.moviedetails.MovieDetailsViewModel
import rs.edu.raf.rma.movies.profile.ProfileViewModel

import rs.edu.raf.rma.movies.repository.MoviesRepoImpl
import rs.edu.raf.rma.movies.repository.MoviesRepository
import rs.edu.raf.rma.movies.watchlist.WatchlistViewModel
import rs.edu.raf.rma.quiz.QuizViewModel
import rs.edu.raf.rma.quiz.generator.QuizGenerator
import rs.edu.raf.rma.quiz.repository.QuizRepository
import rs.edu.raf.rma.quiz.repository.QuizRepositoryImpl


val moviesModule = module {
    single<MoviesRepository> {
        MoviesRepoImpl(
            api = get(),
            movieDao = get()
        )
    }

    single<QuizRepository> {
        QuizRepositoryImpl(
            quizDao = get(),
            movieDao = get()
        )
    }

    single {
        QuizGenerator()
    }

    viewModelOf(::MoviesListViewModel)
    viewModelOf(::MovieDetailsViewModel)
    viewModelOf(::FavoritesViewModel)
    viewModelOf(::WatchlistViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::QuizViewModel)

}