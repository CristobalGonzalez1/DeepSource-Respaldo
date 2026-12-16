package cl.deepsource.horas.feature.auth.presentation.forgot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.deepsource.horas.appContainer
import cl.deepsource.horas.feature.auth.domain.AuthRepository
import cl.deepsource.horas.feature.auth.domain.RecoveryRules
import cl.deepsource.horas.core.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ForgotPasswordUiState(val email: String = "", val code: String = "", val password: String = "", val confirm: String = "", val isLoading: Boolean = false, val error: String? = null, val success: Boolean = false)
class ForgotPasswordViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(ForgotPasswordUiState())
    val state = _state.asStateFlow()
    fun edit(change: (ForgotPasswordUiState) -> ForgotPasswordUiState) { _state.update { change(it).copy(error = null) } }
    fun onSubmit() {
        val s = _state.value
        if (s.isLoading || s.success) return
        val problem = when {
            Validators.email(s.email) != null -> "Correo inválido"
            s.code.trim().length != 32 -> "Ingresa el código de recuperación de 32 caracteres"
            !RecoveryRules.validPassword(s.password) -> "Contraseña de 8 a 128 caracteres"
            s.password != s.confirm -> "Las contraseñas no coinciden"
            else -> null
        }
        if (problem != null) { _state.update { it.copy(error = problem) }; return }
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val result = authRepository.resetPassword(s.email, s.code, s.password)
            _state.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message, success = result.isSuccess, password = "", confirm = "", code = if (result.isSuccess) "" else it.code) }
        }
    }
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory { initializer { ForgotPasswordViewModel(appContainer().authRepository) } }
    }
}
