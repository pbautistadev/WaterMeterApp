package com.pbautistadev.watermeterapp.feature.command


import android.app.Application
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pbautistadev.watermeterapp.WaterMeterApplication
import com.pbautistadev.watermeterapp.core.command.CommandPayloadFactory
import com.pbautistadev.watermeterapp.core.network.Command
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CommandViewModel(application: Application) : AndroidViewModel(application) {

    private val deviceProvider = (application as WaterMeterApplication).deviceProvider

    var state by mutableStateOf(CommandState())
        private set

    fun onValueChange(key: String, value: String) {
        state = state.copy(
            inputValues = state.inputValues + (key to value)
        )
    }

    fun sendCommand(command: Command, inputValues: Map<String, String>) {
        viewModelScope.launch {
            try {
                val finalPayload = CommandPayloadFactory.create(command, inputValues)

                state = state.copy(
                    isSending = true,
                    error = null,
                    lastGeneratedPayload = finalPayload
                )

                val result = deviceProvider.sendData(finalPayload)

                state = state.copy(isSending = false)

                result.fold(
                    onSuccess = { msg ->
                        Toast.makeText(getApplication(), "Send: $finalPayload", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { error ->
                        state = state.copy(error = error.message)
                    }
                )

            } catch (e: Exception) {
                state = state.copy(isSending = false, error = e.message)
            }
        }
    }
}