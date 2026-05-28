package rs.edu.raf.rma.quiz

import rs.edu.raf.rma.quiz.model.QuizQuestion
import rs.edu.raf.rma.quiz.model.QuizSessionResult

interface QuizContract {

    data class UiState(
        val questions: List<QuizQuestion> = emptyList(),
        val currentQuestionIndex: Int = 0,
        val selectedAnswerIndex: Int? = null,
        val correctAnswers: Int = 0,
        val wrongAnswers: Int = 0,
        val timeLeftSeconds: Int = 60,
        val isLoading: Boolean = true,
        val error: Throwable? = null,
        val isFinished: Boolean = false,
        val result: QuizSessionResult? = null,
        val imageBaseUrl: String = ""
    ) {
        val currentQuestion: QuizQuestion?
            get() = questions.getOrNull(currentQuestionIndex)
    }

    sealed class Event {
        data class AnswerClicked(val answerIndex: Int) : Event()
        data object AbandonQuiz : Event()
    }
}