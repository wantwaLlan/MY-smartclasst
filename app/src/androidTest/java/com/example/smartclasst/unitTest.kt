package com.example.smartclasst

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class LogicUnitTest {


    @Test
    fun testHasEnded_returnsTrueForPastTime() {

        val pastTime = LocalTime.now().minusHours(1)
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        val timeString = pastTime.format(formatter)


        assertTrue("Class should have ended", hasEnded(timeString))
    }

    @Test
    fun testHasEnded_returnsFalseForFutureTime() {
        // Arrange: Get the current time and add 1 hour
        val futureTime = LocalTime.now().plusHours(1)
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        val timeString = futureTime.format(formatter)


        assertFalse("Class should not have ended", hasEnded(timeString))
    }


    @Test
    fun testHasEnded_handlesInvalidFormatGracefully() {
        assertFalse("Should return false on error", hasEnded("invalid-time"))
    }
}