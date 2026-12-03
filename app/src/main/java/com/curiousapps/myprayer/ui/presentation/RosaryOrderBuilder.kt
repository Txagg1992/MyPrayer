package com.curiousapps.myprayer.ui.presentation

import android.content.Context
import com.curiousapps.myprayer.R
import com.curiousapps.myprayer.data.PrayerAudio
import com.curiousapps.myprayer.data.RosaryMysterySet
import com.curiousapps.myprayer.data.RosaryPrayersItem
import com.curiousapps.myprayer.data.mapper.toOrdinal
import com.curiousapps.myprayer.data.mapper.toSingularMysterySetName
import com.curiousapps.myprayer.ui.theme.AppDimens.FIVE
import com.curiousapps.myprayer.ui.theme.AppDimens.ONE
import com.curiousapps.myprayer.ui.theme.AppDimens.TEN
import com.curiousapps.myprayer.ui.theme.AppDimens.THREE
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class RosaryOrderBuilder private constructor(
    private val resourceString: (Int) -> String
) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        resourceString = { resourceId -> context.getString(resourceId) }
    )

    constructor() : this(::defaultResourceString)

    fun build(
        prayerList: List<RosaryPrayersItem>,
        mysterySet: RosaryMysterySet?
    ): List<RosaryPrayersItem> {
        val byName = prayerList.associateBy { it.prayerName }
        val display = mutableListOf<RosaryPrayersItem>()

        fun add(name: String, count: Int = ONE) {
            val prayer = byName[name] ?: return
            repeat(count) { display.add(prayer) }
        }

        add(resourceString(R.string.sign_of_the_cross))
        add(resourceString(R.string.apostle_s_creed))
        add(resourceString(R.string.lord_s_prayer))
        add(resourceString(R.string.hail_mary), count = THREE)
        add(resourceString(R.string.glory_be))

        repeat(FIVE) { decadeIndex ->
            val mystery = mysterySet?.mysteries?.getOrNull(decadeIndex)
            if (mystery != null) {
                display.add(
                    RosaryPrayersItem(
                        id = -(decadeIndex + 1),
                        prayerName = buildMysteryAnnouncementName(
                            decadeNumber = decadeIndex + ONE,
                            mysterySetName = mysterySet.name,
                            mysteryName = mystery.name
                        ),
                        prayerText = "${mystery.scripture} ${mystery.meditation}",
                        audio = mystery.audioFile
                    )
                )
            }

            add(resourceString(R.string.lord_s_prayer))
            add(resourceString(R.string.hail_mary), count = TEN)
            add(resourceString(R.string.glory_be))
            add(resourceString(R.string.fatima_prayer))
        }

        add(resourceString(R.string.hail_holy_queen))
        add(resourceString(R.string.concluding_prayer))
        add(resourceString(R.string.sign_of_the_cross))

        return display
    }

    private fun buildMysteryAnnouncementName(
        decadeNumber: Int,
        mysterySetName: String,
        mysteryName: String
    ): String {
        val ordinal = decadeNumber.toOrdinal()
        val setDisplayName = mysterySetName.toSingularMysterySetName()
        return "$ordinal $setDisplayName: $mysteryName"
    }


}

private fun defaultResourceString(resourceId: Int): String {
    return when (resourceId) {
        R.string.sign_of_the_cross -> "Sign of the Cross"
        R.string.apostle_s_creed -> "Apostle's Creed"
        R.string.lord_s_prayer -> "Lord's Prayer"
        R.string.hail_mary -> "Hail Mary"
        R.string.glory_be -> "Glory Be"
        R.string.fatima_prayer -> "Fatima Prayer"
        R.string.hail_holy_queen -> "Hail Holy Queen"
        R.string.concluding_prayer -> "Concluding Prayer"
        else -> ""
    }
}
