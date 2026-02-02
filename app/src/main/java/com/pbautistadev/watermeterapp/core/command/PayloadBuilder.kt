package com.pbautistadev.watermeterapp.core.command

import com.pbautistadev.watermeterapp.core.network.CommandParameter

object PayloadBuilder {

    fun buildPayload(
        basePayload: String,
        inputValues: Map<String, String>,
        parameters: Map<String, CommandParameter>?
    ): String {
        var currentPayload = basePayload

        inputValues.forEach { (key, userValue) ->
            val paramDef = parameters?.get(key)
            val valueType = paramDef?.value ?: "equal"

            val replacement = try {
                when (valueType) {
                    "IP" -> ipToHex(userValue)
                    "int4" -> intToHex4(userValue)
                    else -> userValue
                }
            } catch (e: Exception) {
                userValue
            }

            currentPayload = currentPayload.replace("{$key}", replacement)
        }

        return currentPayload
    }

    private fun ipToHex(ip: String): String {
        return ip.split(".")
            .joinToString("") { part ->
                "%02X".format(part.toInt())
            }
    }

    private fun intToHex4(value: String): String {
        val intValue = value.toIntOrNull() ?: 0
        return "%08X".format(intValue)
    }
}