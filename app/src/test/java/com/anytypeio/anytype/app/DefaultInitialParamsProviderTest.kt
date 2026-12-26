package com.anytypeio.anytype.app

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import com.anytypeio.anytype.core_models.DeviceKind
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(sdk = [Build.VERSION_CODES.P])
@RunWith(RobolectricTestRunner::class)
class DefaultInitialParamsProviderTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the device name of the OS is sent as the device model`() {
        setDeviceName("Nothing Phone (2a)")

        val command = DefaultInitialParamsProvider(context).toCommand()

        assertEquals("Nothing Phone (2a)", command.deviceModel)
        assertEquals(DeviceKind.PHONE, command.deviceKind)
    }

    @Test
    fun `the parameters stay the same for the whole process, heart rejects different ones`() {
        setDeviceName("Nothing Phone (2a)")
        val provider = DefaultInitialParamsProvider(context)
        val first = provider.toCommand()

        setDeviceName("Renamed phone")

        assertEquals(first, provider.toCommand())
    }

    private fun setDeviceName(name: String) {
        Settings.Global.putString(context.contentResolver, Settings.Global.DEVICE_NAME, name)
    }
}
