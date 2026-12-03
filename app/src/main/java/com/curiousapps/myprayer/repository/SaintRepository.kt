package com.curiousapps.myprayer.repository

import android.content.Context
import com.curiousapps.myprayer.R
import com.curiousapps.myprayer.data.SaintPrayers
import com.curiousapps.myprayer.data.SaintPrayersItem
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

interface SaintRepository {
    suspend fun getSaints(): List<SaintPrayersItem>
}

@Singleton
class SaintRepositoryImpl private constructor(
    private val saintsLoader: () -> List<SaintPrayersItem>
) : SaintRepository {

    @Inject
    constructor(@ApplicationContext context: Context) : this(
        saintsLoader = { parseSaintPrayers(context) }
    )

    private val saintPrayers by lazy(saintsLoader)

    override suspend fun getSaints(): List<SaintPrayersItem> = saintPrayers

    companion object {
        fun forTest(saints: List<SaintPrayersItem>): SaintRepositoryImpl =
            SaintRepositoryImpl(saintsLoader = { saints })
    }
}

private fun parseSaintPrayers(context: Context): List<SaintPrayersItem> {
    return try {
        val inputStream = context.resources.openRawResource(R.raw.saint_prayers)
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        Gson().fromJson(jsonString, SaintPrayers::class.java)
    } catch (exception: Exception) {
        Timber.tag("SaintRepository").e(
            exception,
            context.getString(R.string.failed_to_parse_saint_prayers_json)
        )
        emptyList()
    }
}