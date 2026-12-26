package com.anytypeio.anytype.app

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import com.anytypeio.anytype.BuildConfig
import com.anytypeio.anytype.core_models.Command
import com.anytypeio.anytype.core_models.DeviceKind
import com.anytypeio.anytype.domain.platform.InitialParamsProvider

class DefaultInitialParamsProvider(private val context: Context) : InitialParamsProvider {

    override val workDir = context.filesDir.absolutePath
    override val defaultLogLevel =
        "common.commonspace.headsync=INFO;core.block.editor.spaceview=INFO;*=WARN"

    override fun getVersion(): String {
        return if (BuildConfig.DEBUG)
            BuildConfig.VERSION_NAME + DEV_PREFIX
        else {
            return BuildConfig.VERSION_NAME
        }
    }

    override fun getPlatform(): String = PLATFORM_NAME

    companion object {
        const val PLATFORM_NAME = "android"
        const val DEV_PREFIX = "-dev"
    }

    override fun toCommand() = Command.SetInitialParams(
        version = getVersion(),
        platform = getPlatform(),
        workDir = workDir,
        defaultLogLevel = defaultLogLevel,
        deviceModel = deviceModel,
        deviceKind = deviceKind
    )

    // Read once per process: the middleware takes the parameters of the first call and rejects
    // different ones later, while the device name and the screen width can change while the app
    // runs (a rename, a display size change).
    private val deviceModel: String by lazy {
        readDeviceModel()
    }

    private val deviceKind: DeviceKind by lazy {
        readDeviceKind()
    }

    private fun readDeviceModel(): String = DeviceDescription.model(
        deviceName = runCatching {
            Settings.Global.getString(context.contentResolver, Settings.Global.DEVICE_NAME)
        }.getOrNull(),
        manufacturer = Build.MANUFACTURER,
        model = Build.MODEL
    )

    private fun readDeviceKind(): DeviceKind = DeviceDescription.kind(
        smallestScreenWidthDp = context.resources.configuration.smallestScreenWidthDp,
        isFoldable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_SENSOR_HINGE_ANGLE)
    )
}
