package com.pbautistadev.watermeterapp.core.device

import kotlinx.coroutines.flow.StateFlow

interface DeviceProvider {
    val devices: StateFlow<List<Device>>

    fun startScanning()
    fun stopScanning()

    fun selectDevice(device: Device)
    fun getSelectedDevice(): Device?
    suspend fun sendData(hexPayload: String): Result<String>
}