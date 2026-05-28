package rs.edu.raf.rma.database.di

import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import rs.edu.raf.rma.database.AppDatabase
import rs.edu.raf.rma.database.buildAppDatabase

actual fun databaseModule() = module {

    single<AppDatabase> {
        val dbFile = androidContext().getDatabasePath("showtime.db")

        buildAppDatabase(
            Room.databaseBuilder<AppDatabase>(
                context = androidContext(),
                name = dbFile.absolutePath
            )
        )
    }

    single {
        get<AppDatabase>().movieDao()
    }

    single {
        get<AppDatabase>().quizDao()
    }
}