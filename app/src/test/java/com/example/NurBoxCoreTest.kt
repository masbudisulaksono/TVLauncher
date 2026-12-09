package com.example

import com.example.data.LauncherSettings
import com.example.doa.DailyDoaRepository
import com.example.prayer.PrayerTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class NurBoxCoreTest {

    @Test
    fun prayerScheduleProducesSixOrderedTimesForJakarta() {
        val prevTz = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Jakarta"))
            val cal = Calendar.getInstance().apply {
                set(2026, Calendar.DECEMBER, 1, 10, 0, 0)
            }
            val settings = LauncherSettings(
                latitude = -6.2088,
                longitude = 106.8456,
                cityName = "Jakarta"
            )
            val schedule = PrayerTimeCalculator.calculateSchedule(cal.timeInMillis, settings)
            assertEquals(6, schedule.items.size)
            for (i in 0 until schedule.items.size - 1) {
                assertTrue(
                    "Prayer ${schedule.items[i].name} should precede ${schedule.items[i + 1].name}",
                    schedule.items[i].timeMillis < schedule.items[i + 1].timeMillis
                )
            }
            assertEquals("Dzuhur", schedule.nextPrayer?.name)
            assertTrue(schedule.hijriDate.formatted.endsWith("H"))
        } finally {
            TimeZone.setDefault(prevTz)
        }
    }

    @Test
    fun dailyDoaRotatesEvery30Minutes() {
        val base = 1_700_000_000_000L
        val slot1 = DailyDoaRepository.getRotationState(base, 0)
        val slot2 = DailyDoaRepository.getRotationState(base + DailyDoaRepository.ROTATION_INTERVAL_MS, 0)
        assertNotEquals(slot1.currentDoa.id, slot2.currentDoa.id)
    }
}
