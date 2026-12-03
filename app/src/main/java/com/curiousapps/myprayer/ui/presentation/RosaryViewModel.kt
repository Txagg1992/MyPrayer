package com.curiousapps.myprayer.ui.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curiousapps.myprayer.R
import com.curiousapps.myprayer.data.AudioVoice
import com.curiousapps.myprayer.data.RosaryPrayersItem
import com.curiousapps.myprayer.repository.PrayerRepository
import com.curiousapps.myprayer.repository.SaintRepository
import com.curiousapps.myprayer.repository.SettingsRepository
import com.curiousapps.myprayer.ui.theme.AppDimens.FIVE_K
import com.curiousapps.myprayer.ui.theme.AppDimens.ZERO
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RosaryViewModel private constructor(
    private val repository: PrayerRepository,
    private val saintRepository: SaintRepository,
    private val settingsRepository: SettingsRepository,
    private val rosaryOrderBuilder: RosaryOrderBuilder,
    private val noPrayersMessage: () -> String
) : ViewModel() {

    @Inject
    constructor(
        repository: PrayerRepository,
        saintRepository: SaintRepository,
        settingsRepository: SettingsRepository,
        rosaryOrderBuilder: RosaryOrderBuilder,
        @ApplicationContext context: Context
    ) : this(
        repository = repository,
        saintRepository = saintRepository,
        settingsRepository = settingsRepository,
        rosaryOrderBuilder = rosaryOrderBuilder,
        noPrayersMessage = { context.getString(R.string.no_prayers_found) }
    )

    private val _state = MutableStateFlow(RosaryState())
    val state = _state
        .onStart { getRosaryPrayers() }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(FIVE_K),
            RosaryState()
        )

    init {
        loadSettings()
    }

    private fun getRosaryPrayers() {
        viewModelScope.launch {
            val result = repository.getRosaryPrayers()
            val saints = saintRepository.getSaints().map { saint ->
                RosaryPrayersItem(
                    id = saint.id,
                    prayerName = saint.prayerName,
                    prayerText = saint.prayerText,
                    audio = saint.audioFile
                )
            }
            val todaysMysterySet = repository.getMysterySetForDay(LocalDate.now().dayOfWeek)
            if (result.isEmpty()) {
                _state.value = _state.value.copy(
                    prayers = result,
                    displayPrayers = emptyList(),
                    saintPrayers = saints,
                    todaysMysterySetName = todaysMysterySet?.name,
                    isLoading = false,
                    error = noPrayersMessage()
                )
            } else {
                _state.value = _state.value.copy(
                    prayers = result,
                    displayPrayers = rosaryOrderBuilder.build(result, todaysMysterySet),
                    saintPrayers = saints,
                    todaysMysterySetName = todaysMysterySet?.name,
                    isLoading = false,
                    error = null
                )
            }
        }
    }


    fun saveListScrollOffset(offset: Int) {
        _state.value = _state.value.copy(lastListScrollOffset = offset)
    }

    fun setAudioEnabled(isEnabled: Boolean) {
        settingsRepository.setAudioEnabled(isEnabled)
        _state.value = _state.value.copy(audioEnabled = isEnabled)
    }

    fun setContinuousAudioEnabled(isEnabled: Boolean) {
        settingsRepository.setContinuousAudioEnabled(isEnabled)
        _state.value = _state.value.copy(continuousAudioEnabled = isEnabled)
    }

    fun setAudioVoice(voice: AudioVoice) {
        settingsRepository.setAudioVoice(voice)
        _state.value = _state.value.copy(audioVoice = voice)
    }

    fun stopPrayerAudioPlayback() {
        _state.value = _state.value.copy(audioStopRequestId = _state.value.audioStopRequestId + 1)
    }

    private fun loadSettings() {
        _state.value = _state.value.copy(
            audioEnabled = settingsRepository.isAudioEnabled(),
            continuousAudioEnabled = settingsRepository.isContinuousAudioEnabled(),
            audioVoice = settingsRepository.getAudioVoice()
        )
    }

    data class RosaryState(
        val prayers: List<RosaryPrayersItem> = emptyList(),
        val displayPrayers: List<RosaryPrayersItem> = emptyList(),
        val saintPrayers: List<RosaryPrayersItem> = emptyList(),
        val todaysMysterySetName: String? = null,
        val lastListScrollOffset: Int = ZERO,
        val audioEnabled: Boolean = true,
        val continuousAudioEnabled: Boolean = false,
        val audioVoice: AudioVoice = AudioVoice.MALE,
        val audioStopRequestId: Int = ZERO,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    companion object {
        internal fun forTest(
            repository: PrayerRepository,
            saintRepository: SaintRepository,
            settingsRepository: SettingsRepository,
            rosaryOrderBuilder: RosaryOrderBuilder,
            noPrayersMessage: () -> String = { "No Prayers Found" }
        ): RosaryViewModel = RosaryViewModel(
            repository = repository,
            saintRepository = saintRepository,
            settingsRepository = settingsRepository,
            rosaryOrderBuilder = rosaryOrderBuilder,
            noPrayersMessage = noPrayersMessage
        )
    }
}