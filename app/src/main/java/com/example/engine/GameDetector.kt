package com.example.engine

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.model.BattlePreset
import com.example.model.GraphicsTier
import com.example.model.LaunchableAppEntry
import com.example.model.TrackedGame
import java.util.Calendar

class GameDetector(private val context: Context) {

    companion object {
        const val ROK_GLOBAL_PKG = "com.lilithgame.roc.gp"
        private val ROK_PACKAGES = setOf(
            ROK_GLOBAL_PKG,
            "com.lilithgames.rok.offical.cn",
            "com.lilithgame.rok.vn",
            "com.lilithgame.rok.kr"
        )

        private val KNOWN_STRATEGY_AND_GAME_PACKAGES = mapOf(
            ROK_GLOBAL_PKG to "Rise of Kingdoms",
            "com.lilithgames.rok.offical.cn" to "Rise of Kingdoms (CN)",
            "com.lilithgame.rok.vn" to "Rise of Kingdoms (VN)",
            "com.farlightgames.samo.gp" to "Call of Dragons",
            "com.gof.global" to "Whiteout Survival",
            "com.topgamesinc.evony" to "Evony: The King's Return",
            "com.supercell.clashofclans" to "Clash of Clans",
            "com.supercell.clashroyale" to "Clash Royale",
            "com.supercell.brawlstars" to "Brawl Stars",
            "com.mobile.legends" to "Mobile Legends: Bang Bang",
            "com.tencent.ig" to "PUBG MOBILE",
            "com.activision.callofduty.shooter" to "Call of Duty: Mobile",
            "com.miHoYo.GenshinImpact" to "Genshin Impact",
            "com.HoYoverse.hkrpgoversea" to "Honkai: Star Rail",
            "com.riotgames.league.wildrift" to "League of Legends: Wild Rift",
            "com.dts.freefireth" to "Free Fire",
            "com.roblox.client" to "Roblox"
        )
    }

    fun getAllLaunchableApps(): List<LaunchableAppEntry> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val myPkg = context.packageName
        return resolveList
            .mapNotNull { info ->
                val appInfo = info.activityInfo?.applicationInfo ?: return@mapNotNull null
                val pkg = appInfo.packageName
                if (pkg == myPkg) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                val isGameCategory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appInfo.category == ApplicationInfo.CATEGORY_GAME
                } else {
                    @Suppress("DEPRECATION")
                    (appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0
                }
                val isKnown = KNOWN_STRATEGY_AND_GAME_PACKAGES.containsKey(pkg) ||
                    ROK_PACKAGES.contains(pkg)
                LaunchableAppEntry(
                    packageName = pkg,
                    displayName = label,
                    isDetectedGame = isGameCategory || isKnown
                )
            }
            .distinctBy { it.packageName }
            .sortedWith(
                compareByDescending<LaunchableAppEntry> { it.isDetectedGame }
                    .thenBy { it.displayName.lowercase() }
            )
    }

    fun buildGameDashboardList(
        userAddedPackages: Set<String>,
        hasUsageAccess: Boolean
    ): List<TrackedGame> {
        val launchables = getAllLaunchableApps()
        val launchableMap = launchables.associateBy { it.packageName }
        val usageByPkg = if (hasUsageAccess) queryUsageMinutes() else emptyMap()

        val result = mutableListOf<TrackedGame>()

        // Always pin Rise of Kingdoms as the primary game
        val installedRok = launchables.firstOrNull { ROK_PACKAGES.contains(it.packageName) }
        val rokPkg = installedRok?.packageName ?: ROK_GLOBAL_PKG
        val rokUsage = usageByPkg[rokPkg]
        result.add(
            TrackedGame(
                packageName = rokPkg,
                displayName = installedRok?.displayName ?: "Rise of Kingdoms",
                isInstalled = installedRok != null,
                isPrimaryRok = true,
                graphicsTier = GraphicsTier.HIGH,
                preferredHz = 120,
                battlePreset = BattlePreset.KVK,
                todayPlayMinutes = rokUsage?.todayMinutes ?: 0L,
                weekPlayMinutes = rokUsage?.weekMinutes ?: 0L,
                lastPlayedMs = rokUsage?.lastPlayedMs ?: 0L,
                isUserAdded = false
            )
        )

        // Add detected games + user-added apps
        val seen = mutableSetOf(rokPkg)
        for (app in launchables) {
            if (seen.contains(app.packageName)) continue
            val userAdded = userAddedPackages.contains(app.packageName)
            if (app.isDetectedGame || userAdded) {
                seen.add(app.packageName)
                val usage = usageByPkg[app.packageName]
                result.add(
                    TrackedGame(
                        packageName = app.packageName,
                        displayName = app.displayName,
                        isInstalled = true,
                        isPrimaryRok = false,
                        graphicsTier = GraphicsTier.BALANCED,
                        preferredHz = 90,
                        battlePreset = BattlePreset.OPEN_FIELD,
                        todayPlayMinutes = usage?.todayMinutes ?: 0L,
                        weekPlayMinutes = usage?.weekMinutes ?: 0L,
                        lastPlayedMs = usage?.lastPlayedMs ?: 0L,
                        isUserAdded = userAdded
                    )
                )
            }
        }

        // Also include any user-added package if still resolving
        for (pkg in userAddedPackages) {
            if (!seen.contains(pkg) && launchableMap.containsKey(pkg)) {
                val app = launchableMap[pkg]!!
                val usage = usageByPkg[pkg]
                result.add(
                    TrackedGame(
                        packageName = pkg,
                        displayName = app.displayName,
                        isInstalled = true,
                        isPrimaryRok = false,
                        todayPlayMinutes = usage?.todayMinutes ?: 0L,
                        weekPlayMinutes = usage?.weekMinutes ?: 0L,
                        lastPlayedMs = usage?.lastPlayedMs ?: 0L,
                        isUserAdded = true
                    )
                )
            }
        }

        return result
    }

    private data class UsageSummary(
        val todayMinutes: Long,
        val weekMinutes: Long,
        val lastPlayedMs: Long
    )

    private fun queryUsageMinutes(): Map<String, UsageSummary> {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyMap()

        return runCatching {
            val now = System.currentTimeMillis()
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startOfToday = cal.timeInMillis
            val weekAgo = now - 7L * 24L * 60L * 60L * 1000L

            val dailyStats = usm.queryAndAggregateUsageStats(startOfToday, now)
            val weeklyStats = usm.queryAndAggregateUsageStats(weekAgo, now)

            val keys = (dailyStats.keys + weeklyStats.keys).distinct()
            keys.associateWith { pkg ->
                val d = dailyStats[pkg]
                val w = weeklyStats[pkg]
                UsageSummary(
                    todayMinutes = (d?.totalTimeInForeground ?: 0L) / 60_000L,
                    weekMinutes = (w?.totalTimeInForeground ?: 0L) / 60_000L,
                    lastPlayedMs = w?.lastTimeUsed ?: d?.lastTimeUsed ?: 0L
                )
            }
        }.getOrDefault(emptyMap())
    }
}
