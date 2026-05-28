package rs.edu.raf.rma.quiz.repository

import kotlinx.coroutines.flow.Flow
import rs.edu.raf.rma.database.dao.MovieDao
import rs.edu.raf.rma.database.dao.QuizDao
import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.database.entity.QuizStatsEntity
import rs.edu.raf.rma.database.entity.MovieCastEntity

class QuizRepositoryImpl(
    private val quizDao: QuizDao,
    private val movieDao: MovieDao
) : QuizRepository {

    override fun observeStats(): Flow<QuizStatsEntity?> {
        return quizDao.observeStats()
    }

    override suspend fun saveQuizResult(score: Double) {
        val oldStats = quizDao.getStats()

        val newStats = QuizStatsEntity(
            id = 1,
            bestScore = maxOf(oldStats?.bestScore ?: 0.0, score),
            playedCount = (oldStats?.playedCount ?: 0) + 1
        )

        quizDao.upsertStats(newStats)
    }

    override suspend fun getQuizPool(): List<MovieEntity> {
        return movieDao.getMoviesForQuiz()
    }

    override suspend fun getCastForMovie(movieId: String): List<MovieCastEntity> {
        return movieDao.getMovieCast(movieId.hashCode())
    }

    override suspend fun getAllCast(): List<MovieCastEntity> {
        return movieDao.getAllCast()
    }
}