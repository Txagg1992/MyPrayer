package com.curiousapps.myprayer.ui.presentation

import com.curiousapps.myprayer.data.AudioVoice
import com.curiousapps.myprayer.data.PrayerAudio
import com.curiousapps.myprayer.data.RosaryMystery
import com.curiousapps.myprayer.data.RosaryMysterySet
import com.curiousapps.myprayer.data.RosaryPrayersItem
import com.curiousapps.myprayer.data.SaintPrayersItem
import com.curiousapps.myprayer.repository.PrayerRepository
import com.curiousapps.myprayer.repository.SaintRepository
import com.curiousapps.myprayer.repository.SettingsRepository
import java.time.DayOfWeek
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RosaryViewModelTest {

    @Test
    fun stateCollecting_loadsPrayersSaintsAndMysteryName() = runTestWithMain {
        val prayerRepository = FakePrayerRepository(
            prayers = basePrayers(),
            mysterySet = baseMysterySet("Joyful Mysteries")
        )
        val saintRepository = FakeSaintRepository(baseSaints())
        val settingsRepository = FakeSettingsRepository()

        val viewModel = RosaryViewModel.forTest(
            repository = prayerRepository,
            saintRepository = saintRepository,
            settingsRepository = settingsRepository,
            rosaryOrderBuilder = RosaryOrderBuilder()
        )

        val collection = collectState(viewModel)
        try {
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(8, state.prayers.size)
            assertTrue(state.displayPrayers.isNotEmpty())
            assertEquals(1, state.saintPrayers.size)
            assertEquals("Joyful Mysteries", state.todaysMysterySetName)
            assertNull(state.error)
            assertFalse(state.isLoading)
        } finally {
            collection.cancelAndJoin()
        }
    }

    @Test
    fun emptyPrayerList_setsNoPrayersError() = runTestWithMain {
        val prayerRepository = FakePrayerRepository(
            prayers = emptyList(),
            mysterySet = baseMysterySet("Joyful Mysteries")
        )
        val viewModel = RosaryViewModel.forTest(
            repository = prayerRepository,
            saintRepository = FakeSaintRepository(baseSaints()),
            settingsRepository = FakeSettingsRepository(),
            rosaryOrderBuilder = RosaryOrderBuilder(),
            noPrayersMessage = { "No prayers available" }
        )

        val collection = collectState(viewModel)
        try {
            advanceUntilIdle()

            val state = viewModel.state.value
            assertTrue(state.prayers.isEmpty())
            assertTrue(state.displayPrayers.isEmpty())
            assertEquals("No prayers available", state.error)
        } finally {
            collection.cancelAndJoin()
        }
    }

    @Test
    fun settingsActions_updateStateAndRepository() = runTestWithMain {
        val settingsRepository = FakeSettingsRepository(
            audioEnabled = true,
            continuousAudioEnabled = false,
            audioVoice = AudioVoice.MALE
        )
        val viewModel = RosaryViewModel.forTest(
            repository = FakePrayerRepository(basePrayers(), baseMysterySet("Joyful Mysteries")),
            saintRepository = FakeSaintRepository(baseSaints()),
            settingsRepository = settingsRepository,
            rosaryOrderBuilder = RosaryOrderBuilder()
        )

        val collection = collectState(viewModel)
        try {
            advanceUntilIdle()

            viewModel.setAudioEnabled(false)
            viewModel.setContinuousAudioEnabled(true)
            viewModel.setAudioVoice(AudioVoice.FEMALE)
            advanceUntilIdle()

            val state = viewModel.state.value
            assertFalse(state.audioEnabled)
            assertTrue(state.continuousAudioEnabled)
            assertEquals(AudioVoice.FEMALE, state.audioVoice)
            assertFalse(settingsRepository.currentAudioEnabled)
            assertTrue(settingsRepository.currentContinuousAudioEnabled)
            assertEquals(AudioVoice.FEMALE, settingsRepository.currentAudioVoice)
        } finally {
            collection.cancelAndJoin()
        }
    }

    @Test
    fun stopPrayerAudioPlayback_incrementsStopRequestId() = runTestWithMain {
        val viewModel = RosaryViewModel.forTest(
            repository = FakePrayerRepository(basePrayers(), baseMysterySet("Joyful Mysteries")),
            saintRepository = FakeSaintRepository(baseSaints()),
            settingsRepository = FakeSettingsRepository(),
            rosaryOrderBuilder = RosaryOrderBuilder()
        )

        val collection = collectState(viewModel)
        try {
            advanceUntilIdle()
            val before = viewModel.state.value.audioStopRequestId

            viewModel.stopPrayerAudioPlayback()
            advanceUntilIdle()
            val after = viewModel.state.value.audioStopRequestId

            assertEquals(before + 1, after)
        } finally {
            collection.cancelAndJoin()
        }
    }

    private fun TestScope.collectState(viewModel: RosaryViewModel): Job =
        backgroundScope.launch { viewModel.state.collect {} }

    private fun runTestWithMain(block: suspend TestScope.() -> Unit) {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher, testBody = block)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun basePrayers(): List<RosaryPrayersItem> = listOf(
        RosaryPrayersItem(1, "Sign of the Cross", "Text"),
        RosaryPrayersItem(2, "Apostle's Creed", "Text"),
        RosaryPrayersItem(3, "Lord's Prayer", "Text"),
        RosaryPrayersItem(4, "Hail Mary", "Text"),
        RosaryPrayersItem(5, "Glory Be", "Text"),
        RosaryPrayersItem(6, "Fatima Prayer", "Text"),
        RosaryPrayersItem(7, "Hail Holy Queen", "Text"),
        RosaryPrayersItem(8, "Concluding Prayer", "Text")
    )

    private fun baseMysterySet(name: String): RosaryMysterySet = RosaryMysterySet(
        id = 1,
        name = name,
        day = "Monday, Saturday",
        mysteries = (1..5).map { index ->
            RosaryMystery(
                id = index,
                name = "Mystery $index",
                scripture = "Scripture $index",
                audioFile = PrayerAudio(),
                meditation = "Meditation $index"
            )
        }
    )

    private fun baseSaints(): List<SaintPrayersItem> = listOf(
        SaintPrayersItem(1, "St Michael", "Text", PrayerAudio())
    )
}

private class FakePrayerRepository(
    private val prayers: List<RosaryPrayersItem>,
    private val mysterySet: RosaryMysterySet?
) : PrayerRepository {
    override suspend fun getRosaryPrayers(): List<RosaryPrayersItem> = prayers

    override suspend fun getMysterySetForDay(dayOfWeek: DayOfWeek): RosaryMysterySet? = mysterySet
}

private class FakeSaintRepository(
    private val saints: List<SaintPrayersItem>
) : SaintRepository {
    override suspend fun getSaints(): List<SaintPrayersItem> = saints
}

private class FakeSettingsRepository(
    audioEnabled: Boolean = true,
    continuousAudioEnabled: Boolean = false,
    audioVoice: AudioVoice = AudioVoice.MALE
) : SettingsRepository {
    var currentAudioEnabled = audioEnabled
    var currentContinuousAudioEnabled = continuousAudioEnabled
    var currentAudioVoice = audioVoice

    override fun isAudioEnabled(): Boolean = currentAudioEnabled
    override fun isContinuousAudioEnabled(): Boolean = currentContinuousAudioEnabled
    override fun getAudioVoice(): AudioVoice = currentAudioVoice
    override fun setAudioEnabled(isEnabled: Boolean) {
        currentAudioEnabled = isEnabled
    }

    override fun setContinuousAudioEnabled(isEnabled: Boolean) {
        currentContinuousAudioEnabled = isEnabled
    }

    override fun setAudioVoice(voice: AudioVoice) {
        currentAudioVoice = voice
    }
}
