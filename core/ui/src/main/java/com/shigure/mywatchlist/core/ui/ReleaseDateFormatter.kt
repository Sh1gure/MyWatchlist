package com.shigure.mywatchlist.core.ui

import java.text.DateFormat
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val releaseDatePatterns = listOf(
    ReleaseDatePattern("yyyy-MM-dd'T'HH:mm:ss", ReleaseDatePrecision.FULL_DATE),
    ReleaseDatePattern("yyyy-MM-dd", ReleaseDatePrecision.FULL_DATE),
    ReleaseDatePattern("yyyy", ReleaseDatePrecision.YEAR)
)

fun formatReleaseDate(releasedOn: String): String {
    val releaseDate = releaseDatePatterns.firstNotNullOfOrNull { releaseDatePattern ->
        SimpleDateFormat(releaseDatePattern.pattern, Locale.US)
            .apply {
                isLenient = false
                timeZone = utcTimeZone
            }
            .parseExact(releasedOn)
            ?.let { date -> ParsedReleaseDate(date, releaseDatePattern.precision) }
    } ?: return releasedOn

    return when (releaseDate.precision) {
        ReleaseDatePrecision.FULL_DATE -> dateFormatter.format(releaseDate.date)
        ReleaseDatePrecision.YEAR -> releaseDate.date.toReleaseYear()
    }
}

private val utcTimeZone = TimeZone.getTimeZone("UTC")

private val dateFormatter
    get() = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
        .apply { timeZone = utcTimeZone }

private data class ReleaseDatePattern(val pattern: String, val precision: ReleaseDatePrecision)

private data class ParsedReleaseDate(val date: Date, val precision: ReleaseDatePrecision)

private enum class ReleaseDatePrecision {
    FULL_DATE,
    YEAR
}

private fun Date.toReleaseYear(): String = Calendar.getInstance(utcTimeZone, Locale.US)
    .apply { time = this@toReleaseYear }
    .get(Calendar.YEAR)
    .toString()

private fun SimpleDateFormat.parseExact(value: String) = ParsePosition(0)
    .let { position ->
        parse(value, position)
            ?.takeIf { position.index == value.length && position.errorIndex == -1 }
    }
