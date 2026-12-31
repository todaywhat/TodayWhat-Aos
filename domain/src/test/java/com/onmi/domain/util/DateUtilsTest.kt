package com.onmi.domain.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.Calendar

class DateUtilsTest {

    private fun calendarOf(year: Int, month: Int, day: Int): Calendar =
        Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, 12, 0)
        }

    @Test
    fun `수요일 기준 이번 주는 같은 주 월요일부터 일요일까지다`() {
        val dates = DateUtils.getWeekDates(weekOffset = 0, base = calendarOf(2026, 11, 18))

        assertEquals(
            listOf("20261116", "20261117", "20261118", "20261119", "20261120", "20261121", "20261122"),
            dates
        )
    }

    @Test
    fun `일요일은 그 주의 마지막 날로 취급한다`() {
        val dates = DateUtils.getWeekDates(weekOffset = 0, base = calendarOf(2026, 11, 22))

        assertEquals("20261116", dates.first())
        assertEquals("20261122", dates.last())
    }

    @Test
    fun `월요일은 그 주의 첫 날로 취급한다`() {
        val dates = DateUtils.getWeekDates(weekOffset = 0, base = calendarOf(2026, 11, 16))

        assertEquals("20261116", dates.first())
    }

    @Test
    fun `저번 주와 다음 주는 7일씩 이동한다`() {
        val base = calendarOf(2026, 11, 18)

        assertEquals("20261109", DateUtils.getWeekDates(weekOffset = -1, base = base).first())
        assertEquals("20261123", DateUtils.getWeekDates(weekOffset = 1, base = base).first())
    }

    @Test
    fun `연도 경계를 넘어가는 주를 계산한다`() {
        val dates = DateUtils.getWeekDates(weekOffset = 0, base = calendarOf(2026, 12, 31))

        assertEquals(
            listOf("20261228", "20261229", "20261230", "20261231", "20270101", "20270102", "20270103"),
            dates
        )
    }

    @Test
    fun `기준 Calendar를 변경하지 않는다`() {
        val base = calendarOf(2026, 11, 18)
        val before = base.timeInMillis

        DateUtils.getWeekDates(weekOffset = 1, base = base)

        assertEquals(before, base.timeInMillis)
    }
}
