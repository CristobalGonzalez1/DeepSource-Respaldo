package cl.deepsource.horas.feature.auth.domain

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

object RecoveryRules {
    fun generate(): String = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(24).also { SecureRandom().nextBytes(it) })
    fun digest(code: String): String = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(code.trim().toByteArray(Charsets.UTF_8)))
    fun matches(code: String, expected: String?): Boolean = expected != null && code.trim().length == 32 && MessageDigest.isEqual(digest(code).toByteArray(), expected.toByteArray())
    fun validPassword(password: String): Boolean = password.length in 8..128
}
