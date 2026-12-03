package com.curiousapps.myprayer.repository

import android.content.Context
import com.curiousapps.myprayer.R
import com.curiousapps.myprayer.data.RosaryMysteriesResponse
import com.curiousapps.myprayer.data.RosaryMysterySet
import com.curiousapps.myprayer.data.RosaryPrayers
import com.curiousapps.myprayer.data.RosaryPrayersItem
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import java.time.DayOfWeek
import javax.inject.Inject
import javax.inject.Singleton

interface PrayerRepository {
    suspend fun getRosaryPrayers(): List<RosaryPrayersItem>
    suspend fun getMysterySetForDay(dayOfWeek: DayOfWeek): RosaryMysterySet?
}

@Singleton
class PrayerRepositoryImpl private constructor(
    private val rosaryPrayersLoader: () -> List<RosaryPrayersItem>,
    private val mysterySetsLoader: () -> List<RosaryMysterySet>,
    private val mysterySetNameForDay: (DayOfWeek) -> String
) : PrayerRepository {

    @Inject
    constructor(@ApplicationContext context: Context) : this(
        rosaryPrayersLoader = { parseRosaryPrayerList(context) },
        mysterySetsLoader = { parseRosaryMysterySets(context) },
        mysterySetNameForDay = { dayOfWeek ->
            when (dayOfWeek) {
                DayOfWeek.MONDAY, DayOfWeek.SATURDAY -> context.getString(R.string.joyful_mysteries)
                DayOfWeek.TUESDAY, DayOfWeek.FRIDAY -> context.getString(R.string.sorrowful_mysteries)
                DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY -> context.getString(R.string.glorious_mysteries)
                DayOfWeek.THURSDAY -> context.getString(R.string.luminous_mysteries)
            }
        }
    )

    private val rosaryPrayers by lazy(rosaryPrayersLoader)
    private val rosaryMysterySets by lazy(mysterySetsLoader)

    override suspend fun getRosaryPrayers(): List<RosaryPrayersItem> = rosaryPrayers

    override suspend fun getMysterySetForDay(dayOfWeek: DayOfWeek): RosaryMysterySet? {
        val expectedSetName = mysterySetNameForDay(dayOfWeek)
        return rosaryMysterySets.firstOrNull { it.name == expectedSetName }
    }

    companion object {
        fun forTest(
            rosaryPrayers: List<RosaryPrayersItem>,
            mysterySets: List<RosaryMysterySet>,
            mysterySetNames: Map<DayOfWeek, String>
        ): PrayerRepositoryImpl = PrayerRepositoryImpl(
            rosaryPrayersLoader = { rosaryPrayers },
            mysterySetsLoader = { mysterySets },
            mysterySetNameForDay = { mysterySetNames[it].orEmpty() }
        )
    }
}

private fun parseRosaryPrayerList(context: Context): List<RosaryPrayersItem> {
    return try {
        val inputStream = context.resources.openRawResource(R.raw.rosary_prayers)
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        Gson().fromJson(jsonString, RosaryPrayers::class.java)
    } catch (exception: Exception) {
        Timber.tag("RosaryRepository").e(
            exception,
            context.getString(R.string.failed_to_parse_rosary_prayers_json)
        )
        emptyList()
    }
}

private fun parseRosaryMysterySets(context: Context): List<RosaryMysterySet> {
    return try {
        val inputStream = context.resources.openRawResource(R.raw.rosary_mysteries)
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        Gson().fromJson(jsonString, RosaryMysteriesResponse::class.java).mysterySets
    } catch (exception: Exception) {
        Timber.tag("RosaryRepository").e(
            exception,
            context.getString(R.string.failed_to_parse_rosary_mysteries_json)
        )
        emptyList()
    }
}