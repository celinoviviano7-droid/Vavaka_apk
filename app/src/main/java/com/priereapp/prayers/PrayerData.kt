package com.priereapp.prayers

import com.priereapp.R

data class Prayer(
    val id: Int,
    val titleRes: Int,
    val categoryRes: Int,
    val textRes: Int
)

object PrayerData {
    val prayers = listOf(
        Prayer(1, R.string.prayer_1_title, R.string.prayer_1_cat, R.string.prayer_1_text),
        Prayer(2, R.string.prayer_2_title, R.string.prayer_2_cat, R.string.prayer_2_text),
        Prayer(3, R.string.prayer_3_title, R.string.prayer_3_cat, R.string.prayer_3_text),
        Prayer(4, R.string.prayer_4_title, R.string.prayer_4_cat, R.string.prayer_4_text),
        Prayer(5, R.string.prayer_5_title, R.string.prayer_5_cat, R.string.prayer_5_text),
        Prayer(6, R.string.prayer_6_title, R.string.prayer_6_cat, R.string.prayer_6_text),
        Prayer(7, R.string.prayer_7_title, R.string.prayer_7_cat, R.string.prayer_7_text),
        Prayer(8, R.string.prayer_8_title, R.string.prayer_8_cat, R.string.prayer_8_text),
        Prayer(9, R.string.prayer_9_title, R.string.prayer_9_cat, R.string.prayer_9_text)
    )

    val verseOfDayRes = Pair(
        R.string.verse_ref,
        R.string.verse_content
    )
}
