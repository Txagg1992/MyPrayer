package com.curiousapps.myprayer.repository

import com.curiousapps.myprayer.data.AudioVoice
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
class SettingsRepositoryTest {
    private lateinit var repository: SettingsRepositoryImpl
    private lateinit var store: FakeSettingsStore

    @Before
    fun setUp() {
        store = FakeSettingsStore()
        repository = SettingsRepositoryImpl.forStore(store)
    }

    @After
    fun tearDown() {
        store.values.clear()
    }

    @Test
    fun defaults_areExpected() {
        assertTrue(repository.isAudioEnabled())
        assertFalse(repository.isContinuousAudioEnabled())
        assertEquals(AudioVoice.MALE, repository.getAudioVoice())
    }

    @Test
    fun setAudioEnabled_persistsValue() {
        repository.setAudioEnabled(false)

        assertFalse(repository.isAudioEnabled())
    }

    @Test
    fun setContinuousAudioEnabled_persistsValue() {
        repository.setContinuousAudioEnabled(true)

        assertTrue(repository.isContinuousAudioEnabled())
    }

    @Test
    fun setAudioVoice_persistsValue() {
        repository.setAudioVoice(AudioVoice.FEMALE)

        assertEquals(AudioVoice.FEMALE, repository.getAudioVoice())
    }

    @Test
    fun unknownStoredVoice_fallsBackToMale() {
        store.values[KEY_AUDIO_VOICE] = "UNKNOWN"

        assertEquals(AudioVoice.MALE, repository.getAudioVoice())
    }

    private class FakeSettingsStore : SettingsStore {
        val values = mutableMapOf<String, Any>()

        override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
            values[key] as? Boolean ?: defaultValue

        override fun getString(key: String, defaultValue: String): String? =
            values[key] as? String ?: defaultValue

        override fun putBoolean(key: String, value: Boolean) {
            values[key] = value
        }

        override fun putString(key: String, value: String) {
            values[key] = value
        }
    }

    private companion object {
        const val KEY_AUDIO_VOICE = "audio_voice"
    }
}
