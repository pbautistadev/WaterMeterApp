package com.pbautistadev.watermeterapp.feature.login

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pbautistadev.watermeterapp.core.location.LocationProvider
import com.pbautistadev.watermeterapp.core.network.ApiClient
import com.pbautistadev.watermeterapp.core.permissions.PermissionsRepository
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pbautistadev.watermeterapp.WaterMeterApplication

class LoginViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val sessionManager = (application as WaterMeterApplication).sessionManager
    private val locationProvider =
        LocationProvider(application.applicationContext)

    private val permissionsRepository =
        PermissionsRepository(sessionManager)

    var state by mutableStateOf(LoginState())
        private set

    fun onUsernameChange(value: String) {
        state = state.copy(username = value)
    }

    fun onPasswordChange(value: String) {
        state = state.copy(password = value)
    }

    fun login(onSuccess: () -> Unit) {
        viewModelScope.launch {
            state = state.copy(isLoading = true, error = null)

            val (lat, lng) =
                locationProvider.getCurrentLocation()

            try {
                val loginResponse =
                    ApiClient.apiService.login(
                        username = state.username,
                        password = state.password,
                        latitude = lat,
                        longitude = lng
                    )

                if (!loginResponse.isSuccessful) {
                    state = state.copy(
                        error = "user or password wrong",
                        isLoading = false
                    )
                    return@launch
                }

                sessionManager.saveToken(
                    loginResponse.body()!!.token
                )

                val hasPermissions =
                    permissionsRepository.fetchPermissions()

                if (!hasPermissions) {
                    sessionManager.clear()
                    state = state.copy(
                        error = "User without permissions",
                        isLoading = false
                    )
                    return@launch
                }

                onSuccess()

            } catch (e: Exception) {
                Log.e("LoginViewModel", "connection error", e)
                state = state.copy(
                    error = "connection error",
                    isLoading = false
                )
            }
        }
    }
}