package rs.edu.raf.rma.movies.authscreen

interface AuthContract {

    data class UiState(
        val fullName: String = "",
        val username: String = "",
        val password: String = "",
        val isSignupMode: Boolean = false,
        val isLoading: Boolean = false,
        val error: Throwable? = null
    )

    sealed class Event {
        data class FullNameChanged(val value: String) : Event()
        data class UsernameChanged(val value: String) : Event()
        data class PasswordChanged(val value: String) : Event()
        data object ToggleMode : Event()
        data object Submit : Event()
    }
}