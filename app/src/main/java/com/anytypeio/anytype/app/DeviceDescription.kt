package com.anytypeio.anytype.app

import com.anytypeio.anytype.core_models.DeviceKind
import java.util.Locale

/**
 * What the middleware tells the other devices of the account about this one: its model and its
 * kind. The values are read from Android in [DefaultInitialParamsProvider].
 */
internal object DeviceDescription {

    /** What Android reports for a build property the vendor left empty (`Build.UNKNOWN`). */
    private const val UNKNOWN = "unknown"

    /** The smallest screen width of a tablet, as Android's resource qualifiers count it. */
    private const val TABLET_MIN_WIDTH_DP = 600

    /**
     * The device as the user knows it, e.g. "Nothing Phone (2a)".
     *
     * Android has no API for the marketing name, and `Build.MODEL` is often a code ("A142").
     * The device name in the system settings starts as the marketing name, so it comes first.
     * The user can rename the device; then that name is the one they know it by.
     * Without a device name: the manufacturer and the model.
     */
    fun model(deviceName: String?, manufacturer: String?, model: String?): String {
        deviceName.orNullIfUnknown()?.let { return it }
        val maker = manufacturer.orNullIfUnknown()?.replaceFirstChar { it.titlecase(Locale.ROOT) }
        val code = model.orNullIfUnknown()
        return when {
            maker == null -> code.orEmpty()
            code == null -> maker
            code.startsWith(maker, ignoreCase = true) -> code
            else -> "$maker $code"
        }
    }

    /**
     * A tablet has a screen at least 600dp wide on its shortest side. A foldable is a phone: its
     * inner screen is that wide only while it is unfolded, and the kind must not change with that.
     */
    fun kind(smallestScreenWidthDp: Int, isFoldable: Boolean): DeviceKind = when {
        isFoldable -> DeviceKind.PHONE
        smallestScreenWidthDp >= TABLET_MIN_WIDTH_DP -> DeviceKind.TABLET
        else -> DeviceKind.PHONE
    }

    private fun String?.orNullIfUnknown(): String? =
        this?.trim()?.takeIf { it.isNotEmpty() && !it.equals(UNKNOWN, ignoreCase = true) }
}
