package cl.deepsource.horas.feature.auth.data

import android.content.Context
import cl.deepsource.horas.feature.auth.domain.AccessRequest
import cl.deepsource.horas.feature.auth.domain.AuthRepository
import cl.deepsource.horas.feature.auth.domain.GoogleAccount
import cl.deepsource.horas.feature.auth.domain.User
import cl.deepsource.horas.feature.auth.domain.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import kotlinx.coroutines.sync.withLock
import cl.deepsource.horas.feature.auth.domain.RecoveryRules
import cl.deepsource.horas.feature.auth.domain.PasswordHashing
import java.security.SecureRandom
import java.util.Base64

/**
 * [V9/SESION] Autenticación de DEMOSTRACIÓN persistente.
 * Guarda solo la identidad/perfil y el origen de sesión en preferencias privadas:
 * NO almacena claves ni tokens, ni constituye una autenticación segura de producción.
 * La sesión vuelve después de cerrar la app / reiniciar Android, hasta Cerrar sesión.
 */
class FakeAuthRepository(context: Context) : AuthRepository {
    private val prefs = context.applicationContext.getSharedPreferences(
        "deepsource_demo_session_v9", Context.MODE_PRIVATE
    )

    // La restauración es sincrónica: NavHost obtiene la sesión ANTES de elegir su pantalla inicial.
    private val _currentUser = MutableStateFlow(restoreSavedUser())
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    override suspend fun signInWithEmail(email: String, password: String, rememberSession: Boolean): Result<User> {
        delay(FAKE_LATENCY_MS)
        // V9: permanecer conectado es obligatorio en la demo, independientemente del antiguo checkbox.
        val normalized = email.trim().lowercase(Locale.ROOT)
        if (!validPassword(normalized, password)) return Result.failure(IllegalArgumentException("Credenciales incorrectas"))
        val user = demoUser(normalized)?.let { it.copy(name = prefs.getString("profile_$normalized", null) ?: it.name) } ?: return Result.failure(IllegalArgumentException("Cuenta inválida"))
        if (!prefs.edit().putString(KEY_PROVIDER, PROVIDER_DEMO)
                .putString(KEY_EMAIL, normalized)
                .putString(KEY_NAME, user.name).remove(KEY_AVATAR).commit()) {
            return Result.failure(IllegalStateException("No se pudo guardar la sesión"))
        }
        _currentUser.value = user
        return Result.success(user)
    }

    override suspend fun signInWithGoogle(account: GoogleAccount): Result<User> {
        delay(FAKE_LATENCY_MS)
        val email = account.email.trim()
        if (email.isBlank()) return Result.failure(IllegalArgumentException("Correo Google vacío"))
        val user = User(
            id = email, name = account.displayName.ifBlank { email.substringBefore('@') },
            email = email, avatarUrl = account.photoUrl, role = UserRole.NORMAL
        )
        // Google permanece con rol NORMAL; nunca obtiene permisos ADMIN por coincidir el correo.
        if (!prefs.edit().putString(KEY_PROVIDER, PROVIDER_GOOGLE)
                .putString(KEY_EMAIL, user.email).putString(KEY_NAME, user.name)
                .putString(KEY_AVATAR, user.avatarUrl).commit()) {
            return Result.failure(IllegalStateException("No se pudo guardar la sesión"))
        }
        _currentUser.value = user
        return Result.success(user)
    }

    // Recuperación local: código aleatorio de un solo uso, emitido con sesión y contraseña.
    private val recoveryLock = kotlinx.coroutines.sync.Mutex()
    private fun validPassword(email: String, password: String): Boolean {
        if (prefs.contains("member_${email}_salt")) return matchesLocalPassword(email, password)
        return when (email) {
            ADMIN_EMAIL -> password == "admin123"
            NORMAL_EMAIL -> password == "123456"
            SUPERVISOR_EMAIL -> password == "super123"
            VIEWER_EMAIL -> password == "viewer123"
            else -> false
        }
    }
    override suspend fun generateRecoveryCode(password: String): Result<String> =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            recoveryLock.withLock {
                runCatching {
                    val user = requireNotNull(_currentUser.value) { "Sin sesión" }
                    require(prefs.getString(KEY_PROVIDER, null) == PROVIDER_DEMO && validPassword(user.email, password)) { "Contraseña incorrecta o cuenta Google" }
                    val code = RecoveryRules.generate()
                    check(prefs.edit().putString("recovery_${user.email}", RecoveryRules.digest(code)).commit()) { "No se pudo guardar el código" }
                    code
                }
            }
        }
    override suspend fun resetPassword(email: String, code: String, password: String): Result<Unit> =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            recoveryLock.withLock {
                runCatching {
                    val normalized = email.trim().lowercase(Locale.ROOT)
                    require(RecoveryRules.validPassword(password)) { "Contraseña de 8 a 128 caracteres" }
                    val saved = prefs.getString("recovery_$normalized", null)
                    require(RecoveryRules.matches(code, saved)) { "Correo o código de recuperación incorrecto" }
                    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
                    check(prefs.edit().putString("member_${normalized}_salt", Base64.getEncoder().encodeToString(salt))
                        .putString("member_${normalized}_hash", passwordHash(password, salt))
                        .remove("recovery_$normalized").commit()) { "No se pudo cambiar la contraseña" }
                }
            }
        }

    override suspend fun requestAccess(request: AccessRequest): Result<Unit> {
        delay(FAKE_LATENCY_MS)
        val email = request.email.trim().lowercase(Locale.ROOT)
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches())
            return Result.failure(IllegalArgumentException("Correo inválido"))
        if (request.fullName.trim().length !in 3..70 || !RecoveryRules.validPassword(request.password))
            return Result.failure(IllegalArgumentException("Nombre o contraseña inválidos (mínimo 8 caracteres)"))
        if (demoUser(email) != null || prefs.contains("member_" + email + "_salt"))
            return Result.failure(IllegalArgumentException("El correo ya está registrado"))
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val encoded = Base64.getEncoder().encodeToString(salt)
        val hash = passwordHash(request.password, salt)
        if (!prefs.edit().putString("member_" + email + "_salt", encoded)
                .putString("member_" + email + "_hash", hash)
                .putString("member_" + email + "_name", request.fullName.trim()).commit()) {
            return Result.failure(IllegalStateException("No se pudo crear la cuenta local"))
        }
        return Result.success(Unit)
    }

    override suspend fun updateProfile(displayName: String): Result<User> {
        val current = _currentUser.value ?: return Result.failure(IllegalStateException("Sin sesión"))
        val clean = displayName.trim()
        if (clean.length !in 3..70) return Result.failure(IllegalArgumentException("Nombre entre 3 y 70 caracteres"))
        val saved = prefs.edit().putString(KEY_NAME, clean).putString("profile_${current.email}", clean)
        if (prefs.getString(KEY_PROVIDER, null) == PROVIDER_DEMO && current.email !in listOf(ADMIN_EMAIL,NORMAL_EMAIL,SUPERVISOR_EMAIL,VIEWER_EMAIL)) {
            saved.putString("member_" + current.email + "_name", clean)
        }
        if (!saved.commit()) return Result.failure(IllegalStateException("No se pudo actualizar"))
        val updated = current.copy(name = clean)
        _currentUser.value = updated
        return Result.success(updated)
    }

    private fun passwordHash(password: String, salt: ByteArray): String {
        return PasswordHashing.hash(password, salt)
    }

    private fun matchesLocalPassword(email: String, password: String): Boolean {
        val salt = prefs.getString("member_" + email + "_salt", null) ?: return false
        val expected = prefs.getString("member_" + email + "_hash", null) ?: return false
        return try {
            java.security.MessageDigest.isEqual(Base64.getDecoder().decode(expected),
                Base64.getDecoder().decode(passwordHash(password, Base64.getDecoder().decode(salt))))
        } catch (_: IllegalArgumentException) { false }
    }

    override fun signOut() {
        // commit() inmediato, antes de borrar el estado observable y regresar a Login.
        // Solo se cierra sesión: las cuentas locales registradas no se eliminan.
        prefs.edit().remove(KEY_PROVIDER).remove(KEY_EMAIL).remove(KEY_NAME).remove(KEY_AVATAR).commit()
        _currentUser.value = null
    }

    private fun restoreSavedUser(): User? {
        val email = prefs.getString(KEY_EMAIL, null)?.trim().orEmpty()
        return when (prefs.getString(KEY_PROVIDER, null)) {
            PROVIDER_DEMO -> demoUser(email.lowercase(Locale.ROOT))?.let { user ->
                user.copy(name = prefs.getString(KEY_NAME, null)?.takeIf(String::isNotBlank) ?: user.name)
            }
            PROVIDER_GOOGLE -> if (email.isBlank()) null else User(
                id = email, email = email,
                name = prefs.getString(KEY_NAME, null)?.takeIf { it.isNotBlank() }
                    ?: email.substringBefore('@'),
                avatarUrl = prefs.getString(KEY_AVATAR, null),
                role = UserRole.NORMAL
            )
            else -> null
        }
    }

    private fun demoUser(email: String): User? = when (email) {
        ADMIN_EMAIL -> User(id = email, email = email, name = "Administrador Demo", role = UserRole.ADMIN)
        NORMAL_EMAIL -> User(id = email, email = email, name = "Usuario Demo", role = UserRole.NORMAL)
        SUPERVISOR_EMAIL -> User(id = email, email = email, name = "Supervisor Demo", role = UserRole.SUPERVISOR)
        VIEWER_EMAIL -> User(id = email, email = email, name = "Consultor Demo", role = UserRole.VIEWER)
        else -> prefs.getString("member_" + email + "_name", null)?.let { name ->
            User(id = email, email = email, name = name, role = UserRole.EMPLOYEE)
        }
    }

    private companion object {
        const val ADMIN_EMAIL = "admin@deepsource.cl"
        const val NORMAL_EMAIL = "demo@deepsource.cl"
        const val SUPERVISOR_EMAIL = "supervisor@deepsource.cl"
        const val VIEWER_EMAIL = "consulta@deepsource.cl"
        const val PROVIDER_DEMO = "demo"
        const val PROVIDER_GOOGLE = "google_demo"
        const val KEY_PROVIDER = "provider"
        const val KEY_EMAIL = "email"
        const val KEY_NAME = "name"
        const val KEY_AVATAR = "avatar"
        const val FAKE_LATENCY_MS = 800L
    }
}
