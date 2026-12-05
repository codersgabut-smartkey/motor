package com.sarama.motor.network

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Build
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Klien BLE 5.0 GATT khusus modul Bikora V4.0 (ESP32-C3 SuperMini).
 * Menggunakan protokol Challenge-Response HMAC-SHA256 yang sama dengan WebSocket.
 * Tidak pernah diaktifkan untuk modul WeMos D1 Mini (ESP8266).
 */
class MotorBleClient(private val context: Context) {

    companion object {
        val SERVICE_UUID: UUID = UUID.fromString("6e400001-b5a3-f393-e0a9-e50e24dcca9e")
        val CMD_CHAR_UUID: UUID = UUID.fromString("6e400002-b5a3-f393-e0a9-e50e24dcca9e")
        val STATUS_CHAR_UUID: UUID = UUID.fromString("6e400003-b5a3-f393-e0a9-e50e24dcca9e")
        private val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

        fun computeHmacSha256HexUpperKey(serial: String, nonce: String): String {
            val mac = Mac.getInstance("HmacSHA256")
            val keyBytes = serial.trim().uppercase().toByteArray(Charsets.UTF_8)
            mac.init(SecretKeySpec(keyBytes, "HmacSHA256"))
            val digest = mac.doFinal(nonce.toByteArray(Charsets.UTF_8))
            val sb = StringBuilder(digest.size * 2)
            for (b in digest) {
                sb.append(String.format("%02x", b))
            }
            return sb.toString()
        }
    }

    private var gatt: BluetoothGatt? = null
    private var cmdChar: BluetoothGattCharacteristic? = null
    private var activeSerial: String = ""
    @Volatile var isConnected: Boolean = false
        private set
    @Volatile var isAuthenticated: Boolean = false
        private set

    fun isBluetoothReady(): Boolean {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter: BluetoothAdapter = manager?.adapter ?: return false
        return adapter.isEnabled
    }

    @SuppressLint("MissingPermission")
    fun connect(
        deviceAddress: String,
        serialNumber: String,
        onStatusJson: (String) -> Unit,
        onConnectionChanged: (connected: Boolean, authed: Boolean) -> Unit
    ) {
        disconnect()
        activeSerial = serialNumber.trim()
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager ?: return
        val device = runCatching { manager.adapter?.getRemoteDevice(deviceAddress) }.getOrNull() ?: return

        gatt = device.connectGatt(context, false, object : BluetoothGattCallback() {
            override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
                if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                    isConnected = true
                    isAuthenticated = false
                    onConnectionChanged(true, false)
                    g.requestMtu(247)
                } else {
                    isConnected = false
                    isAuthenticated = false
                    cmdChar = null
                    onConnectionChanged(false, false)
                }
            }

            override fun onMtuChanged(g: BluetoothGatt, mtu: Int, status: Int) {
                g.discoverServices()
            }

            override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
                if (status != BluetoothGatt.GATT_SUCCESS) return
                val svc = g.getService(SERVICE_UUID) ?: return
                cmdChar = svc.getCharacteristic(CMD_CHAR_UUID)
                val statusChar = svc.getCharacteristic(STATUS_CHAR_UUID) ?: return
                g.setCharacteristicNotification(statusChar, true)
                val cccd = statusChar.getDescriptor(CCCD_UUID) ?: return
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    g.writeDescriptor(cccd, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
                } else {
                    @Suppress("DEPRECATION")
                    cccd.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    @Suppress("DEPRECATION")
                    g.writeDescriptor(cccd)
                }
            }

            override fun onDescriptorWrite(g: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    writeRaw("hello")
                }
            }

            override fun onCharacteristicChanged(
                g: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                value: ByteArray
            ) {
                handleIncomingBytes(value, onStatusJson, onConnectionChanged)
            }

            @Deprecated("Deprecated in API 33")
            override fun onCharacteristicChanged(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
                @Suppress("DEPRECATION")
                val value = characteristic.value ?: return
                handleIncomingBytes(value, onStatusJson, onConnectionChanged)
            }
        })
    }

    private fun handleIncomingBytes(
        bytes: ByteArray,
        onStatusJson: (String) -> Unit,
        onConnectionChanged: (connected: Boolean, authed: Boolean) -> Unit
    ) {
        val text = String(bytes, Charsets.UTF_8).trim()
        if (text.isEmpty()) return
        val parsed = runCatching { SimpleJsonParser.parse(text) as? Map<*, *> }.getOrNull() ?: return
        val type = parsed["type"]?.toString()
        if (type == "challenge") {
            val nonce = parsed["nonce"]?.toString().orEmpty()
            if (nonce.isNotBlank() && activeSerial.isNotBlank()) {
                val hmacHex = computeHmacSha256HexUpperKey(activeSerial, nonce)
                writeRaw("auth:$hmacHex")
            }
            return
        }
        if (type == "status") {
            if (!isAuthenticated) {
                isAuthenticated = true
                onConnectionChanged(true, true)
            }
            onStatusJson(text)
        }
    }

    @SuppressLint("MissingPermission")
    fun sendCommand(command: String): Boolean {
        if (!isConnected || !isAuthenticated) return false
        return writeRaw(command)
    }

    @SuppressLint("MissingPermission")
    private fun writeRaw(payload: String): Boolean {
        val g = gatt ?: return false
        val c = cmdChar ?: return false
        val bytes = payload.toByteArray(Charsets.UTF_8)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            g.writeCharacteristic(c, bytes, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) ==
                android.bluetooth.BluetoothStatusCodes.SUCCESS
        } else {
            @Suppress("DEPRECATION")
            c.value = bytes
            @Suppress("DEPRECATION")
            g.writeCharacteristic(c)
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        isConnected = false
        isAuthenticated = false
        cmdChar = null
        runCatching { gatt?.disconnect() }
        runCatching { gatt?.close() }
        gatt = null
    }
}
