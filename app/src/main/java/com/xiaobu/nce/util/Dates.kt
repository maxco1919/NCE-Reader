package com.xiaobu.nce.util

import java.util.Calendar

/**
 * 日期工具。使用 Calendar/SimpleDateFormat 而非 java.time，
 * 以便 minSdk 24 无需 desugaring。
 */
object Dates {

    fun keyOf(calendar: Calendar): String {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        return buildString {
            append(y)
            append('-')
            if (m < 10) append('0')
            append(m)
            append('-')
            if (d < 10) append('0')
            append(d)
        }
    }

    fun todayKey(): String = keyOf(Calendar.getInstance())

    /** 连续学习天数：今天没学则从昨天开始回看 */
    fun streak(days: Collection<String>): Int {
        if (days.isEmpty()) return 0
        val set = days.toHashSet()
        val cal = Calendar.getInstance()
        if (!set.contains(keyOf(cal))) cal.add(Calendar.DAY_OF_YEAR, -1)
        var count = 0
        while (set.contains(keyOf(cal))) {
            count++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return count
    }

    fun greeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 6 -> "夜深了"
            hour < 11 -> "早上好"
            hour < 14 -> "中午好"
            hour < 18 -> "下午好"
            else -> "晚上好"
        }
    }

    fun monthDay(): String {
        val c = Calendar.getInstance()
        return "${c.get(Calendar.MONTH) + 1} 月 ${c.get(Calendar.DAY_OF_MONTH)} 日"
    }

    fun formatDuration(seconds: Long): String {
        if (seconds < 60L) return "${seconds}秒"
        val minutes = seconds / 60L
        if (minutes < 60L) return "${minutes}分钟"
        val hours = minutes / 60L
        val rest = minutes % 60L
        return if (rest == 0L) "${hours}小时" else "${hours}小时${rest}分"
    }

    fun formatClock(millis: Long): String {
        val total = (millis / 1000).toInt()
        val m = total / 60
        val s = total % 60
        return buildString {
            if (m < 10) append('0')
            append(m)
            append(':')
            if (s < 10) append('0')
            append(s)
        }
    }
}
