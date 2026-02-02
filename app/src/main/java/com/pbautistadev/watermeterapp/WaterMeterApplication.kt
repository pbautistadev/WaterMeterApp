package com.pbautistadev.watermeterapp

import android.app.Application
import com.pbautistadev.watermeterapp.core.device.BluetoothDeviceProvider
import com.pbautistadev.watermeterapp.core.device.DeviceProvider
import com.pbautistadev.watermeterapp.core.device.FakeDeviceProvider
import com.pbautistadev.watermeterapp.core.session.SessionManager

class WaterMeterApplication : Application() {

    lateinit var deviceProvider: DeviceProvider
    lateinit var sessionManager: SessionManager

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(this)
        deviceProvider = BluetoothDeviceProvider(this)
//        deviceProvider = FakeDeviceProvider
    }
}