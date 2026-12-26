package com.anytypeio.anytype.app

import com.anytypeio.anytype.core_models.DeviceKind
import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceDescriptionTest {

    @Test
    fun `the device name is the model, it holds the marketing name`() {
        assertEquals(
            "Nothing Phone (2a)",
            DeviceDescription.model(deviceName = "Nothing Phone (2a)", manufacturer = "Nothing", model = "A142")
        )
    }

    @Test
    fun `the device name is trimmed`() {
        assertEquals(
            "Pixel 9",
            DeviceDescription.model(deviceName = "  Pixel 9 ", manufacturer = "Google", model = "Pixel 9")
        )
    }

    @Test
    fun `without a device name the model is the manufacturer and the model`() {
        assertEquals(
            "Google Pixel 9",
            DeviceDescription.model(deviceName = null, manufacturer = "Google", model = "Pixel 9")
        )
        assertEquals(
            "Google Pixel 9",
            DeviceDescription.model(deviceName = " ", manufacturer = "Google", model = "Pixel 9")
        )
    }

    @Test
    fun `the manufacturer is capitalized`() {
        assertEquals(
            "Samsung SM-S921B",
            DeviceDescription.model(deviceName = null, manufacturer = "samsung", model = "SM-S921B")
        )
    }

    @Test
    fun `the manufacturer is not repeated when the model already names it`() {
        assertEquals(
            "motorola edge 50",
            DeviceDescription.model(deviceName = null, manufacturer = "Motorola", model = "motorola edge 50")
        )
    }

    @Test
    fun `the model is empty when nothing is known`() {
        assertEquals("", DeviceDescription.model(deviceName = null, manufacturer = null, model = null))
        assertEquals("", DeviceDescription.model(deviceName = "", manufacturer = "unknown", model = "unknown"))
    }

    @Test
    fun `a narrow screen is a phone`() {
        assertEquals(DeviceKind.PHONE, DeviceDescription.kind(smallestScreenWidthDp = 411, isFoldable = false))
    }

    @Test
    fun `a screen at least 600dp wide is a tablet`() {
        assertEquals(DeviceKind.TABLET, DeviceDescription.kind(smallestScreenWidthDp = 600, isFoldable = false))
        assertEquals(DeviceKind.TABLET, DeviceDescription.kind(smallestScreenWidthDp = 800, isFoldable = false))
    }

    @Test
    fun `an unfolded foldable is still a phone`() {
        assertEquals(DeviceKind.PHONE, DeviceDescription.kind(smallestScreenWidthDp = 673, isFoldable = true))
    }
}
