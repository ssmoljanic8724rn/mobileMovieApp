package rs.edu.raf.rma.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import rs.edu.raf.rma.database.dao.MovieDao
import rs.edu.raf.rma.database.dao.QuizDao
import rs.edu.raf.rma.database.entity.MovieDetailsEntity
import rs.edu.raf.rma.database.entity.MovieEntity
import rs.edu.raf.rma.database.entity.QuizStatsEntity
import rs.edu.raf.rma.database.entity.MovieCastEntity

@Database(
    entities = [
        MovieEntity::class,
        MovieDetailsEntity::class,
        QuizStatsEntity::class,
        MovieCastEntity::class
               ],
    version = 5,
    exportSchema = true
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun quizDao(): QuizDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

fun buildAppDatabase(
    builder: RoomDatabase.Builder<AppDatabase>
): AppDatabase {
    return builder
        .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}