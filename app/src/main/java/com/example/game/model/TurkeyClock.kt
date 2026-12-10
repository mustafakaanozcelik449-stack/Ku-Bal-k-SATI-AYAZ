package com.example.game.model

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class TurkeySeason(
    val title: String,
    val badgeColorHex: Long,
    val foliageR: Float,
    val foliageG: Float,
    val foliageB: Float,
    val defaultTempC: Int
) {
    KIS("Kış", 0xFF64B5F6, 0.72f, 0.80f, 0.76f, 7),
    ILKBAHAR("İlkbahar", 0xFF81C784, 0.94f, 1.04f, 0.88f, 17),
    YAZ("Yaz", 0xFFFFB74D, 0.98f, 1.00f, 0.78f, 29),
    SONBAHAR("Sonbahar", 0xFFE57373, 1.12f, 0.78f, 0.56f, 15)
}

data class TurkeyTimeInfo(
    val season: TurkeySeason,
    val month: Int,
    val dayOfMonth: Int,
    val dayOfYear: Int,
    val hour: Int,
    val minute: Int,
    val second: Int,
    val timeOfDay: Float,
    val sunriseHour: Float,
    val sunsetHour: Float,
    val dateKey: String
) {
    val isNight: Boolean
        get() = TurkeyClock.isNight(timeOfDay, sunriseHour, sunsetHour)

    val isSunsetOrDawn: Boolean
        get() = TurkeyClock.isTwilight(timeOfDay, sunriseHour, sunsetHour)

    val formattedTime: String
        get() = String.format(Locale.US, "%02d:%02d", hour, minute)

    val daylightSummary: String
        get() {
            val srH = sunriseHour.toInt()
            val srM = ((sunriseHour - srH) * 60f).toInt().coerceIn(0, 59)
            val ssH = sunsetHour.toInt()
            val ssM = ((sunsetHour - ssH) * 60f).toInt().coerceIn(0, 59)
            return String.format(Locale.US, "Gün Doğumu %02d:%02d • Gün Batımı %02d:%02d", srH, srM, ssH, ssM)
        }
}

object TurkeyClock {

    val timeZone: TimeZone = TimeZone.getTimeZone("Europe/Istanbul")

    fun seasonForMonth(month1To12: Int): TurkeySeason = when (month1To12) {
        12, 1, 2 -> TurkeySeason.KIS
        3, 4, 5 -> TurkeySeason.ILKBAHAR
        6, 7, 8 -> TurkeySeason.YAZ
        else -> TurkeySeason.SONBAHAR
    }

    /**
     * Computes realistic Turkish (permanent UTC+3, ~40°N) sunrise & sunset hours
     * by day of year (1..366):
     * - Winter Solstice (~Dec 21, doy 355): sunrise ~08:11, sunset ~17:39
     * - Summer Solstice (~Jun 21, doy 172): sunrise ~05:25, sunset ~20:26
     */
    fun solarBoundsForDayOfYear(dayOfYear: Int): Pair<Float, Float> {
        val seasonalCos = cos(2.0 * PI * (dayOfYear - 172) / 365.0).toFloat()
        val sunrise = (6.80f - 1.38f * seasonalCos).coerceIn(5.0f, 8.6f)
        val sunset = (19.04f + 1.39f * seasonalCos).coerceIn(17.2f, 20.8f)
        return sunrise to sunset
    }

    @Volatile
    private var cachedSecondBucket: Long = -1L
    @Volatile
    private var cachedSnapshotValue: TurkeyTimeInfo? = null

    fun cachedSnapshot(nowMs: Long = System.currentTimeMillis()): TurkeyTimeInfo {
        val sec = nowMs / 1000L
        val existing = cachedSnapshotValue
        if (existing != null && cachedSecondBucket == sec) return existing
        val fresh = snapshot(nowMs)
        cachedSnapshotValue = fresh
        cachedSecondBucket = sec
        return fresh
    }

    fun snapshot(nowMs: Long = System.currentTimeMillis()): TurkeyTimeInfo {
        val cal = Calendar.getInstance(timeZone)
        cal.timeInMillis = nowMs
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val dom = cal.get(Calendar.DAY_OF_MONTH)
        val doy = cal.get(Calendar.DAY_OF_YEAR)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)
        val tod = ((hour * 3600f + minute * 60f + second) / 86400f).coerceIn(0f, 0.9999f)
        val (sr, ss) = solarBoundsForDayOfYear(doy)
        val key = String.format(Locale.US, "%04d-%02d-%02d", year, month, dom)
        return TurkeyTimeInfo(
            season = seasonForMonth(month),
            month = month,
            dayOfMonth = dom,
            dayOfYear = doy,
            hour = hour,
            minute = minute,
            second = second,
            timeOfDay = tod,
            sunriseHour = sr,
            sunsetHour = ss,
            dateKey = key
        )
    }

    fun currentTimeOfDay(nowMs: Long = System.currentTimeMillis()): Float =
        cachedSnapshot(nowMs).timeOfDay

    fun isNight(timeOfDay: Float, sunriseHour: Float, sunsetHour: Float): Boolean {
        val h = (timeOfDay.coerceIn(0f, 1f)) * 24f
        return h < sunriseHour - 0.35f || h > sunsetHour + 0.45f
    }

    fun isNight(timeOfDay: Float, nowMs: Long = System.currentTimeMillis()): Boolean {
        val info = cachedSnapshot(nowMs)
        return isNight(timeOfDay, info.sunriseHour, info.sunsetHour)
    }

    fun isTwilight(timeOfDay: Float, sunriseHour: Float, sunsetHour: Float): Boolean {
        val h = (timeOfDay.coerceIn(0f, 1f)) * 24f
        val isDawn = h in (sunriseHour - 0.35f)..(sunriseHour + 0.85f)
        val isDusk = h in (sunsetHour - 0.95f)..(sunsetHour + 0.45f)
        return isDawn || isDusk
    }

    fun isTwilight(timeOfDay: Float, nowMs: Long = System.currentTimeMillis()): Boolean {
        val info = cachedSnapshot(nowMs)
        return isTwilight(timeOfDay, info.sunriseHour, info.sunsetHour)
    }

    /**
     * Zero-allocation 3D solar arc coordinates written into out[0..2].
     */
    fun sunWorldPositionInto(
        out: FloatArray,
        timeOfDay: Float,
        dayOfYear: Int,
        season: TurkeySeason
    ) {
        val (sr, ss) = solarBoundsForDayOfYear(dayOfYear)
        val h = timeOfDay.coerceIn(0f, 1f) * 24f
        val progress = ((h - sr) / (ss - sr).coerceAtLeast(1f)).coerceIn(0f, 1f)
        val arcAngle = progress * PI.toFloat()
        val maxAltitude = when (season) {
            TurkeySeason.YAZ -> 48f
            TurkeySeason.ILKBAHAR -> 39f
            TurkeySeason.SONBAHAR -> 33f
            TurkeySeason.KIS -> 24f
        }
        out[0] = cos(arcAngle) * 78f
        out[1] = 6f + sin(arcAngle) * maxAltitude
        out[2] = -20f + sin(arcAngle) * 44f
    }

    fun sunWorldPosition(
        timeOfDay: Float,
        dayOfYear: Int,
        season: TurkeySeason
    ): Triple<Float, Float, Float> {
        val out = FloatArray(3)
        sunWorldPositionInto(out, timeOfDay, dayOfYear, season)
        return Triple(out[0], out[1], out[2])
    }
}
