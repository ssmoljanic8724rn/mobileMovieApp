package rs.edu.raf.rma.movies.authscreen


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch
import rs.edu.raf.rma.core.auth.repository.AuthRepository

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthContract.UiState())
    val state = _state.asStateFlow()

    private fun setState(
        reducer: AuthContract.UiState.() -> AuthContract.UiState
    ) {
        _state.getAndUpdate(reducer)
    }

    fun onEvent(event: AuthContract.Event) {
        when (event) {
            is AuthContract.Event.FullNameChanged -> {
                setState { copy(fullName = event.value) }
            }

            is AuthContract.Event.UsernameChanged -> {
                setState { copy(username = event.value) }
            }

            is AuthContract.Event.PasswordChanged -> {
                setState { copy(password = event.value) }
            }

            AuthContract.Event.ToggleMode -> {
                setState {
                    copy(
                        isSignupMode = !isSignupMode,
                        error = null
                    )
                }
            }

            AuthContract.Event.Submit -> {
                submit()
            }
        }
    }

    private fun submit() {
        val currentState = state.value

        viewModelScope.launch {
            setState {
                copy(
                    isLoading = true,
                    error = null
                )
            }

            runCatching {
                if (currentState.isSignupMode) {
                    authRepository.signup(
                        fullName = currentState.fullName,
                        username = currentState.username,
                        password = currentState.password
                    )
                } else {
                    authRepository.login(
                        username = currentState.username,
                        password = currentState.password
                    )
                }
            }.onFailure { throwable ->
                setState {
                    copy(error = throwable)
                }
            }

            setState {
                copy(isLoading = false)
            }
        }
    }
}