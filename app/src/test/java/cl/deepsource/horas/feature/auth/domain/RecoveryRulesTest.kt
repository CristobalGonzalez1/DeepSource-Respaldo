package cl.deepsource.horas.feature.auth.domain
import org.junit.Assert.*
import org.junit.Test
class RecoveryRulesTest {
    @Test fun codesAreRandomAndRecognized() {
        val code = RecoveryRules.generate()
        assertEquals(32, code.length)
        assertNotEquals(code, RecoveryRules.generate())
        val digest = RecoveryRules.digest(code)
        assertNotEquals(code, digest)
        assertTrue(RecoveryRules.matches(code, digest))
        assertTrue(RecoveryRules.matches(" $code ", digest))
        assertFalse(RecoveryRules.matches(RecoveryRules.generate(), digest))
        assertFalse(RecoveryRules.matches(code, null))
        assertFalse(RecoveryRules.matches("", digest))
    }
    @Test fun passwordBounds() {
        assertFalse(RecoveryRules.validPassword("1234567"))
        assertTrue(RecoveryRules.validPassword("12345678"))
        assertTrue(RecoveryRules.validPassword("a".repeat(128)))
        assertFalse(RecoveryRules.validPassword("a".repeat(129)))
    }
}
