package rs.edu.raf.rma.core.auth

import java.io.File

actual fun createAuthDataStorePath(): String {
    return File(
        System.getProperty("user.home"),
        ".showtime/auth_data.json"
    ).absolutePath
}