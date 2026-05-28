package rs.edu.raf.rma.quiz.model

data class QuizQuestion(
    val type: QuizQuestionType,
    val movieId: String,
    val title: String,
    val imagePath: String?,
    val answers: List<QuizAnswer>
)