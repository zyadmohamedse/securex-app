package com.securex.core.domain.applock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LockSecretsTest {
    @Test fun pinRequiresSixAsciiDigits() {
        assertTrue(LockSecrets.valid(LockMethod.PIN, "123456".toCharArray()))
        assertFalse(LockSecrets.valid(LockMethod.PIN, "12345".toCharArray()))
        assertFalse(LockSecrets.valid(LockMethod.PIN, "١٢٣٤٥٦".toCharArray()))
        assertFalse(LockSecrets.valid(LockMethod.PIN, "12345x".toCharArray()))
    }

    @Test fun patternRejectsRepeatedShortAndOutOfBoundsNodes() {
        assertTrue(LockSecrets.valid(LockMethod.PATTERN, "1259".toCharArray()))
        for (value in listOf("123", "1123", "1230", "1234567891")) {
            assertFalse(LockSecrets.valid(LockMethod.PATTERN, value.toCharArray()))
        }
    }

    @Test fun midpointIncludedOnlyWhenNeededAndNodesNeverRepeat() {
        assertEquals(listOf(1, 2, 3), LockSecrets.appendNode(listOf(1), 3))
        assertEquals(listOf(1, 5, 9), LockSecrets.appendNode(listOf(1), 9))
        assertEquals(listOf(2, 1, 3), LockSecrets.appendNode(listOf(2, 1), 3))
        assertEquals(listOf(1), LockSecrets.appendNode(listOf(1), 1))
        assertEquals(listOf(1), LockSecrets.appendNode(listOf(1), 10))
        assertEquals(listOf(1, 6), LockSecrets.appendNode(listOf(1), 6))
    }
}
