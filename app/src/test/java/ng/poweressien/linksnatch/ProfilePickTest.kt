package ng.poweressien.linksnatch

import org.junit.Assert.*
import org.junit.Test

class ProfilePickTest {
    @Test fun earbudsGetAudioAndCallProfiles() {
        val r = ProfilePick.fromUuids(listOf("0000110b-0000-1000-8000-00805f9b34fb", "0000111e-0000-1000-8000-00805f9b34fb"))
        assertEquals(setOf(Profile.A2DP, Profile.HEADSET), r.toSet())
    }
    @Test fun keyboardGetsHidOnly() {
        assertEquals(listOf(Profile.HID), ProfilePick.fromUuids(listOf("00001124-0000-1000-8000-00805f9b34fb")))
    }
    @Test fun unknownDeviceTriesEverything() {
        assertEquals(Profile.entries, ProfilePick.fromUuids(emptyList()))
    }
}
