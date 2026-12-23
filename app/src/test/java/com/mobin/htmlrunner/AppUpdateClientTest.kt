package com.mobin.htmlrunner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateClientTest {
    @Test
    fun comparesNumericVersionComponentsInsteadOfLexicographicText() {
        assertTrue(AppUpdateClient.compareVersions("1.3.10", "1.3.9") > 0)
        assertTrue(AppUpdateClient.compareVersions("1.4.0", "1.3.99") > 0)
        assertTrue(AppUpdateClient.compareVersions("1.3.2", "1.3.2") == 0)
        assertEquals(0, AppUpdateClient.compareVersions("1.3", "1.3.0"))
    }

    @Test
    fun releaseNotesExcludeReleaseMetadata() {
        val body = """
            - بازیابی پروژه اصلاح شد.
            - پیوندهای خارجی ایمن‌تر شدند.
            - Package: com.mobin.htmlrunner
            - App version: 1.3.2
            - Version code: 19
            - Minimum Android: 8.0 (API 26)
            - Commit: abc123
        """.trimIndent()

        assertEquals(
            "- بازیابی پروژه اصلاح شد.\n- پیوندهای خارجی ایمن‌تر شدند.",
            AppUpdateClient.extractReleaseNotes(body)
        )
    }

    @Test
    fun releaseNotesPreferTheExplicitChangesSection() {
        val body = """
            ## Changes
            - Fixed project restoration.
            - Improved external navigation.

            ## Build
            - Version code: 19
        """.trimIndent()

        assertEquals(
            "- Fixed project restoration.\n- Improved external navigation.",
            AppUpdateClient.extractReleaseNotes(body)
        )
    }
}
