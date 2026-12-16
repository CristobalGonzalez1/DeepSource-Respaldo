package cl.deepsource.horas.feature.auth.domain

import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * PBKDF2-HMAC-SHA256 compatible con el formato de hashes usado en versiones previas.
 * Evita SecretKeyFactory.generateSecret(), que falla en algunos proveedores Android.
 * No cambia sal, iteraciones ni longitud de clave; las contraseñas existentes siguen siendo válidas.
 */
object PasswordHashing {
    private const val ITERATIONS = 120_000
    private const val KEY_BYTES = 32

    fun hash(password: String, salt: ByteArray): String {
        require(salt.size >= 16) { "Sal inválida" }
        val passwordBytes = password.toByteArray(Charsets.UTF_8)
        try {
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(SecretKeySpec(passwordBytes, "HmacSHA256"))
            val output = ByteArray(KEY_BYTES)
            val input = ByteArray(salt.size + 4)
            System.arraycopy(salt, 0, input, 0, salt.size)
            input[input.lastIndex] = 1 // PBKDF2 bloque 1, INT_32_BE(1)
            var u = mac.doFinal(input)
            System.arraycopy(u, 0, output, 0, KEY_BYTES)
            for (i in 2..ITERATIONS) {
                u = mac.doFinal(u)
                for (j in output.indices) output[j] = (output[j].toInt() xor u[j].toInt()).toByte()
            }
            return Base64.getEncoder().encodeToString(output)
        } finally {
            passwordBytes.fill(0)
        }
    }
}
