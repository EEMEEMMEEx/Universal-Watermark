package com.universalwatermark.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OverlayUtils {

    fun getFormattedDate(date: Date, pattern: String, useThaiLocale: Boolean): String {
        val locale = if (useThaiLocale) Locale("th", "TH") else Locale.US
        val simpleDateFormat = SimpleDateFormat(pattern, locale)

        // Force Gregorian Calendar so that simpleDateFormat ALWAYS outputs the AD year initially.
        // This prevents the OS from pre-converting to Buddhist year, which breaks the replacement logic.
        val gregorianCalendar = java.util.Calendar.getInstance(java.util.TimeZone.getDefault(), Locale.US)
        gregorianCalendar.time = date
        simpleDateFormat.calendar = gregorianCalendar

        var formattedDate = simpleDateFormat.format(date)

        if (useThaiLocale) {
            val yearAD = gregorianCalendar.get(java.util.Calendar.YEAR)
            val yearBE = yearAD + 543

            if (pattern.contains("yyyy")) {
                formattedDate = formattedDate.replace(yearAD.toString(), yearBE.toString())
            } else if (pattern.contains("yy")) {
                val shortYearAD = yearAD.toString().takeLast(2)
                val shortYearBE = yearBE.toString().takeLast(2)
                val lastIndex = formattedDate.lastIndexOf(shortYearAD)
                if (lastIndex != -1) {
                    formattedDate = formattedDate.substring(0, lastIndex) + shortYearBE + formattedDate.substring(lastIndex + shortYearAD.length)
                }
            }
        }
        return formattedDate
    }
}
