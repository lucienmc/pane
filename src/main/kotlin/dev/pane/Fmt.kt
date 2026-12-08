package dev.pane

import java.util.Locale
import kotlin.math.abs

object Fmt {
    /** $492,329 */
    @JvmStatic
    fun money(v: Double): String = (if (v < 0) "-$" else "$") + String.format(Locale.US, "%,.0f", abs(v))

    /** $492.3K */
    @JvmStatic
    fun compact(v: Double): String {
        val a = abs(v)
        val s = when {
            a >= 1e9 -> String.format(Locale.US, "%.2fB", a / 1e9)
            a >= 1e6 -> String.format(Locale.US, "%.2fM", a / 1e6)
            a >= 1e4 -> String.format(Locale.US, "%.1fK", a / 1e3)
            else -> String.format(Locale.US, "%,.0f", a)
        }
        return (if (v < 0) "-$" else "$") + s
    }

    /** +$492.3K / -$12 */
    @JvmStatic
    fun signed(v: Double): String = (if (v >= 0) "+" else "-") + compact(abs(v))

    /** 3h 12m, 2d 4h, 45s */
    @JvmStatic
    fun duration(ms: Long): String {
        val s = maxOf(0, ms / 1000)
        val m = s / 60
        val h = m / 60
        val d = h / 24
        return when {
            d > 0 -> "${d}d ${h % 24}h"
            h > 0 -> "${h}h ${m % 60}m"
            m > 0 -> "${m}m"
            else -> "${s}s"
        }
    }

    /** Parses 1,234.56 */
    @JvmStatic
    fun amount(s: String): Double = s.replace(",", "").toDouble()

    private val CLOCK = java.time.format.DateTimeFormatter.ofPattern("HH:mm").withZone(java.time.ZoneId.systemDefault())

    /** 14:05, in this computer's time zone. */
    fun clock(t: Long): String = CLOCK.format(java.time.Instant.ofEpochMilli(t))
}
