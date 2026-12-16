package cl.deepsource.horas.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.deepsource.horas.R
import cl.deepsource.horas.appContainer
import cl.deepsource.horas.core.ui.components.DsBottomNav
import cl.deepsource.horas.core.ui.components.DsScreenBackground
import cl.deepsource.horas.core.ui.theme.DsBlue
import cl.deepsource.horas.core.ui.theme.DsCyan
import cl.deepsource.horas.core.ui.theme.DsInput
import cl.deepsource.horas.core.ui.theme.DsOutline
import cl.deepsource.horas.core.ui.theme.DsSurface
import cl.deepsource.horas.core.ui.theme.DsTextMuted
import cl.deepsource.horas.core.ui.theme.DsTextPrimary
import cl.deepsource.horas.feature.auth.domain.RolePermissions
import cl.deepsource.horas.navigation.Routes
import cl.deepsource.horas.widget.DeepSourceAppWidget
import kotlinx.coroutines.launch

private val ProfileCardShape = RoundedCornerShape(20.dp)

/** Perfil visual V25: conserva la edición, recuperación local, roles y navegación existentes. */
@Composable
fun ProfileRoute(onNavigate: (String) -> Unit, onSignedOut: () -> Unit) {
    val container = LocalContext.current.appContainer()
    val user by container.authRepository.currentUser.collectAsStateWithLifecycle()
    val projects by container.projectRepository.projects.collectAsStateWithLifecycle()
    val activeTask by container.projectRepository.activeTask.collectAsStateWithLifecycle()
    val isAdmin = RolePermissions.canManageAssignments(user)
    val scope = rememberCoroutineScope()
    var profileName by remember(user?.id) { mutableStateOf(user?.name.orEmpty()) }
    var profileMessage by remember(user?.id) { mutableStateOf("") }
    var profileBusy by remember(user?.id) { mutableStateOf(false) }
    var recoveryPassword by remember(user?.id) { mutableStateOf("") }
    var recoveryCode by remember(user?.id) { mutableStateOf("") }
    var recoveryMessage by remember(user?.id) { mutableStateOf("") }
    var recoveryBusy by remember(user?.id) { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    DsScreenBackground {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Marca de esta pantalla en una línea; no modifica los encabezados de otras vistas.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.deepsource_logo_light),
                        contentDescription = "Logotipo DeepSource",
                        modifier = Modifier.size(39.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("DeepSource", fontWeight = FontWeight.Bold, color = Color.White,
                        fontSize = 23.sp, maxLines = 1)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = DsCyan,
                        modifier = Modifier.size(27.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Mi perfil", style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold, color = DsTextPrimary)
                }

                ProfileCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape,
                            color = DsCyan.copy(alpha = 0.12f),
                            border = BorderStroke(2.dp, DsCyan),
                            modifier = Modifier.size(61.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.AccountCircle, contentDescription = "Avatar de perfil",
                                    tint = DsTextPrimary, modifier = Modifier.size(42.dp))
                            }
                        }
                        Spacer(Modifier.width(13.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            ProfileFieldLabel("NOMBRE VISIBLE")
                            Spacer(Modifier.height(4.dp))
                            OutlinedTextField(
                                value = profileName, onValueChange = { profileName = it },
                                singleLine = true, modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = profileTextFieldColors(),
                            )
                        }
                    }
                    Button(
                        onClick = {
                            profileBusy = true
                            scope.launch {
                                try {
                                    container.authRepository.updateProfile(profileName)
                                        .onSuccess { profileMessage = "Perfil actualizado" }
                                        .onFailure { profileMessage = it.message ?: "Error al actualizar" }
                                } finally { profileBusy = false }
                            }
                        },
                        enabled = !profileBusy && profileName.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DsCyan,
                            contentColor = Color(0xFF041126)),
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (profileBusy) "Guardando…" else "Guardar perfil",
                            fontWeight = FontWeight.Bold)
                    }
                    if (profileMessage.isNotBlank()) {
                        Text(profileMessage, color = DsCyan, fontSize = 12.sp)
                    }
                    HorizontalDivider(color = DsOutline)
                    ProfileInfoRow(Icons.Default.Email, "CORREO ELECTRÓNICO", user?.email ?: "—")
                    HorizontalDivider(color = DsOutline)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = DsTextPrimary,
                            modifier = Modifier.size(21.dp))
                        Spacer(Modifier.width(13.dp))
                        Column {
                            ProfileFieldLabel("TIPO DE CUENTA")
                            Spacer(Modifier.height(5.dp))
                            Surface(shape = RoundedCornerShape(50.dp),
                                color = DsCyan.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, DsCyan)) {
                                Text(user?.role?.let(RolePermissions::label) ?: "Sin sesión",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    color = DsCyan, fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp)
                            }
                        }
                    }
                    HorizontalDivider(color = DsOutline)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Folder, contentDescription = null, tint = DsTextPrimary,
                            modifier = Modifier.size(21.dp))
                        Spacer(Modifier.width(13.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            ProfileFieldLabel("PROYECTOS CARGADOS")
                        }
                        Surface(shape = RoundedCornerShape(10.dp),
                            color = DsCyan.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, DsCyan.copy(alpha = 0.55f))) {
                            Text("${projects.size}", color = DsTextPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                        }
                    }
                }

                if (user != null) {
                    ProfileCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = DsCyan.copy(alpha = 0.13f),
                                shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Default.Key, contentDescription = null,
                                    tint = DsCyan, modifier = Modifier.padding(10.dp).size(23.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text("Recuperación de cuenta local", color = DsTextPrimary,
                                fontWeight = FontWeight.Bold, fontSize = 16.sp,
                                modifier = Modifier.weight(1f))
                        }
                        Text("Guarda el código fuera de la app. Generar otro invalida el anterior.",
                            color = DsTextMuted, fontSize = 12.sp, lineHeight = 18.sp)
                        OutlinedTextField(
                            value = recoveryPassword, onValueChange = { recoveryPassword = it },
                            label = { Text("Contraseña actual") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña")
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = profileTextFieldColors(),
                        )
                        Button(
                            enabled = !recoveryBusy && recoveryPassword.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(49.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DsCyan,
                                contentColor = Color(0xFF041126)),
                            onClick = {
                                recoveryBusy = true
                                scope.launch {
                                    try {
                                        container.authRepository.generateRecoveryCode(recoveryPassword)
                                            .onSuccess { recoveryCode = it; recoveryMessage = "Código generado" }
                                            .onFailure { recoveryCode = ""; recoveryMessage = it.message ?: "Error" }
                                    } finally {
                                        recoveryPassword = ""
                                        recoveryBusy = false
                                    }
                                }
                            },
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null,
                                modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(if (recoveryBusy) "Generando…" else "Generar código de recuperación",
                                fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (recoveryMessage.isNotBlank()) {
                            Text(recoveryMessage, color = DsCyan, fontSize = 12.sp)
                        }
                        if (recoveryCode.isNotBlank()) {
                            Text("Guárdalo en un lugar seguro. No se volverá a mostrar.",
                                color = DsTextMuted, fontSize = 12.sp)
                            SelectionContainer {
                                Text(recoveryCode, color = DsTextPrimary,
                                    fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            OutlinedButton(onClick = { recoveryCode = "" }) {
                                Text("Ya lo guardé")
                            }
                        }
                    }
                }

                ProfileAction(
                    icon = Icons.Default.Notifications,
                    title = "Configuración y notificaciones",
                    onClick = { onNavigate(Routes.SETTINGS) },
                )
                if (isAdmin) {
                    ProfileCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null,
                                tint = DsCyan)
                            Spacer(Modifier.width(9.dp))
                            Text("Administración", color = DsTextPrimary,
                                fontWeight = FontWeight.Bold)
                        }
                        Text("Gestión de equipo y asignaciones · solo administrador",
                            color = DsTextMuted, fontSize = 12.sp)
                        OutlinedButton(onClick = { onNavigate(Routes.MANAGER) },
                            modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null,
                                tint = DsCyan)
                            Spacer(Modifier.width(8.dp))
                            Text("Vista de jefe")
                        }
                        OutlinedButton(onClick = { onNavigate(Routes.ASSIGNMENTS) },
                            modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Groups, contentDescription = null, tint = DsCyan)
                            Spacer(Modifier.width(8.dp))
                            Text("Asignaciones del equipo")
                        }
                    }
                }
                ProfileAction(icon = Icons.Default.Logout, title = "Cerrar sesión") {
                    container.authRepository.signOut()
                    DeepSourceAppWidget.sendUpdateBroadcast(container.context)
                    onSignedOut()
                }
                Spacer(Modifier.height(2.dp))
            }
            DsBottomNav(Routes.PROFILE, activeTask != null, onNavigate)
        }
    }
}

@Composable
private fun ProfileCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Surface(
        shape = ProfileCardShape,
        color = DsSurface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, DsBlue.copy(alpha = 0.50f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp), content = content)
    }
}

@Composable
private fun ProfileFieldLabel(title: String) {
    Text(title, color = DsTextMuted, fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.7.sp)
}

@Composable
private fun ProfileInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = DsTextPrimary,
            modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(13.dp))
        Column {
            ProfileFieldLabel(title)
            Spacer(Modifier.height(4.dp))
            Text(value, color = DsTextPrimary, fontSize = 14.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ProfileAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DsSurface.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, DsBlue.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
    ) {
        Row(modifier = Modifier.padding(horizontal = 15.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = DsCyan,
                modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(13.dp))
            Text(title, color = DsTextPrimary,
                fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null,
                tint = DsTextMuted)
        }
    }
}

@Composable
private fun profileTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = DsTextPrimary,
    unfocusedTextColor = DsTextPrimary,
    focusedContainerColor = DsInput,
    unfocusedContainerColor = DsInput,
    focusedBorderColor = DsCyan,
    unfocusedBorderColor = DsOutline,
    focusedLabelColor = DsCyan,
    unfocusedLabelColor = DsTextMuted,
)
