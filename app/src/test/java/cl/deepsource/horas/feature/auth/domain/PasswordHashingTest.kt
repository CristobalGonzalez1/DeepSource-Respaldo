package cl.deepsource.horas.feature.auth.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class PasswordHashingTest {
    @Test fun hashMatchesLegacyPbkdf2Sha256() {
        val salt = ByteArray(16) { it.toByte() }
        val password = "RecuperacionDePrueba2026!"
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        val expected = try {
            Base64.getEncoder().encodeToString(
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded)
        } finally { spec.clearPassword() }
        assertEquals(expected, PasswordHashing.hash(password, salt))
    }

    @Test fun differentSaltsProduceDifferentHashes() {
        val saltA = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB = ByteArray(16).also { SecureRandom().nextBytes(it) }
        assertNotEquals(PasswordHashing.hash("UnaClaveSegura!", saltA),
            PasswordHashing.hash("UnaClaveSegura!", saltB))
    }
}
