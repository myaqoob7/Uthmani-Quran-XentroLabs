package com.uthmani.quran.holyquran.utils.helpers

import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateHelper {

    private val hijriMonths = arrayOf(
        "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani", "Jumada al-Ula", "Jumada al-Akhirah",
        "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qadah", "Dhu al-Hijjah"
    )

    /**
     * Today's Gregorian and Hijri (Umm al-Qura) date,
     * e.g. "Mon, 19 Oct 2026 · 7 Jumada al-Ula 1448".
     */
    fun gregorianAndHijriDate(locale: Locale = Locale.getDefault()): String {
        val now = Date()
        val gregorian = SimpleDateFormat("EEE, d MMM yyyy", locale).format(now)

        val islamic = IslamicCalendar(ULocale.forLocale(locale)).apply {
            calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
            time = now
        }
        val hijri = String.format(
            locale,
            "%d %s %d",
            islamic.get(IslamicCalendar.DAY_OF_MONTH),
            hijriMonths[islamic.get(IslamicCalendar.MONTH)],
            islamic.get(IslamicCalendar.YEAR)
        )
        return "$gregorian · $hijri"
    }
}
