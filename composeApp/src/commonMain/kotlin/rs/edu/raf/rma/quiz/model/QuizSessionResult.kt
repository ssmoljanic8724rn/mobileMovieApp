package rs.edu.raf.rma.quiz.model

data class QuizSessionResult(
    val score: Double,
    val correctAnswers: Int,
    val wrongAnswers: Int,
    val usedTimeSeconds: Int
)