package com.example.tradeprofit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class AppUpdatesTest {
    @Test
    fun comparesSemanticVersionsNumerically() {
        assertTrue(AppUpdateChecker.compareVersions("3.10.0", "3.9.9") > 0)
        assertTrue(AppUpdateChecker.compareVersions("4.0", "3.99.99") > 0)
        assertTrue(AppUpdateChecker.compareVersions("3.6.1", "3.6-preview") > 0)
    }

    @Test
    fun treatsMissingSegmentsAsZero() {
        assertEquals(0, AppUpdateChecker.compareVersions("3.6.0", "3.6"))
        assertEquals(0, AppUpdateChecker.compareVersions("v3.6", "3.6.0-preview"))
    }

    @Test
    fun rejectsNonNumericVersions() {
        assertFailsWith<IllegalArgumentException> {
            AppUpdateChecker.compareVersions("latest", "3.6")
        }
    }
}
