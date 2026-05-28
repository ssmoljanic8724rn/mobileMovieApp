package rs.edu.raf.rma.quiz.generator

import rs.edu.raf.rma.database.entity.MovieCastEntity
import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.quiz.model.QuizAnswer
import rs.edu.raf.rma.quiz.model.QuizQuestion
import rs.edu.raf.rma.quiz.model.QuizQuestionType
import kotlin.random.Random

class QuizGenerator {

    suspend fun generateQuestions(
        movies: List<MovieEntity>,
        getCastForMovie: suspend (String) -> List<MovieCastEntity>,
        getAllCast: suspend () -> List<MovieCastEntity>,
        questionCount: Int = 10
    ): List<QuizQuestion> {
        val usableMovies = movies
            .filter { it.posterPath != null && it.releaseDate != null }
            .distinctBy { it.imdbId }
            .shuffled()

        if (usableMovies.size < 10) {
            return emptyList()
        }

        val allCast = getAllCast()

        val questionTypes = buildList {
            repeat(4) { add(QuizQuestionType.GUESS_MOVIE) }
            repeat(3) { add(QuizQuestionType.GUESS_YEAR) }
            repeat(3) { add(QuizQuestionType.GUESS_LEAD_ACTOR) }
        }.shuffled()

        val questions = mutableListOf<QuizQuestion>()
        var movieIndex = 0

        while (questions.size < questionCount && movieIndex < usableMovies.size) {
            val movie = usableMovies[movieIndex]
            val type = questionTypes[questions.size]
            movieIndex++

            val question = when (type) {
                QuizQuestionType.GUESS_MOVIE -> {
                    generateGuessMovieQuestion(movie, usableMovies)
                }

                QuizQuestionType.GUESS_YEAR -> {
                    generateGuessYearQuestion(movie)
                }

                QuizQuestionType.GUESS_LEAD_ACTOR -> {
                    generateGuessLeadActorQuestion(
                        movie = movie,
                        movieCast = getCastForMovie(movie.imdbId),
                        allCast = allCast
                    ) ?: generateGuessMovieQuestion(movie, usableMovies)
                }
            }

            if (question != null) {
                questions.add(question)
            }
        }

        return questions
    }

    private fun generateGuessMovieQuestion(
        correctMovie: MovieEntity,
        allMovies: List<MovieEntity>
    ): QuizQuestion {
        val wrongAnswers = allMovies
            .filter { it.imdbId != correctMovie.imdbId }
            .shuffled()
            .take(3)
            .map {
                QuizAnswer(
                    text = it.title,
                    isCorrect = false
                )
            }

        val answers = (
                wrongAnswers + QuizAnswer(
                    text = correctMovie.title,
                    isCorrect = true
                )
                ).shuffled()

        return QuizQuestion(
            type = QuizQuestionType.GUESS_MOVIE,
            movieId = correctMovie.imdbId,
            title = "Guess the movie",
            imagePath = correctMovie.posterPath,
            answers = answers
        )
    }

    private fun generateGuessYearQuestion(
        movie: MovieEntity
    ): QuizQuestion {
        val correctYear = movie.releaseDate
            ?.take(4)
            ?.toIntOrNull()
            ?: return generateFallbackYearQuestion(movie)

        val wrongYears = buildSet {
            while (size < 3) {
                val offset = Random.nextInt(-10, 11)

                if (offset != 0) {
                    add(correctYear + offset)
                }
            }
        }

        val answers = (
                wrongYears.map {
                    QuizAnswer(
                        text = it.toString(),
                        isCorrect = false
                    )
                } + QuizAnswer(
                    text = correctYear.toString(),
                    isCorrect = true
                )
                ).shuffled()

        return QuizQuestion(
            type = QuizQuestionType.GUESS_YEAR,
            movieId = movie.imdbId,
            title = "Which year was ${movie.title} released?",
            imagePath = movie.posterPath,
            answers = answers
        )
    }

    private fun generateFallbackYearQuestion(movie: MovieEntity): QuizQuestion {
        return QuizQuestion(
            type = QuizQuestionType.GUESS_YEAR,
            movieId = movie.imdbId,
            title = "Which year was ${movie.title} released?",
            imagePath = movie.posterPath,
            answers = emptyList()
        )
    }

    private fun generateGuessLeadActorQuestion(
        movie: MovieEntity,
        movieCast: List<MovieCastEntity>,
        allCast: List<MovieCastEntity>
    ): QuizQuestion? {
        val correctActor = movieCast.firstOrNull()
            ?: return null

        val wrongActors = allCast
            .filter { it.personImdbId != correctActor.personImdbId }
            .distinctBy { it.personImdbId }
            .shuffled()
            .take(3)

        if (wrongActors.size < 3) return null

        val answers = (
                wrongActors.map {
                    QuizAnswer(
                        text = it.name,
                        isCorrect = false
                    )
                } + QuizAnswer(
                    text = correctActor.name,
                    isCorrect = true
                )
                ).shuffled()

        return QuizQuestion(
            type = QuizQuestionType.GUESS_LEAD_ACTOR,
            movieId = movie.imdbId,
            title = "Who is one of the lead actors in ${movie.title}?",
            imagePath = movie.posterPath,
            answers = answers
        )
    }
}