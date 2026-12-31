package com.rogo.spending.tracker.util

import com.rogo.spending.tracker.util.Constants.JAKARTA_TIMEZONE
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

fun LocalDate.firstDayOfYear(): LocalDate = this.with(TemporalAdjusters.firstDayOfYear())

fun LocalDate.lastDayOfYear(): LocalDate = this.with(TemporalAdjusters.lastDayOfYear())

fun LocalDate.isEndOfMonth(): Boolean = this == LocalDate.now().with(TemporalAdjusters.lastDayOfMonth())

fun LocalDate.isTodayDateEquals(date: Int): Boolean = this == LocalDate.now().withDayOfMonth(date)

fun LocalDate.toInstant(): Instant = this.atStartOfDay(ZoneId.of(JAKARTA_TIMEZONE)).toInstant()

object Constants {
    const val JAKARTA_TIMEZONE = "Asia/Jakarta"
}
