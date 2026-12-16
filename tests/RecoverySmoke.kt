import cl.deepsource.horas.feature.auth.domain.RecoveryRules
fun main() {
 val c=RecoveryRules.generate(); check(c.length==32); check(c!=RecoveryRules.generate()); val d=RecoveryRules.digest(c); check(c!=d); check(RecoveryRules.matches(c,d)); check(RecoveryRules.matches(" $c ",d)); check(!RecoveryRules.matches(RecoveryRules.generate(),d)); check(!RecoveryRules.matches(c,null)); check(!RecoveryRules.matches("",d)); check(!RecoveryRules.validPassword("1234567")); check(RecoveryRules.validPassword("12345678")); check(RecoveryRules.validPassword("a".repeat(128))); check(!RecoveryRules.validPassword("a".repeat(129))); println("12 comprobaciones de reglas de recuperación OK")
}
