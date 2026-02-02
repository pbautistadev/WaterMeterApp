package com.pbautistadev.watermeterapp

import com.pbautistadev.watermeterapp.core.command.ChecksumUtil
import org.junit.Test
import org.junit.Assert.*

class ChecksumTest {

    @Test
    fun `simple test`() {
        // First Test 68 + 10 + 00 = 78
        val input = "681000"
        val result = ChecksumUtil.calculate(input)

        assertEquals("78", result)
    }

    @Test
    fun `second test`() {
        // When sum is more FF (255)
        val input = "FF02"
        val result = ChecksumUtil.calculate(input)

        assertEquals("01", result)
    }
}