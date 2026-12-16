package cl.deepsource.horas.feature.auth.domain

import org.junit.Assert.*
import org.junit.Test

class RolePermissionsTest {
    private fun user(role: UserRole) = User("id", "Test", "test@example.cl", role = role)

    @Test fun permissionsByRole() {
        assertTrue(RolePermissions.canManageAssignments(user(UserRole.ADMIN)))
        assertTrue(RolePermissions.canManageAssignments(user(UserRole.SUPERVISOR)))
        assertFalse(RolePermissions.canManageAssignments(user(UserRole.EMPLOYEE)))
        assertFalse(RolePermissions.canManageAssignments(user(UserRole.VIEWER)))
        assertTrue(RolePermissions.canManageUsers(user(UserRole.ADMIN)))
        assertFalse(RolePermissions.canManageUsers(user(UserRole.SUPERVISOR)))
        assertTrue(RolePermissions.canRecordHours(user(UserRole.EMPLOYEE)))
        assertFalse(RolePermissions.canRecordHours(user(UserRole.VIEWER)))
        assertFalse(RolePermissions.canViewReports(null))
        assertTrue(RolePermissions.canViewReports(user(UserRole.VIEWER)))
    }
}
