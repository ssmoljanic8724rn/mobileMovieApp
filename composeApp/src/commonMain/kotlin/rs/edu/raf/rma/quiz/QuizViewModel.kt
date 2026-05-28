package rs.edu.raf.rma.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch
import rs.edu.raf.rma.movies.repository.MoviesRepository
import rs.edu.raf.rma.quiz.generator.QuizGenerator
import rs.edu.raf.rma.quiz.model.QuizSessionResult
import rs.edu.raf.rma.quiz.repository.QuizRepository
import kotlin.math.min
import kotlin.math.round

class QuizViewModel(
    private val quizRepository: QuizRepository,
    private val moviesRepository: MoviesRepository,
    private val quizGenerator: QuizGenerator
) : ViewModel() {

    private val _state = MutableStateFlow(QuizContract.UiState())
    val state = _state.asStateFlow()

    private var timerJob: Job? = null

    private fun setState(
        reducer: QuizContract.UiState.() -> QuizContract.UiState
    ) {
        _state.getAndUpdate(reducer)
    }

    init {
        startQuiz()
    }

    private fun startQuiz() {
        viewModelScope.launch {
            setState {
                copy(
                    isLoading = true,
                    error = null
                )
            }

            runCatching {
                val movies = quizRepository.getQuizPool()
                val questions = quizGenerator.generateQuestions(
                    movies = movies,
                    getCastForMovie = { movieId ->
                        quizRepository.getCastForMovie(movieId)
                    },
                    getAllCast = {
                        quizRepository.getAllCast()
                    }
                )
                val imageBaseUrl = moviesRepository.getImageBaseUrl()

                if (questions.isEmpty()) {
                    throw IllegalStateException(
                        "Browse the catalog first to populate your quiz pool."
                    )
                }

                setState {
                    copy(
                        questions = questions,
                        imageBaseUrl = imageBaseUrl,
                        isLoading = false
                    )
                }

                startTimer()
            }.onFailure { throwable ->
                setState {
                    copy(
                        isLoading = false,
                        error = throwable
                    )
                }
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            while (state.value.timeLeftSeconds > 0 && !state.value.isFinished) {
                delay(1000)

                setState {
                    copy(timeLeftSeconds = timeLeftSeconds - 1)
                }
            }

            if (!state.value.isFinished) {
                finishQuiz()
            }
        }
    }

    fun onEvent(event: QuizContract.Event) {
        when (event) {
            is QuizContract.Event.AnswerClicked -> {
                answer(event.answerIndex)
            }

            QuizContract.Event.AbandonQuiz -> {
                timerJob?.cancel()
                setState {
                    copy(isFinished = true)
                }
            }
        }
    }

    private fun answer(answerIndex: Int) {
        val currentState = state.value

        if (currentState.selectedAnswerIndex != null) return

        val question = currentState.currentQuestion ?: return
        val answer = question.answers.getOrNull(answerIndex) ?: return

        setState {
            copy(
                selectedAnswerIndex = answerIndex,
                correctAnswers = if (answer.isCorrect) correctAnswers + 1 else correctAnswers,
                wrongAnswers = if (!answer.isCorrect) wrongAnswers + 1 else wrongAnswers
            )
        }

        viewModelScope.launch {
            delay(700)

            val updatedState = state.value

            if (updatedState.currentQuestionIndex == updatedState.questions.lastIndex) {
                finishQuiz()
            } else {
                setState {
                    copy(
                        currentQuestionIndex = currentQuestionIndex + 1,
                        selectedAnswerIndex = null
                    )
                }
            }
        }
    }

    private fun finishQuiz() {
        timerJob?.cancel()

        val currentState = state.value

        val usedTime = 60 - currentState.timeLeftSeconds
        val score = calculateScore(
            correctAnswers = currentState.correctAnswers,
            timeLeftSeconds = currentState.timeLeftSeconds
        )

        val result = QuizSessionResult(
            score = score,
            correctAnswers = currentState.correctAnswers,
            wrongAnswers = 10 - currentState.correctAnswers,
            usedTimeSeconds = usedTime
        )

        setState {
            copy(
                isFinished = true,
                result = result
            )
        }

        viewModelScope.launch {
            quizRepository.saveQuizResult(score)
        }
    }

    private fun calculateScore(
        correctAnswers: Int,
        timeLeftSeconds: Int
    ): Double {
        val rawScore = correctAnswers * (9 + timeLeftSeconds / 60.0)
        val capped = min(rawScore, 100.0)

        return round(capped * 100) / 100
    }
}