package cl.deepsource.horas.feature.auth.presentation.forgot

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material3.Text
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.deepsource.horas.core.ui.components.DsFormScaffold
import cl.deepsource.horas.core.ui.components.DsPrimaryButton
import cl.deepsource.horas.core.ui.components.DsTextField
import cl.deepsource.horas.core.ui.theme.DsError
import cl.deepsource.horas.core.ui.theme.DsSuccess

@Composable
fun ForgotPasswordRoute(onBack: () -> Unit, viewModel: ForgotPasswordViewModel = viewModel(factory = ForgotPasswordViewModel.Factory)) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    DsFormScaffold(title = "Recuperar contraseña", subtitle = "Usa el código de un solo uso generado previamente en Mi perfil. No se envía correo.", onBack = onBack) {
        if (s.success) {
            Text("Contraseña actualizada. Inicia sesión con la nueva clave.", color = DsSuccess)
            DsPrimaryButton("Volver al inicio de sesión", onBack)
        } else {
            DsTextField(s.email, { v -> viewModel.edit { it.copy(email = v) } }, "Correo", enabled = !s.isLoading)
            DsTextField(s.code, { v -> viewModel.edit { it.copy(code = v) } }, "Código de recuperación", enabled = !s.isLoading, visualTransformation = PasswordVisualTransformation())
            DsTextField(s.password, { v -> viewModel.edit { it.copy(password = v) } }, "Nueva contraseña", enabled = !s.isLoading, visualTransformation = PasswordVisualTransformation())
            DsTextField(s.confirm, { v -> viewModel.edit { it.copy(confirm = v) } }, "Confirmar contraseña", enabled = !s.isLoading, visualTransformation = PasswordVisualTransformation())
            s.error?.let { Text(it, color = DsError) }
            DsPrimaryButton("Cambiar contraseña", viewModel::onSubmit, loading = s.isLoading)
        }
    }
}
