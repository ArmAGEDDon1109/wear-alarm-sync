package com.wearalarmsync.phone

import com.wearalarmsync.AlarmSyncPrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlarmSourceAppsTest {

    @Test
    fun `missing selection differs from explicitly disabling all sources`() {
        assertNull(AlarmSyncPrefs.parsePackages(null))
        assertEquals(emptySet<String>(), AlarmSyncPrefs.parsePackages(""))
    }

    @Test
    fun `saved sources retain custom packages and ignore duplicate entries`() {
        assertEquals(setOf("a.clock", "b.clock"), AlarmSyncPrefs.parsePackages("a.clock, b.clock,,a.clock"))
    }

    @Test
    fun `first launch without any sources has no defaults`() {
        assertEquals(emptySet<String>(), AlarmSourceApps.defaultAllowedPackages(emptyList()))
    }

    @Test
    fun `first launch prefers all discovered preferred clocks`() {
        val apps = listOf(
            AlarmSourceApp("custom.clock", "Custom", AlarmSourceKind.CLOCK),
            AlarmSourceApp("com.android.deskclock", "Clock", AlarmSourceKind.CLOCK),
            AlarmSourceApp("com.oneplus.deskclock", "OnePlus", AlarmSourceKind.OBSERVED),
        )
        assertEquals(
            setOf("com.android.deskclock", "com.oneplus.deskclock"),
            AlarmSourceApps.defaultAllowedPackages(apps),
        )
    }

    @Test
    fun `observed sources remain eligible without clock handlers`() {
        val app = AlarmSourceApp("custom.alarm", "Alarm", AlarmSourceKind.OBSERVED)
        assertEquals(setOf(app.packageName), AlarmSourceApps.defaultAllowedPackages(listOf(app)))
    }
}
