package com.pbautistadev.watermeterapp.feature.device

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pbautistadev.watermeterapp.WaterMeterApplication
import com.pbautistadev.watermeterapp.core.device.Device
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class DeviceViewModel(application: Application) : AndroidViewModel(application) {

    private val provider = (application as WaterMeterApplication).deviceProvider

    val devices: StateFlow<List<Device>> = provider.devices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        provider.startScanning()
    }

    fun selectDevice(device: Device) {
        provider.selectDevice(device)
    }

    override fun onCleared() {
        super.onCleared()
        provider.stopScanning()
    }
}