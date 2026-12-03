package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.engine.GameDetector
import com.example.engine.HardwareTelemetryMonitor
import com.example.engine.SystemOptimizer
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches RoK Booster`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("RoK Booster", appName)
    }

    @Test
    fun `game detector pins Rise of Kingdoms as primary target`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val detector = GameDetector(context)
        val games = detector.buildGameDashboardList(
            userAddedPackages = emptySet(),
            hasUsageAccess = false
        )
        assertTrue(games.isNotEmpty())
        assertTrue(games.first().isPrimaryRok)
        assertEquals("Rise of Kingdoms", games.first().displayName)
    }

    @Test
    fun `safe cache cleaner deletes cache without touching user filesDir`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cacheFile = File(context.cacheDir, "temp_shader.tmp").apply {
            writeText("temporary cache bytes")
        }
        val userSaveFile = File(context.filesDir, "user_profile.dat").apply {
            writeText("important saved data")
        }

        val telemetry = HardwareTelemetryMonitor(context)
        val detector = GameDetector(context)
        val optimizer = SystemOptimizer(context, telemetry, detector)

        val freed = optimizer.cleanSafeLocalCache()
        assertTrue(freed > 0L)
        assertFalse(cacheFile.exists())
        assertTrue(userSaveFile.exists())
    }
}
