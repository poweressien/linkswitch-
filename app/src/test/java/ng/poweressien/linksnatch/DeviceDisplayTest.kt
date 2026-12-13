package ng.poweressien.linksnatch

import org.junit.Assert.*
import org.junit.Test

class DeviceDisplayTest {
    @Test fun namedDeviceShowsNameAndAddress() {
        assertEquals("My Earbuds\nAA:BB:CC:DD:EE:FF", DeviceDisplay.line("My Earbuds", "AA:BB:CC:DD:EE:FF"))
    }
    @Test fun unnamedDeviceFallsBack() {
        assertEquals("(unnamed)\nAA:BB:CC:DD:EE:FF", DeviceDisplay.line(null, "AA:BB:CC:DD:EE:FF"))
    }
}
