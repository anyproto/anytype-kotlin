package com.anytypeio.anytype.core_models.exceptions

class AccountIsDeletedException : Exception()
class NeedToUpdateApplicationException: Exception()
class AccountMigrationNeededException: Exception()

sealed class MigrationFailedException : Exception() {
    /**
     * The disk can't hold a migration of the local databases.
     * @property requiredSpaceInBytes the free space the volume must have, as heart reports it.
     */
    data class NotEnoughSpace(val requiredSpaceInBytes: Long) : MigrationFailedException() {
        val requiredSpaceInMegabytes: Long get() = requiredSpaceInBytes / BYTES_IN_MEGABYTE
    }

    private companion object {
        const val BYTES_IN_MEGABYTE = 1_048_576L
    }
}