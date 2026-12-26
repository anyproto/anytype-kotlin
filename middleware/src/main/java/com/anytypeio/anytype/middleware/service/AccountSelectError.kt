package com.anytypeio.anytype.middleware.service

import anytype.Rpc
import com.anytypeio.anytype.core_models.exceptions.AccountIsDeletedException
import com.anytypeio.anytype.core_models.exceptions.AccountMigrationNeededException
import com.anytypeio.anytype.core_models.exceptions.LoginException
import com.anytypeio.anytype.core_models.exceptions.MigrationFailedException
import com.anytypeio.anytype.core_models.exceptions.NeedToUpdateApplicationException

/**
 * The exception an Account.Select error is thrown as. Call it only for an error whose code is
 * not [Rpc.Account.Select.Response.Error.Code.NULL].
 */
internal fun Rpc.Account.Select.Response.Error.toException(): Exception = when (code) {
    Rpc.Account.Select.Response.Error.Code.FAILED_TO_FIND_ACCOUNT_INFO -> {
        LoginException.FailedToFindAccountInfo()
    }
    Rpc.Account.Select.Response.Error.Code.ACCOUNT_IS_DELETED -> {
        AccountIsDeletedException()
    }
    Rpc.Account.Select.Response.Error.Code.ACCOUNT_STORE_NOT_MIGRATED -> {
        AccountMigrationNeededException()
    }
    Rpc.Account.Select.Response.Error.Code.FAILED_TO_FETCH_REMOTE_NODE_HAS_INCOMPATIBLE_PROTO_VERSION -> {
        NeedToUpdateApplicationException()
    }
    Rpc.Account.Select.Response.Error.Code.CONFIG_FILE_NETWORK_ID_MISMATCH -> {
        LoginException.NetworkIdMismatch()
    }
    // the local databases need a migration and the disk can't hold it: nothing was written
    Rpc.Account.Select.Response.Error.Code.NOT_ENOUGH_FREE_SPACE -> {
        MigrationFailedException.NotEnoughSpace(requiredSpaceInBytes = requiredSpace)
    }
    else -> Exception(description)
}
