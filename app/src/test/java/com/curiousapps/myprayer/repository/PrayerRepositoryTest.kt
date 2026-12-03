package com.curiousapps.myprayer.repository

import kotlinx.coroutines.runBlocking
import com.curiousapps.myprayer.data.PrayerAudio
import com.curiousapps.myprayer.data.RosaryMystery
import com.curiousapps.myprayer.data.RosaryMysterySet
import com.curiousapps.myprayer.data.RosaryPrayersItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.DayOfWeek

class PrayerRepositoryTest {

    private lateinit var repository: PrayerRepositoryImpl

    @Before
    fun setUp() {
        val mysteries = (1..5).map { index ->
            RosaryMystery(index, "Mystery $index", "Scripture $index", PrayerAudio(), "Meditation $index")
        }
        val sets = listOf(
            RosaryMysterySet(1, "Joyful Mysteries", "", mysteries),
            RosaryMysterySet(2, "Sorrowful Mysteries", "", mysteries),
            RosaryMysterySet(3, "Glorious Mysteries", "", mysteries),
            RosaryMysterySet(4, "Luminous Mysteries", "", mysteries)
        )
        val names = mapOf(
            DayOfWeek.MONDAY to "Joyful Mysteries",
            DayOfWeek.SATURDAY to "Joyful Mysteries",
            DayOfWeek.TUESDAY to "Sorrowful Mysteries",
            DayOfWeek.FRIDAY to "Sorrowful Mysteries",
            DayOfWeek.WEDNESDAY to "Glorious Mysteries",
            DayOfWeek.SUNDAY to "Glorious Mysteries",
            DayOfWeek.THURSDAY to "Luminous Mysteries"
        )
        repository = PrayerRepositoryImpl.forTest(
            rosaryPrayers = listOf(RosaryPrayersItem(1, "Sign of the Cross", "Text")),
            mysterySets = sets,
            mysterySetNames = names
        )
    }

    @Test
    fun getRosaryPrayers_loadsJsonList() = runBlocking {
        val prayers = repository.getRosaryPrayers()

        assertTrue(prayers.isNotEmpty())
        assertEquals("Sign of the Cross", prayers.first().prayerName)
    }

    @Test
    fun mysterySetMatchesDayOfWeek() = runBlocking {
        val cases = mapOf(
            DayOfWeek.MONDAY to "Joyful Mysteries",
            DayOfWeek.SATURDAY to "Joyful Mysteries",
            DayOfWeek.TUESDAY to "Sorrowful Mysteries",
            DayOfWeek.FRIDAY to "Sorrowful Mysteries",
            DayOfWeek.WEDNESDAY to "Glorious Mysteries",
            DayOfWeek.SUNDAY to "Glorious Mysteries",
            DayOfWeek.THURSDAY to "Luminous Mysteries"
        )

        cases.forEach { (day, expectedName) ->
            val mysterySet = repository.getMysterySetForDay(day)
            assertNotNull(mysterySet)
            assertEquals(expectedName, mysterySet!!.name)
            assertEquals(5, mysterySet.mysteries.size)
        }
    }
}
