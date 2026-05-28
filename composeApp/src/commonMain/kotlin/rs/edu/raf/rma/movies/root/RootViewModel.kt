package rs.edu.raf.rma.movies.root

import androidx.lifecycle.ViewModel
import rs.edu.raf.rma.core.auth.repository.AuthRepository

class RootViewModel(
    authRepository: AuthRepository
) : ViewModel() {
    val authState = authRepository.authState
}