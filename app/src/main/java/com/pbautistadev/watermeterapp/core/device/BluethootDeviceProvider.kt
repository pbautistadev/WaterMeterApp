package com.pbautistadev.watermeterapp.core.device

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID

class BluetoothDeviceProvider(private val context: Context) : DeviceProvider {

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val adapter = bluetoothManager.adapter

    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    override val devices: StateFlow<List<Device>> = _devices.asStateFlow()

    private var selectedDeviceCache: Device? = null

    private val foundDevicesSet = mutableSetOf<Device>()

    private val receiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            if (BluetoothDevice.ACTION_FOUND == action) {
                val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                }

                device?.let {
                    val newDevice = Device(
                        id = it.address,
                        name = it.name ?: it.address
                    )

                    if (foundDevicesSet.add(newDevice)) {
                        _devices.value = foundDevicesSet.toList()
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    override fun startScanning() {
        if (adapter == null || !adapter.isEnabled) return

        foundDevicesSet.clear()
        adapter.bondedDevices.forEach { bd ->
            foundDevicesSet.add(Device(bd.address, bd.name ?: "NoName"))
        }
        _devices.value = foundDevicesSet.toList()

        val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
        context.registerReceiver(receiver, filter)

        if (adapter.isDiscovering) {
            adapter.cancelDiscovery()
        }
        adapter.startDiscovery()
    }

    @SuppressLint("MissingPermission")
    override fun stopScanning() {
        try {
            if (adapter?.isDiscovering == true) {
                adapter.cancelDiscovery()
            }
            try {
                context.unregisterReceiver(receiver)
            } catch (e: IllegalArgumentException) {
                // Receiver not registered
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun selectDevice(device: Device) {
        stopScanning()
        this.selectedDeviceCache = device
    }

    override fun getSelectedDevice(): Device? = selectedDeviceCache

    @SuppressLint("MissingPermission")
    override suspend fun sendData(hexPayload: String): Result<String> = withContext(Dispatchers.IO) {
        val deviceAddress = selectedDeviceCache?.id ?: return@withContext Result.failure(Exception("No device selected"))

        if (adapter.isDiscovering) adapter.cancelDiscovery()

        val bluetoothDevice = adapter.getRemoteDevice(deviceAddress)
        val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

        return@withContext try {
            val socket = bluetoothDevice.createRfcommSocketToServiceRecord(uuid)
            socket.connect()

            val bytes = hexPayload.chunked(2)
                .map { it.toInt(16).toByte() }
                .toByteArray()

            socket.outputStream.write(bytes)
            socket.outputStream.flush()
            socket.close()
            Result.success("Command send a ${bluetoothDevice.name}")
        } catch (e: IOException) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}