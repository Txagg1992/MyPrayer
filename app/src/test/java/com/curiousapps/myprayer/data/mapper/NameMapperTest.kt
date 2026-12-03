package com.curiousapps.myprayer.data.mapper

import org.junit.Assert.assertEquals
import org.junit.Test

class NameMapperTest {

    @Test
    fun ordinal_usesExpectedSuffixes() {
        assertEquals("1st", 1.toOrdinal())
        assertEquals("2nd", 2.toOrdinal())
        assertEquals("3rd", 3.toOrdinal())
        assertEquals("4th", 4.toOrdinal())
        assertEquals("11th", 11.toOrdinal())
        assertEquals("12th", 12.toOrdinal())
        assertEquals("13th", 13.toOrdinal())
        assertEquals("21st", 21.toOrdinal())
    }

    @Test
    fun singularMysterySetName_removesMysteriesSuffix() {
        assertEquals("Joyful Mystery", "Joyful Mysteries".toSingularMysterySetName())
    }

    @Test
    fun singularMysterySetName_keepsNameWithoutSuffix() {
        assertEquals("Custom Set", "Custom Set".toSingularMysterySetName())
    }
}
