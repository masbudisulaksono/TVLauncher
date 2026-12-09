package com.example.prayer

import com.example.data.LauncherSettings
import com.example.data.PrayerMethod
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PrayerTimeItem(
    val id: String,
    val name: String,
    val timeMillis: Long,
    val formattedTime: String,
    val isAdzanCapable: Boolean,
    val isAdzanEnabled: Boolean,
    val isNext: Boolean
)

data class HijriDateInfo(
    val day: Int,
    val monthNumber: Int,
    val monthName: String,
    val year: Int,
    val formatted: String
)

data class PrayerScheduleState(
    val items: List<PrayerTimeItem>,
    val nextPrayer: PrayerTimeItem?,
    val countdownText: String,
    val hijriDate: HijriDateInfo,
    val gregorianDateText: String
)

object PrayerTimeCalculator {

    private val indonesianDays = arrayOf(
        "", "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"
    )
    private val indonesianMonths = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )
    private val hijriMonths = arrayOf(
        "Muharram", "Safar", "Rabi'ul Awal", "Rabi'ul Akhir",
        "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban",
        "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
    )

    fun calculateSchedule(
        nowMillis: Long,
        settings: LauncherSettings
    ): PrayerScheduleState {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val todayTimes = computeDayTimes(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            lat = settings.latitude,
            lon = settings.longitude,
            tzOffsetHours = getTimezoneOffsetHours(nowMillis),
            method = settings.calculationMethod
        )

        val rawItems = listOf(
            Triple("subuh", "Subuh", todayTimes.fajr) to (true to settings.adzanSubuhEnabled),
            Triple("terbit", "Terbit", todayTimes.sunrise) to (false to false),
            Triple("dzuhur", "Dzuhur", todayTimes.dhuhr) to (true to settings.adzanDzuhurEnabled),
            Triple("ashar", "Ashar", todayTimes.asr) to (true to settings.adzanAsharEnabled),
            Triple("maghrib", "Maghrib", todayTimes.maghrib) to (true to settings.adzanMaghribEnabled),
            Triple("isya", "Isya", todayTimes.isha) to (true to settings.adzanIsyaEnabled)
        )

        var nextIndex = rawItems.indexOfFirst { (triple, _) ->
            hoursToMillis(cal, triple.third) > nowMillis
        }

        // If all today's prayers have passed, next prayer is tomorrow's Subuh
        val tomorrowSubuhMillis: Long? = if (nextIndex == -1) {
            val tomorrow = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_MONTH, 1)
            }
            val tomorrowTimes = computeDayTimes(
                year = tomorrow.get(Calendar.YEAR),
                month = tomorrow.get(Calendar.MONTH) + 1,
                day = tomorrow.get(Calendar.DAY_OF_MONTH),
                lat = settings.latitude,
                lon = settings.longitude,
                tzOffsetHours = getTimezoneOffsetHours(tomorrow.timeInMillis),
                method = settings.calculationMethod
            )
            hoursToMillis(tomorrow, tomorrowTimes.fajr)
        } else {
            null
        }

        val items = rawItems.mapIndexed { index, (triple, adzanPair) ->
            val (id, name, hourDecimal) = triple
            val millis = hoursToMillis(cal, hourDecimal)
            PrayerTimeItem(
                id = id,
                name = name,
                timeMillis = millis,
                formattedTime = formatHourDecimal(hourDecimal),
                isAdzanCapable = adzanPair.first,
                isAdzanEnabled = settings.adzanEnabled && adzanPair.second,
                isNext = index == nextIndex
            )
        }

        val nextPrayer = if (nextIndex != -1) {
            items[nextIndex]
        } else if (tomorrowSubuhMillis != null) {
            val tomorrowCal = Calendar.getInstance().apply { timeInMillis = tomorrowSubuhMillis }
            val hh = tomorrowCal.get(Calendar.HOUR_OF_DAY)
            val mm = tomorrowCal.get(Calendar.MINUTE)
            PrayerTimeItem(
                id = "subuh",
                name = "Subuh",
                timeMillis = tomorrowSubuhMillis,
                formattedTime = String.format("%02d:%02d", hh, mm),
                isAdzanCapable = true,
                isAdzanEnabled = settings.adzanEnabled && settings.adzanSubuhEnabled,
                isNext = true
            )
        } else {
            null
        }

        val countdownText = if (nextPrayer != null) {
            val diffSec = ((nextPrayer.timeMillis - nowMillis) / 1000L).coerceAtLeast(0L)
            val h = diffSec / 3600L
            val m = (diffSec % 3600L) / 60L
            val s = diffSec % 60L
            String.format("%02d:%02d:%02d", h, m, s)
        } else {
            "00:00:00"
        }

        val dayName = indonesianDays[cal.get(Calendar.DAY_OF_WEEK)]
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        val monthName = indonesianMonths[cal.get(Calendar.MONTH)]
        val yearNum = cal.get(Calendar.YEAR)
        val gregorianText = "$dayName, $dayNum $monthName $yearNum"

        val hijri = computeHijriDate(
            year = yearNum,
            month = cal.get(Calendar.MONTH) + 1,
            day = dayNum,
            adjustmentDays = settings.hijriAdjustmentDays
        )

        return PrayerScheduleState(
            items = items,
            nextPrayer = nextPrayer,
            countdownText = countdownText,
            hijriDate = hijri,
            gregorianDateText = gregorianText
        )
    }

    private fun getTimezoneOffsetHours(timeMillis: Long): Double {
        return TimeZone.getDefault().getOffset(timeMillis) / 3_600_000.0
    }

    private fun hoursToMillis(dayBaseCal: Calendar, decimalHours: Double): Long {
        val totalMinutes = kotlin.math.round(decimalHours * 60.0).toInt()
        val hour = (totalMinutes / 60).mod(24)
        val minute = totalMinutes % 60
        return (dayBaseCal.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun formatHourDecimal(decimalHours: Double): String {
        val normalized = ((decimalHours % 24.0) + 24.0) % 24.0
        val totalMinutes = kotlin.math.round(normalized * 60.0).toInt()
        val hour = (totalMinutes / 60) % 24
        val minute = totalMinutes % 60
        return String.format("%02d:%02d", hour, minute)
    }

    private data class DayPrayerHours(
        val fajr: Double,
        val sunrise: Double,
        val dhuhr: Double,
        val asr: Double,
        val maghrib: Double,
        val isha: Double
    )

    private fun computeDayTimes(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lon: Double,
        tzOffsetHours: Double,
        method: PrayerMethod
    ): DayPrayerHours {
        val jd = julianDate(year, month, day) - lon / (15.0 * 24.0)
        val decl = sunDeclination(jd)
        val eqt = equationOfTime(jd)

        val dhuhr = 12.0 + tzOffsetHours - (lon / 15.0) - eqt
        val sunrise = dhuhr - hourAngle(lat, decl, 0.833)
        val sunset = dhuhr + hourAngle(lat, decl, 0.833)
        val fajr = dhuhr - hourAngle(lat, decl, method.fajrAngle)
        val asr = dhuhr + asrHourAngle(lat, decl, 1.0)
        val isha = if (method.ishaMinutesAfterMaghrib != null) {
            sunset + (method.ishaMinutesAfterMaghrib / 60.0)
        } else {
            dhuhr + hourAngle(lat, decl, method.ishaAngle)
        }

        // Standard +2 minute ihtiyat safety margin for Kemenag RI
        val ihtiyat = if (method == PrayerMethod.KEMENAG) 2.0 / 60.0 else 0.0
        return DayPrayerHours(
            fajr = fajr + ihtiyat,
            sunrise = sunrise,
            dhuhr = dhuhr + ihtiyat,
            asr = asr + ihtiyat,
            maghrib = sunset + ihtiyat,
            isha = isha + ihtiyat
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunDeclination(jd: Double): Double {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        return asinDeg(sinDeg(e) * sinDeg(l))
    }

    private fun equationOfTime(jd: Double): Double {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val raFixed = ((ra % 24.0) + 24.0) % 24.0
        var eqt = q / 15.0 - raFixed
        if (eqt > 12.0) eqt -= 24.0
        if (eqt < -12.0) eqt += 24.0
        return eqt
    }

    private fun hourAngle(lat: Double, decl: Double, angle: Double): Double {
        val numerator = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val denominator = cosDeg(lat) * cosDeg(decl)
        val cosH = (numerator / denominator).coerceIn(-1.0, 1.0)
        return acosDeg(cosH) / 15.0
    }

    private fun asrHourAngle(lat: Double, decl: Double, shadowFactor: Double): Double {
        val angle = -atanDeg(1.0 / (shadowFactor + tanDeg(kotlin.math.abs(lat - decl))))
        return hourAngle(lat, decl, angle)
    }

    /**
     * Pure Kotlin Kuwaiti / Tabular Hijri conversion so Android 5+ (API 21+)
     * gets consistent Hijri dates without requiring API 24+ ICU IslamicCalendar.
     */
    fun computeHijriDate(
        year: Int,
        month: Int,
        day: Int,
        adjustmentDays: Int = 0
    ): HijriDateInfo {
        val cal = Calendar.getInstance().apply {
            set(year, month - 1, day, 12, 0, 0)
            add(Calendar.DAY_OF_MONTH, adjustmentDays)
        }
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)

        var m = gm
        var y = gy
        if (m < 3) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        var b = 2 - a + floor(a / 4.0)
        if (y < 1583) b = 0.0
        if (y == 1582) {
            if (m > 10) b = -10.0
            if (m == 10) {
                b = 0.0
                if (gd > 4) b = -10.0
            }
        }
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + gd + b - 1524.0

        val iyear = 10631.0 / 30.0
        val epochastro = 1948084.0
        val shift1 = 8.01 / 60.0

        var z = jd - epochastro
        val cyc = floor(z / 10631.0)
        z -= 10631.0 * cyc
        val j = floor((z - shift1) / iyear)
        val iy = 30.0 * cyc + j
        z -= floor(j * iyear + shift1)
        var im = floor((z + 28.5001) / 29.5)
        if (im == 13.0) im = 12.0
        val id = z - floor(29.5001 * im - 29.0)

        val hDay = id.toInt().coerceIn(1, 30)
        val hMonth = im.toInt().coerceIn(1, 12)
        val hYear = iy.toInt()
        val monthName = hijriMonths[hMonth - 1]
        return HijriDateInfo(
            day = hDay,
            monthNumber = hMonth,
            monthName = monthName,
            year = hYear,
            formatted = "$hDay $monthName $hYear H"
        )
    }

    private fun fixAngle(a: Double): Double = ((a % 360.0) + 360.0) % 360.0
    private fun sinDeg(d: Double): Double = sin(Math.toRadians(d))
    private fun cosDeg(d: Double): Double = cos(Math.toRadians(d))
    private fun tanDeg(d: Double): Double = tan(Math.toRadians(d))
    private fun asinDeg(x: Double): Double = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double): Double = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun atanDeg(x: Double): Double = Math.toDegrees(atan(x))
    private fun atan2Deg(y: Double, x: Double): Double = Math.toDegrees(atan2(y, x))
}
