package com.pbautistadev.watermeterapp.core.command

import com.pbautistadev.watermeterapp.core.network.Command

object CommandPayloadFactory {

    fun create(
        command: Command,
        inputValues: Map<String, String>
    ): String {
        var finalPayload = PayloadBuilder.buildPayload(
            basePayload = command.payload,
            inputValues = inputValues,
            parameters = command.parameters
        )

        command.parameters?.forEach { (key, param) ->
            if (param.type == "checksum") {
                val holder = "{$key}"

                if (finalPayload.contains(holder)) {
                    val dataBeforeChecksum = finalPayload.substringBefore(holder)

                    val checksumHex = ChecksumUtil.calculate(dataBeforeChecksum)

                    finalPayload = finalPayload.replace(holder, checksumHex)
                }
            }
        }

        return finalPayload
    }
}