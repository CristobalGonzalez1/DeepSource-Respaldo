package cl.deepsource.horas.feature.auth.presentation.request

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.deepsource.horas.R
import cl.deepsource.horas.appContainer
import cl.deepsource.horas.core.util.Validators
import cl.deepsource.horas.feature.auth.domain.AccessRequest
import cl.deepsource.horas.feature.auth.domain.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// TODO: obtener la lista de proyectos desde el backend.
// Listado HARDCODEADO para el selector; no viene de un servidor ni de SharedPreferences.
val AvailableProjects = listOf("Portal Cliente AFC", "Automatización QA", "Mesa Operaciones")

// RequestAccessUiState: Nombre, correo, proyecto, validaciones y confirmación de solicitud.
data class RequestAccessUiState(
    val fullName: String = "",
    val email: String = "",
    val project: String = AvailableProjects.first(),
    val password: String = "",
    val passwordError: String? = null,
    @StringRes val nameError: Int? = null,
    @StringRes val emailError: Int? = null,
    @StringRes val generalError: Int? = null,
    val isLoading: Boolean = false,
    val sentTo: String? = null,
)

// RequestAccessViewModel: Gestiona formulario de acceso y remite petición simulada al repositorio.
class RequestAccessViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(RequestAccessUiState())
    val state: StateFlow<RequestAccessUiState> = _state.asStateFlow()

    // onNameChange: Actualiza nombre de solicitante.
    fun onNameChange(v: String) = _state.update { it.copy(fullName = v, nameError = null, sentTo = null) }
    // onEmailChange: Actualiza correo de solicitante.
    fun onEmailChange(v: String) = _state.update { it.copy(email = v, emailError = null, sentTo = null) }
    // onProjectChange: Selecciona opción del menú local de proyectos.
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, passwordError = null, sentTo = null) }
    fun onProjectChange(v: String) = _state.update { it.copy(project = v, sentTo = null) }

    // onSubmit: Valida nombre/correo y llama al envío simulado: no existe API remota.
    fun onSubmit() {
        val current = _state.value
        if (current.isLoading) return
        val nameError = Validators.required(current.fullName)
        val emailError = Validators.email(current.email)
        if (nameError != null || emailError != null || current.password.length < 8) {
            _state.update { it.copy(nameError = nameError, emailError = emailError, passwordError = if (current.password.length < 8) "Mínimo 8 caracteres" else null) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, generalError = null) }
            // Construye objeto de dominio a partir del formulario.
            val request = AccessRequest(current.fullName.trim(), current.email.trim(), current.project, current.password)
            // Llama a función demo: no envía correo ni registro a backend.
            authRepository.requestAccess(request)
                .onSuccess { _state.update { s -> s.copy(sentTo = request.email) } }
                .onFailure { _state.update { s -> s.copy(passwordError = it.message ?: "No se pudo crear la cuenta") } }
            _state.update { it.copy(isLoading = false) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { RequestAccessViewModel(appContainer().authRepository) }
        }
    }
}
