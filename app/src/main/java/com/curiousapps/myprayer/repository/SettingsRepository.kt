package com.curiousapps.myprayer.repository

import android.content.Context
import com.curiousapps.myprayer.data.AudioVoice
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
interface SettingsRepository {
    fun isAudioEnabled(): Boolean
    fun isContinuousAudioEnabled(): Boolean
    fun getAudioVoice(): AudioVoice
    fun setAudioEnabled(isEnabled: Boolean)
    fun setContinuousAudioEnabled(isEnabled: Boolean)
    fun setAudioVoice(voice: AudioVoice)
}

internal interface SettingsStore {
    fun getBoolean(key: String, defaultValue: Boolean): Boolean
    fun getString(key: String, defaultValue: String): String?
    fun putBoolean(key: String, value: Boolean)
    fun putString(key: String, value: String)
}

private class AndroidSettingsStore(context: Context) : SettingsStore {
    private val sharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        sharedPreferences.getBoolean(key, defaultValue)

    override fun getString(key: String, defaultValue: String): String? =
        sharedPreferences.getString(key, defaultValue)

    override fun putBoolean(key: String, value: Boolean) {
        sharedPreferences.edit().putBoolean(key, value).apply()
    }

    override fun putString(key: String, value: String) {
        sharedPreferences.edit().putString(key, value).apply()
    }

    private companion object {
        const val PREFS_NAME = "my_prayer_settings"
    }
}

@Singleton
class SettingsRepositoryImpl private constructor(
    private val store: SettingsStore
) : SettingsRepository {
    @Inject
    constructor(@ApplicationContext context: Context) : this(AndroidSettingsStore(context))

    override fun isAudioEnabled(): Boolean =
        store.getBoolean(KEY_AUDIO_ENABLED, true)

    override fun isContinuousAudioEnabled(): Boolean =
        store.getBoolean(KEY_CONTINUOUS_AUDIO_ENABLED, false)

    override fun getAudioVoice(): AudioVoice {
        val rawValue = store.getString(KEY_AUDIO_VOICE, AudioVoice.MALE.name)
        return AudioVoice.entries.firstOrNull { it.name == rawValue } ?: AudioVoice.MALE
    }

    override fun setAudioEnabled(isEnabled: Boolean) {
        store.putBoolean(KEY_AUDIO_ENABLED, isEnabled)
    }

    override fun setContinuousAudioEnabled(isEnabled: Boolean) {
        store.putBoolean(KEY_CONTINUOUS_AUDIO_ENABLED, isEnabled)
    }

    override fun setAudioVoice(voice: AudioVoice) {
        store.putString(KEY_AUDIO_VOICE, voice.name)
    }

    companion object {
        internal fun forStore(store: SettingsStore): SettingsRepositoryImpl =
            SettingsRepositoryImpl(store)

        private const val KEY_AUDIO_ENABLED = "audio_enabled"
        private const val KEY_CONTINUOUS_AUDIO_ENABLED = "continuous_audio_enabled"
        private const val KEY_AUDIO_VOICE = "audio_voice"
    }
}
