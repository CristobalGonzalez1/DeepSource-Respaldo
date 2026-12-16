package cl.deepsource.horas.feature.auth.domain

/** Reglas de permisos locales de la demostración EFT. El backend debe autorizar por separado en producción. */
object RolePermissions {
    fun canManageAssignments(user: User?): Boolean = user?.role in setOf(UserRole.ADMIN, UserRole.SUPERVISOR)
    fun canManageUsers(user: User?): Boolean = user?.role == UserRole.ADMIN
    fun canRecordHours(user: User?): Boolean = user?.role in setOf(UserRole.ADMIN, UserRole.SUPERVISOR, UserRole.EMPLOYEE, UserRole.NORMAL)
    fun canViewReports(user: User?): Boolean = user != null
    fun label(role: UserRole): String = when (role) {
        UserRole.ADMIN -> "Administrador"
        UserRole.SUPERVISOR -> "Supervisor"
        UserRole.EMPLOYEE, UserRole.NORMAL -> "Colaborador"
        UserRole.VIEWER -> "Consultor (solo lectura)"
    }
}
