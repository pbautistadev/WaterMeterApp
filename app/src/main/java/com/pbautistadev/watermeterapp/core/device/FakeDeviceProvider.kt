package com.pbautistadev.watermeterapp.core.device

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object FakeDeviceProvider : DeviceProvider {
    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    override val devices: StateFlow<List<Device>> = _devices.asStateFlow()

    private var selected: Device? = null

    override fun startScanning() {
        _devices.value = listOf(
            Device("00:11:22:33:44:55", "Simulator 01"),
            Device("AA:BB:CC:DD:EE:FF", "Simulator 02")
        )
    }

    override fun stopScanning() {}

    override fun selectDevice(device: Device) {
        selected = device
    }

    override fun getSelectedDevice(): Device? = selected

    override suspend fun sendData(hexPayload: String): Result<String> {
        delay(1500)


        return Result.success("Data received")
    }
}