package com.example.system

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.view.WindowManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Locale

data class BackgroundAppInfo(
    val packageName: String,
    val appName: String
)

data class TvSystemInfo(
    val totalRamMb: Long,
    val availableRamMb: Long,
    val usedRamMb: Long,
    val ramUsagePercent: Float,
    val totalStorageGb: Float,
    val availableStorageGb: Float,
    val usedStorageGb: Float,
    val storageUsagePercent: Float,
    val temperatureCelsius: Float?,
    val temperatureStatus: String,
    val deviceModel: String,
    val androidVersion: String,
    val sdkInt: Int,
    val cpuCores: Int,
    val cpuAbi: String,
    val resolutionText: String,
    val networkType: String,
    val ipAddress: String,
    val uptimeText: String,
    val backgroundApps: List<BackgroundAppInfo>
)

data class CleanResult(
    val clearedAppsCount: Int,
    val freedRamMb: Long
)

object TvSystemMonitor {

    @Suppress("DEPRECATION")
    suspend fun collectSystemInfo(context: Context): TvSystemInfo = withContext(Dispatchers.IO) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalRamMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availableRamMb = memInfo.availMem / (1024L * 1024L)
        val usedRamMb = (totalRamMb - availableRamMb).coerceAtLeast(0L)
        val ramPercent = (usedRamMb.toFloat() / totalRamMb.toFloat()).coerceIn(0f, 1f)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val blockSize = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            statFs.blockSizeLong
        } else {
            statFs.blockSize.toLong()
        }
        val totalBlocks = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            statFs.blockCountLong
        } else {
            statFs.blockCount.toLong()
        }
        val availBlocks = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            statFs.availableBlocksLong
        } else {
            statFs.availableBlocks.toLong()
        }
        val bytesInGb = 1024.0 * 1024.0 * 1024.0
        val totalStorageGb = ((totalBlocks * blockSize) / bytesInGb).toFloat().coerceAtLeast(0.1f)
        val availableStorageGb = ((availBlocks * blockSize) / bytesInGb).toFloat().coerceAtLeast(0f)
        val usedStorageGb = (totalStorageGb - availableStorageGb).coerceAtLeast(0f)
        val storagePercent = (usedStorageGb / totalStorageGb).coerceIn(0f, 1f)

        val tempC = readDeviceTemperature(context)
        val tempStatus = when {
            tempC == null -> "Tidak terbaca"
            tempC < 48f -> "Dingin / Normal"
            tempC < 65f -> "Hangat"
            else -> "Panas"
        }

        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val metrics = context.resources.displayMetrics
        val resolutionText = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.currentWindowMetrics.bounds
            "${bounds.width()} × ${bounds.height()} px"
        } else {
            "${metrics.widthPixels} × ${metrics.heightPixels} px"
        }

        val (networkType, ipAddr) = getNetworkInfo(context)
        val uptimeMs = SystemClock.elapsedRealtime()
        val uptimeText = formatUptime(uptimeMs)
        val bgApps = findCleanableBackgroundApps(context, am)

        TvSystemInfo(
            totalRamMb = totalRamMb,
            availableRamMb = availableRamMb,
            usedRamMb = usedRamMb,
            ramUsagePercent = ramPercent,
            totalStorageGb = totalStorageGb,
            availableStorageGb = availableStorageGb,
            usedStorageGb = usedStorageGb,
            storageUsagePercent = storagePercent,
            temperatureCelsius = tempC,
            temperatureStatus = tempStatus,
            deviceModel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase(Locale.getDefault()) }} ${Build.MODEL}",
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            sdkInt = Build.VERSION.SDK_INT,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            cpuAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown",
            resolutionText = resolutionText,
            networkType = networkType,
            ipAddress = ipAddr,
            uptimeText = uptimeText,
            backgroundApps = bgApps
        )
    }

    suspend fun clearBackgroundApps(context: Context): CleanResult = withContext(Dispatchers.IO) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val beforeMem = ActivityManager.MemoryInfo()
        am.getMemoryInfo(beforeMem)

        val targets = findCleanableBackgroundApps(context, am)
        var killedCount = 0
        for (app in targets) {
            runCatching {
                am.killBackgroundProcesses(app.packageName)
                killedCount++
            }
        }

        // Clear our own app cache safely
        runCatching {
            context.cacheDir?.deleteRecursively()
        }
        System.gc()

        // Short pause to let kernel reclaim pages
        try {
            Thread.sleep(350)
        } catch (_: InterruptedException) {
        }

        val afterMem = ActivityManager.MemoryInfo()
        am.getMemoryInfo(afterMem)
        val freedMb = ((afterMem.availMem - beforeMem.availMem) / (1024L * 1024L)).coerceAtLeast(0L)

        CleanResult(
            clearedAppsCount = killedCount,
            freedRamMb = freedMb
        )
    }

    private fun findCleanableBackgroundApps(
        context: Context,
        am: ActivityManager
    ): List<BackgroundAppInfo> {
        val pm = context.packageManager
        val ownPackage = context.packageName
        val candidatePackages = linkedSetOf<String>()

        // Running processes (returns own + legacy background processes on Android 5.x)
        runCatching {
            am.runningAppProcesses?.forEach { proc ->
                proc.pkgList?.forEach { pkg ->
                    if (pkg != ownPackage) candidatePackages.add(pkg)
                }
            }
        }

        // Also include installed non-system launchable apps that may have cached background services
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val tvIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val resolved = runCatching {
            pm.queryIntentActivities(mainIntent, 0) + pm.queryIntentActivities(tvIntent, 0)
        }.getOrDefault(emptyList())

        for (info in resolved) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == ownPackage) continue
            val appInfo = info.activityInfo.applicationInfo
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isUpdatedSystem = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            if (!isSystem || isUpdatedSystem) {
                candidatePackages.add(pkg)
            }
        }

        return candidatePackages.mapNotNull { pkg ->
            runCatching {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                val label = pm.getApplicationLabel(appInfo).toString()
                BackgroundAppInfo(packageName = pkg, appName = label)
            }.getOrNull()
        }.sortedBy { it.appName.lowercase(Locale.getDefault()) }
    }

    private fun readDeviceTemperature(context: Context): Float? {
        // 1. Read Linux thermal zones (CPU/SoC sensors on Android TV / Set Top Boxes)
        val thermalDir = File("/sys/class/thermal")
        if (thermalDir.exists() && thermalDir.isDirectory) {
            val zones = thermalDir.listFiles { file ->
                file.isDirectory && file.name.startsWith("thermal_zone")
            }?.sortedBy { it.name } ?: emptyList()

            val readings = mutableListOf<Pair<String, Float>>()
            for (zone in zones) {
                val tempFile = File(zone, "temp")
                if (!tempFile.exists() || !tempFile.canRead()) continue
                val raw = runCatching { tempFile.readText().trim().toFloatOrNull() }.getOrNull()
                    ?: continue
                val celsius = when {
                    raw > 1000f -> raw / 1000f
                    raw > 200f -> raw / 10f
                    else -> raw
                }
                if (celsius in 5f..115f) {
                    val typeName = runCatching { File(zone, "type").readText().trim().lowercase() }
                        .getOrDefault("")
                    readings.add(typeName to celsius)
                }
            }

            // Prefer CPU / SoC / GPU thermal zone
            val cpuReading = readings.firstOrNull { (type, _) ->
                type.contains("cpu") || type.contains("soc") || type.contains("tsens") || type.contains("aml")
            } ?: readings.firstOrNull()

            if (cpuReading != null) {
                return cpuReading.second
            }
        }

        // 2. Fallback: Battery/Board temperature intent (some boxes report board temp here)
        val intent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val tenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        if (tenths > 0) {
            val c = tenths / 10f
            if (c in 5f..110f) return c
        }

        return null
    }

    @Suppress("DEPRECATION")
    private fun getNetworkInfo(context: Context): Pair<String, String> {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        var type = "Tidak Terhubung"
        if (cm != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val network = cm.activeNetwork
                val caps = cm.getNetworkCapabilities(network)
                type = when {
                    caps == null -> "Offline"
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Kabel LAN (Ethernet)"
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi Terhubung"
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Data Seluler"
                    else -> "Terhubung"
                }
            } else {
                val info = cm.activeNetworkInfo
                type = if (info != null && info.isConnected) {
                    when (info.type) {
                        ConnectivityManager.TYPE_ETHERNET -> "Kabel LAN (Ethernet)"
                        ConnectivityManager.TYPE_WIFI -> "Wi-Fi Terhubung"
                        ConnectivityManager.TYPE_MOBILE -> "Data Seluler"
                        else -> info.typeName ?: "Terhubung"
                    }
                } else {
                    "Offline"
                }
            }
        }

        var ip = "-"
        runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val nif = interfaces.nextElement()
                if (!nif.isUp || nif.isLoopback) continue
                val addrs = nif.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        ip = addr.hostAddress ?: "-"
                        break
                    }
                }
                if (ip != "-") break
            }
        }
        return type to ip
    }

    private fun formatUptime(uptimeMs: Long): String {
        val totalMinutes = uptimeMs / 60_000L
        val days = totalMinutes / (60 * 24)
        val hours = (totalMinutes % (60 * 24)) / 60
        val mins = totalMinutes % 60
        return when {
            days > 0 -> "${days}h ${hours}j ${mins}m"
            hours > 0 -> "${hours}j ${mins}m"
            else -> "${mins} menit"
        }
    }
}
