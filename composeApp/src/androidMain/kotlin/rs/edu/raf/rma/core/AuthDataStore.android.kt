package rs.edu.raf.rma.core.auth

import android.content.Context
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.File

actual fun createAuthDataStorePath(): String {
    return AuthDataStorePathProvider.path
}

object AuthDataStorePathProvider : KoinComponent {

    private val context: Context by inject()

    val path: String
        get() = File(
            context.filesDir,
            "auth_data.json"
        ).absolutePath
}