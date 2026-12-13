package ng.poweressien.linksnatch

/** Pure formatting, no Android imports — testable on its own. */
object DeviceDisplay {
    fun line(name: String?, address: String) = "${name ?: "(unnamed)"}\n$address"
}
