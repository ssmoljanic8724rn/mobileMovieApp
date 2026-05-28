package rs.edu.raf.rma.quiz.repository

import kotlinx.coroutines.flow.Flow
import rs.edu.raf.rma.database.entity.MovieCastEntity
import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.database.entity.QuizStatsEntity

interface QuizRepository {

    fun observeStats(): Flow<QuizStatsEntity?>

    suspend fun saveQuizResult(score: Double)

    suspend fun getQuizPool(): List<MovieEntity>

    suspend fun getCastForMovie(movieId: String): List<MovieCastEntity>

    suspend fun getAllCast(): List<MovieCastEntity>
}