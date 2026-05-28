package rs.edu.raf.rma.database.di

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import org.koin.dsl.module
import rs.edu.raf.rma.database.AppDatabase
import java.io.File

actual fun databaseModule() = module {

    single<AppDatabase> {

        val dbFile = File(
            System.getProperty("user.home"),
            ".showtime/movies.db"
        )

        Room.databaseBuilder<AppDatabase>(
            name = dbFile.absolutePath
        )
            .setDriver(BundledSQLiteDriver())
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    single {
        get<AppDatabase>().movieDao()
    }

    single {
        get<AppDatabase>().quizDao()
    }
}