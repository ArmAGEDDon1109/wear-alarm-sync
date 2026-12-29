package com.wearalarmsync.phone

import com.wearalarmsync.common.WearSync
import org.junit.Assert.assertArrayEquals
import org.junit.Test

class AlarmQueueTrackerTest {
    private val now = 1_798_577_640_123L
    private val snoozed = now + 9 * 60_000
    private val morning = now + 7 * 3_600_000
    private val later = morning + 3_600_000

    @Test
    fun `cancelling a snooze removes it from the queue across repeated syncs`() {
        val cached = listOf(snoozed, morning, later)
        val next = AlarmQueueTracker.updatedSlots(cached, morning, now)
        assertArrayEquals(longArrayOf(morning, later), next)
        assertArrayEquals(next, AlarmQueueTracker.updatedSlots(next.toList(), morning, now))
    }

    @Test
    fun `adding an earlier alarm preserves later alarms and limits the queue`() {
        val cached = listOf(now, morning, later, later, later + 60_000)
        assertArrayEquals(longArrayOf(snoozed, morning, later), AlarmQueueTracker.updatedSlots(cached, snoozed, now))
    }

    @Test
    fun `no system alarm clears stale slots`() {
        assertArrayEquals(longArrayOf(), AlarmQueueTracker.updatedSlots(listOf(morning), WearSync.NO_ALARM, now))
    }

    @Test
    fun `a filtered system alarm does not erase later allowed alarms`() {
        val cached = listOf(snoozed, morning, later)
        val next = AlarmQueueTracker.updatedSlots(cached, WearSync.NO_ALARM, now, morning)
        assertArrayEquals(longArrayOf(later), next)
    }
}
