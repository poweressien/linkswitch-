package ng.poweressien.linksnatch

/** Which Bluetooth profile(s) to try connecting, based on a device's advertised service UUIDs.
 *  Pure logic, no Android imports, so it is testable on its own. */
enum class Profile { A2DP, HEADSET, HID }

object ProfilePick {
    private const val A2DP_SINK = "0000110b"
    private const val HSP = "00001108"
    private const val HFP = "0000111e"
    private const val HID = "00001124"

    fun fromUuids(uuids: List<String>): List<Profile> {
        val short = uuids.map { it.lowercase().removePrefix("0x").take(8) }.toSet()
        val picks = buildList {
            if (A2DP_SINK in short) add(Profile.A2DP)
            if (HSP in short || HFP in short) add(Profile.HEADSET)
            if (HID in short) add(Profile.HID)
        }
        // Unknown device, or the phone hasn't cached its UUIDs yet: try everything, harmless no-ops for unsupported profiles.
        return picks.ifEmpty { Profile.entries }
    }
}
