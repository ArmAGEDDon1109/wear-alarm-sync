package com.wearalarmsync.phone

import android.content.Context
import android.util.Log
import com.wearalarmsync.common.AlarmToday
import com.wearalarmsync.common.WearSync

/**
 * Накапливает до [MAX] наблюдаемых будущих времён при смене системного «следующего» будильника.
 * На часах по [WearSync.KEY_TRIGGER_QUEUE] выбирается ближайшее кольцо, если API уже перескочило на второй сигнал.
 */
object AlarmQueueTracker {
    private const val TAG = "AlarmQueueTracker"
    private const val PREFS = "alarm_queue_tracker"
    private const val KEY_LAST_PRIMARY = "last_primary_ms"
    private const val KEY_SLOTS = "slots_csv"
    private const val MAX = 3

    fun clear(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_LAST_PRIMARY)
            .remove(KEY_SLOTS)
            .apply()
    }

    fun observePrimary(context: Context, primaryMs: Long, systemNextMs: Long): LongArray {
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val cached = prefs.getString(KEY_SLOTS, null)
            ?.split(',')
            ?.mapNotNull { it.trim().toLongOrNull() }
            .orEmpty()
        val sorted = updatedSlots(cached, primaryMs, now, systemNextMs)
        prefs.edit()
            .remove(KEY_LAST_PRIMARY)
            .putString(KEY_SLOTS, sorted.joinToString(","))
            .apply()
        Log.d(TAG, "observePrimary primary=$primaryMs -> queue=${sorted.contentToString()}")
        return sorted
    }

    internal fun updatedSlots(
        cached: List<Long>,
        primaryMs: Long,
        now: Long,
        systemNextMs: Long = primaryMs,
    ): LongArray {
        if (systemNextMs == WearSync.NO_ALARM || systemNextMs <= now) return longArrayOf()

        // The system's next alarm supersedes earlier cached times. Wear protects imminent rings.
        return (cached.filter { it > systemNextMs } + primaryMs)
            .filter { it > now && !AlarmToday.isExactMidnightLocal(it) }
            .distinct()
            .sorted()
            .take(MAX)
            .toLongArray()
    }
}
