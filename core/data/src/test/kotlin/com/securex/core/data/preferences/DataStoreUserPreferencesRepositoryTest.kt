package com.securex.core.data.preferences

import androidx.datastore.core.CorruptionException
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.securex.core.model.preferences.ThemeMode
import com.securex.core.model.preferences.UserPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreUserPreferencesRepositoryTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun TestScope.repository() = DataStoreUserPreferencesRepository(
        PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { tmp.newFile("test.preferences_pb") }
        )
    )

    @Test
    fun `defaults when nothing was saved`() = runTest {
        assertEquals(UserPreferences(), repository().preferences.first())
    }

    @Test
    fun `saved values are read back`() = runTest {
        val repo = repository()
        repo.setThemeMode(ThemeMode.DARK)
        repo.setOnboardingCompleted(true)

        assertEquals(
            UserPreferences(ThemeMode.DARK, onboardingCompleted = true),
            repo.preferences.first()
        )
    }

    @Test
    fun `corrupt preferences fail visibly without replacing consent with defaults`() = runTest {
        val file = tmp.newFile("corrupt.preferences_pb")
        val original = byteArrayOf(-1, -1, -1)
        file.writeBytes(original)
        val repo = DataStoreUserPreferencesRepository(
            PreferenceDataStoreFactory.create(scope = backgroundScope, produceFile = { file })
        )

        val failure = runCatching { repo.preferences.first() }.exceptionOrNull()

        assertTrue("Corruption must reach the caller", failure is CorruptionException)
        assertArrayEquals(original, file.readBytes())
    }
}
