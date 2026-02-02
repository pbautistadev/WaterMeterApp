package com.pbautistadev.watermeterapp.core.command

object ChecksumUtil {

    fun calculate(hexPayload: String): String {
        val cleanHex = hexPayload.filter { it.isLetterOrDigit() }

        var sum = 0
        for (i in cleanHex.indices step 2) {
            if (i + 1 < cleanHex.length) {
                val byteString = cleanHex.substring(i, i + 2)
                sum += byteString.toInt(16)
            }
        }

        val checksum = sum % 256

        return "%02X".format(checksum)
    }
}