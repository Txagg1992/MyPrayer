package com.curiousapps.myprayer.repository

import kotlinx.coroutines.runBlocking
import com.curiousapps.myprayer.data.SaintPrayersItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
class SaintRepositoryTest {

    private lateinit var repository: SaintRepositoryImpl

    @Before
    fun setUpRepository() {
        repository = SaintRepositoryImpl.forTest(
            listOf(SaintPrayersItem(1, "Prayer to Archangel – Michael", "Text"))
        )
    }

    @Test
    fun getSaints_loadsJsonList() = runBlocking {
        val saints = repository.getSaints()

        assertTrue(saints.isNotEmpty())
        assertEquals("Prayer to Archangel – Michael", saints.first().prayerName)
    }
}
