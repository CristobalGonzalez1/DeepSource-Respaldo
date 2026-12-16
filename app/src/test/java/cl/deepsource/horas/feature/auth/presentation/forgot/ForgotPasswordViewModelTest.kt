package cl.deepsource.horas.feature.auth.presentation.forgot

import cl.deepsource.horas.core.util.Validators
import cl.deepsource.horas.feature.auth.domain.AuthRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class ForgotPasswordViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val auth = mockk<AuthRepository>()
    @Before fun setup() {
        Dispatchers.setMain(dispatcher)
        mockkObject(Validators)
        every { Validators.email(any()) } returns null
    }
    @After fun cleanup() { unmockkObject(Validators); Dispatchers.resetMain() }
    private fun form(vm: ForgotPasswordViewModel, confirm: String = "NewPassword123") {
        vm.edit { it.copy(email = "test@example.com", code = "a".repeat(32), password = "NewPassword123", confirm = confirm) }
    }
    @Test fun rejectsMismatchWithoutCallingRepository() = runTest(dispatcher) {
        val vm = ForgotPasswordViewModel(auth)
        form(vm, "different")
        vm.onSubmit()
        assertNotNull(vm.state.value.error)
        coVerify(exactly = 0) { auth.resetPassword(any(), any(), any()) }
    }
    @Test fun clearsSecretsOnSuccessfulReset() = runTest(dispatcher) {
        coEvery { auth.resetPassword(any(), any(), any()) } returns Result.success(Unit)
        val vm = ForgotPasswordViewModel(auth)
        form(vm); vm.onSubmit(); advanceUntilIdle()
        assertTrue(vm.state.value.success)
        assertEquals("", vm.state.value.password)
        assertEquals("", vm.state.value.code)
        assertFalse(vm.state.value.isLoading)
        coVerify(exactly = 1) { auth.resetPassword("test@example.com", "a".repeat(32), "NewPassword123") }
    }
    @Test fun displaysRepositoryFailure() = runTest(dispatcher) {
        coEvery { auth.resetPassword(any(), any(), any()) } returns Result.failure(IllegalArgumentException("Código inválido"))
        val vm = ForgotPasswordViewModel(auth)
        form(vm); vm.onSubmit(); advanceUntilIdle()
        assertFalse(vm.state.value.success)
        assertEquals("Código inválido", vm.state.value.error)
        assertFalse(vm.state.value.isLoading)
    }
}
