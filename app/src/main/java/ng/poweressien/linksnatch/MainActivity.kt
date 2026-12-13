package ng.poweressien.linksnatch

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var list: ListView
    private lateinit var bt: BluetoothAdapter
    private var devices = listOf<BluetoothDevice>()

    override fun onCreate(saved: Bundle?) {
        super.onCreate(saved)
        bt = (getSystemService(BLUETOOTH_SERVICE) as BluetoothManager).adapter

        status = TextView(this).apply { textSize = 16f; setPadding(32, 32, 32, 16) }
        list = ListView(this).apply { setOnItemClickListener { _, _, i, _ -> openSettingsFor(devices[i]) } }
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
        if (!hasConnectPerm()) { status.text = "Needs Bluetooth permission (check the system prompt, or Settings)."; return }
        devices = runCatching { bt.bondedDevices.toList() }.getOrElse { emptyList() }
        status.text = if (devices.isEmpty()) "No paired devices found. Pair one in Settings first." else "Tap a device to grab it."
        list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1,
            devices.map { DeviceDisplay.line(it.name, it.address) })
    }

    private fun openSettingsFor(device: BluetoothDevice) {
        AlertDialog.Builder(this)
            .setTitle("Grab \"${device.name ?: device.address}\"?")
            .setMessage("Opens Bluetooth settings for this device. Tap Connect there — that switches it over, even if another phone has it right now.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Open settings") { _, _ -> launchSettings(device) }
            .show()
    }

    private fun launchSettings(device: BluetoothDevice) {
        // Works on stock/AOSP-based Settings (Pixel and many others); falls back to the
        // general Bluetooth settings list on phones whose Settings app doesn't support it (common on OEM skins).
        val direct = Intent("com.android.settings.BLUETOOTH_DEVICE_DETAIL_SETTINGS").apply {
            putExtra("device_address", device.address)
            setPackage("com.android.settings")
        }
        val target = if (direct.resolveActivity(packageManager) != null) direct else Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
        startActivity(target)
        if (target.action == Settings.ACTION_BLUETOOTH_SETTINGS) {
            Toast.makeText(this, "Find \"${device.name ?: device.address}\" in the list and tap it.", Toast.LENGTH_LONG).show()
        }
    }
}
