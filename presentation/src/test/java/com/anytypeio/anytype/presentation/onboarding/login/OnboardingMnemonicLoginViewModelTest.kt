package com.anytypeio.anytype.presentation.onboarding.login

import com.anytypeio.anytype.core_models.Account
import com.anytypeio.anytype.core_models.AccountStatus
import com.anytypeio.anytype.core_models.exceptions.MigrationFailedException
import com.anytypeio.anytype.domain.auth.interactor.RecoverWallet
import com.anytypeio.anytype.domain.auth.interactor.SaveMnemonic
import com.anytypeio.anytype.domain.auth.interactor.SelectAccount
import com.anytypeio.anytype.domain.auth.interactor.StartLoadingAccounts
import com.anytypeio.anytype.domain.auth.interactor.ObserveAccounts
import com.anytypeio.anytype.domain.auth.interactor.StartAccountResult
import com.anytypeio.anytype.domain.base.Either
import com.anytypeio.anytype.domain.device.PathProvider
import com.anytypeio.anytype.presentation.auth.account.MigrationHelperDelegate
import com.anytypeio.anytype.presentation.onboarding.login.OnboardingMnemonicLoginViewModel.SetupState
import com.anytypeio.anytype.presentation.util.CoroutinesTestRule
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doReturnConsecutively
import org.mockito.kotlin.mock
import org.mockito.kotlin.stub
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions

class OnboardingMnemonicLoginViewModelTest {

    @get:Rule
    val coroutineTestRule = CoroutinesTestRule()

    private val notEnoughSpace = MigrationFailedException.NotEnoughSpace(
        requiredSpaceInBytes = 700L * 1_048_576
    )

    private val recoverWallet: RecoverWallet = mock {
        on { invoke(any(), any(), any()) } doAnswer { succeed(it.arguments[2]) }
    }
    private val saveMnemonic: SaveMnemonic = mock {
        on { invoke(any(), any(), any()) } doAnswer { succeed(it.arguments[2]) }
    }
    private val startLoadingAccounts: StartLoadingAccounts = mock {
        on { invoke(any(), any(), any()) } doAnswer { succeed(it.arguments[2]) }
    }
    private val observeAccounts: ObserveAccounts = mock {
        on { build(anyOrNull()) } doReturn flowOf(Account(id = ACCOUNT_ID))
    }
    private val pathProvider: PathProvider = mock {
        on { providePath() } doReturn "path"
    }
    private val selectAccount: SelectAccount = mock()
    private val migrationDelegate: MigrationHelperDelegate = mock()

    private fun buildViewModel() = OnboardingMnemonicLoginViewModel(
        recoverWallet = recoverWallet,
        convertWallet = mock(),
        saveMnemonic = saveMnemonic,
        pathProvider = pathProvider,
        analytics = mock(),
        startLoadingAccounts = startLoadingAccounts,
        observeAccounts = observeAccounts,
        selectAccount = selectAccount,
        crashReporter = mock(),
        configStorage = mock(),
        localeProvider = mock(),
        debugGoroutines = mock(),
        uriFileProvider = mock(),
        logout = mock(),
        globalSubscriptionManager = mock(),
        debugAccountSelectTrace = mock(),
        migrationDelegate = migrationDelegate
    )

    @Test
    fun `should show the not-enough-space screen when the store migration does not fit on disk`() {
        // given: Account.Select refuses to start, the migration needs 700 MB free
        stubSelectAccount(Either.Left(notEnoughSpace))
        val vm = buildViewModel()

        // when
        vm.onLoginClicked(MNEMONIC)

        // then
        assertEquals(
            expected = SetupState.Migration.NotEnoughSpace(
                account = ACCOUNT_ID,
                requiredSpaceInMegabytes = 700
            ),
            actual = vm.state.value
        )
    }

    @Test
    fun `should select the account again, not migrate it, on retry after freeing space`() {
        // given: the first select has not enough space, the second one fits
        stubSelectAccount(
            Either.Left(notEnoughSpace),
            Either.Right(StartAccountResult("analytics", AccountStatus.Active))
        )
        val vm = buildViewModel()
        vm.onLoginClicked(MNEMONIC)

        // when
        vm.onRetryAfterFreeingSpaceClicked(ACCOUNT_ID)

        // then
        runBlocking { verify(selectAccount, times(2)).invoke(any<SelectAccount.Params>()) }
        verifyNoInteractions(migrationDelegate)
    }

    private fun stubSelectAccount(vararg results: Either<Throwable, StartAccountResult>) {
        selectAccount.stub {
            onBlocking { invoke(any<SelectAccount.Params>()) } doReturnConsecutively results.toList()
        }
    }

    companion object {
        private const val ACCOUNT_ID = "account-id"
        private const val MNEMONIC = "one two three four five six seven eight nine ten eleven twelve"

        @Suppress("UNCHECKED_CAST")
        private fun succeed(onResult: Any?) {
            (onResult as (Either<Throwable, Unit>) -> Unit).invoke(Either.Right(Unit))
        }
    }
}
