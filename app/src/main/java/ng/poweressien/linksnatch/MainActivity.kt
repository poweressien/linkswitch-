package ng.poweressien.linksnatch

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import org.lsposed.hiddenapibypass.HiddenApiBypass

private const val PRIVILEGED_PERM = "android.permission.BLUETOOTH_PRIVILEGED"

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var list: ListView
    private lateinit var bt: BluetoothAdapter
    private var devices = listOf<BluetoothDevice>()

    override fun onCreate(saved: Bundle?) {
        super.onCreate(saved)
        if (Build.VERSION.SDK_INT >= 28) runCatching { HiddenApiBypass.addHiddenApiExemptions("") }
        bt = (getSystemService(BLUETOOTH_SERVICE) as BluetoothManager).adapter

        status = TextView(this).apply { textSize = 16f; setPadding(32, 32, 32, 16) }
        list = ListView(this).apply { setOnItemClickListener { _, _, i, _ -> confirm(devices[i]) } }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(status)
            addView(list, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        })
        if (Build.VERSION.SDK_INT >= 31 && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT), 1)
        }
    }

    override fun onResume() { super.onResume(); refresh() }
    override fun onRequestPermissionsResult(c: Int, p: Array<String>, r: IntArray) { refresh() }

    private fun hasConnectPerm() =
        Build.VERSION.SDK_INT < 31 || checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    private fun refresh() {
        val privileged = checkSelfPermission(PRIVILEGED_PERM) == PackageManager.PERMISSION_GRANTED
        status.text = when {
            !hasConnectPerm() -> "Needs Bluetooth permission (check the system prompt, or Settings)."
            !privileged -> "Needs the one-time adb command from a PC first — see README. Reopen the app after running it."
            devices.isEmpty() -> "No paired devices found. Pair the device in Settings first, then come back."
            else -> "Ready. Tap a device to grab it."
        }
        if (hasConnectPerm()) {
            devices = runCatching { bt.bondedDevices.toList() }.getOrElse { emptyList() }
            list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1,
                devices.map { "${it.name ?: "(unnamed)"}\n${it.address}" })
        }
    }

    private fun confirm(device: BluetoothDevice) {
        AlertDialog.Builder(this)
            .setTitle("Grab \"${device.name ?: device.address}\"?")
            .setMessage("Disconnects whatever phone it's on now, connects it to this one instead.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Grab it") { _, _ -> grab(device) }
            .show()
    }

    private fun grab(device: BluetoothDevice) {
        if (checkSelfPermission(PRIVILEGED_PERM) != PackageManager.PERMISSION_GRANTED) { toast("Run the one-time adb command first — see README."); return }
        val uuids = device.uuids?.map { it.toString() } ?: emptyList()
        ProfilePick.fromUuids(uuids).forEach { p ->
            val id = when (p) {
                Profile.A2DP -> BluetoothProfile.A2DP
                Profile.HEADSET -> BluetoothProfile.HEADSET
                Profile.HID -> BluetoothProfile.HID_HOST
            }
            bt.getProfileProxy(this, object : BluetoothProfile.ServiceListener {
                override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
                    val ok = runCatching {
                        proxy.javaClass.getMethod("connect", BluetoothDevice::class.java).invoke(proxy, device) as Boolean
                    }.getOrDefault(false)
                    runOnUiThread { toast("${p.name}: ${if (ok) "requested" else "not supported on this profile"}") }
                    runCatching { bt.closeProfileProxy(profile, proxy) }
                }
                override fun onServiceDisconnected(profile: Int) {}
            }, id)
        }
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}
