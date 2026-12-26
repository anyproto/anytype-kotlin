package com.anytypeio.anytype.middleware.service

import anytype.Rpc
import com.anytypeio.anytype.core_models.exceptions.MigrationFailedException
import kotlin.test.assertEquals
import org.junit.Test

class AccountSelectErrorTest {

    @Test
    fun `a store migration that does not fit on disk maps to NotEnoughSpace with the required bytes`() {
        // given: heart refuses AccountSelect before it writes anything
        val error = Rpc.Account.Select.Response.Error(
            code = Rpc.Account.Select.Response.Error.Code.NOT_ENOUGH_FREE_SPACE,
            description = "failed to run node: not enough free disk space to migrate the database",
            requiredSpace = 734_003_200
        )

        // when
        val exception = error.toException()

        // then
        assertEquals(
            expected = MigrationFailedException.NotEnoughSpace(requiredSpaceInBytes = 734_003_200),
            actual = exception
        )
    }
}
