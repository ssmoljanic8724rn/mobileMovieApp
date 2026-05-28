package rs.edu.raf.rma.movies.root


import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.koin.compose.viewmodel.koinViewModel
import rs.edu.raf.rma.core.auth.model.AuthState
import rs.edu.raf.rma.movies.MoviesNavigation
import rs.edu.raf.rma.movies.authscreen.AuthScreen
import rs.edu.raf.rma.movies.authscreen.AuthViewModel

@Composable
fun RootScreen() {
    val rootViewModel = koinViewModel<RootViewModel>()
    val authState by rootViewModel.authState.collectAsState()

    when (authState) {
        is AuthState.Authenticated -> {
            MoviesNavigation(startDestination = "movies")
        }

        AuthState.Unauthenticated -> {
            val authViewModel = koinViewModel<AuthViewModel>()
            AuthScreen(viewModel = authViewModel)
        }
    }
}