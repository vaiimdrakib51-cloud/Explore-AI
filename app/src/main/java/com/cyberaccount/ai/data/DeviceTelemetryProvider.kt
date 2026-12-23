package com.cyberaccount.ai.data

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.cyberaccount.ai.model.DeviceTelemetry
import com.cyberaccount.ai.model.MetricSeverity
import java.io.RandomAccessFile
import kotlin.math.roundToInt

class DeviceTelemetryProvider(private val context: Context) {

    private var lastIdleTime: Long = 0L
    private var lastTotalTime: Long = 0L

    fun captureTelemetry(): DeviceTelemetry {
        val memory = fetchMemoryMetrics()
        val cpu = fetchCpuMetrics()
        val network = fetchNetworkMetrics()

        val networkScore = when (network.third) {
            MetricSeverity.NORMAL -> 1.0f
            MetricSeverity.WARNING -> 0.6f
            MetricSeverity.ERROR -> 0.25f
            MetricSeverity.MUTED -> 0.5f
        }
        val memoryScore = (1.0f - memory.ratio).coerceIn(0f, 1f)
        val health = ((memoryScore * 0.5f) + (networkScore * 0.5f)).coerceIn(0f, 1f)

        return DeviceTelemetry(
            cpuUsageLabel = cpu.first,
            cpuDetail = cpu.second,
            cpuSeverity = cpu.third,
            memoryUsageLabel = memory.valueText,
            memoryDetail = memory.detailText,
            memoryRatio = memory.ratio,
            memorySeverity = memory.severity,
            networkStatus = network.first,
            networkDetail = network.second,
            networkSeverity = network.third,
            systemHealthRatio = health
        )
    }

    private fun fetchMemoryMetrics(): MemoryReadout {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am.getMemoryInfo(memInfo)

            val totalMb = (memInfo.totalMem / (1024.0 * 1024.0)).roundToInt().coerceAtLeast(1)
            val availMb = (memInfo.availMem / (1024.0 * 1024.0)).roundToInt().coerceAtLeast(0)
            val usedMb = (totalMb - availMb).coerceAtLeast(0)
            val ratio = (usedMb.toFloat() / totalMb.toFloat()).coerceIn(0f, 1f)
            val pct = (ratio * 100f).roundToInt()

            val severity = when {
                memInfo.lowMemory || pct >= 88 -> MetricSeverity.ERROR
                pct >= 72 -> MetricSeverity.WARNING
                else -> MetricSeverity.NORMAL
            }
            MemoryReadout("$pct%", "$usedMb / $totalMb MB", ratio, severity)
        } catch (_: Exception) {
            MemoryReadout("UNAVAILABLE", "MEMORY QUERY DENIED", 0f, MetricSeverity.MUTED)
        }
    }

    private fun fetchCpuMetrics(): Triple<String, String, MetricSeverity> {
        val coreCount = Runtime.getRuntime().availableProcessors()
        return try {
            RandomAccessFile("/proc/stat", "r").use { raf ->
                val headerLine = raf.readLine()
                    ?: return Triple("RESTRICTED", "$coreCount CORES // SELINUX", MetricSeverity.MUTED)
                val tokens = headerLine.trim().split(Regex("\\s+"))
                if (tokens.size < 5) {
                    return Triple("RESTRICTED", "$coreCount CORES ACTIVE", MetricSeverity.MUTED)
                }

                val user = tokens[1].toLong()
                val nice = tokens[2].toLong()
                val sys = tokens[3].toLong()
                val idle = tokens[4].toLong()
                val iowait = tokens.getOrNull(5)?.toLongOrNull() ?: 0L
                val total = user + nice + sys + idle + iowait

                val output = if (lastTotalTime > 0L && total > lastTotalTime) {
                    val deltaTotal = total - lastTotalTime
                    val deltaIdle = (idle - lastIdleTime).coerceAtLeast(0L)
                    val pct = (((deltaTotal - deltaIdle).toFloat() / deltaTotal.toFloat()) * 100f)
                        .roundToInt()
                        .coerceIn(0, 100)
                    val sev = when {
                        pct >= 85 -> MetricSeverity.ERROR
                        pct >= 65 -> MetricSeverity.WARNING
                        else -> MetricSeverity.NORMAL
                    }
                    Triple("$pct%", "$coreCount CORES // /PROC/STAT", sev)
                } else {
                    Triple("SAMPLING", "$coreCount CORES // /PROC/STAT", MetricSeverity.NORMAL)
                }
                lastTotalTime = total
                lastIdleTime = idle
                output
            }
        } catch (_: Exception) {
            // Android 8+ blocks /proc/stat for standard apps; report honestly.
            Triple("RESTRICTED", "$coreCount CORES // OS SANDBOX", MetricSeverity.MUTED)
        }
    }

    private fun fetchNetworkMetrics(): Triple<String, String, MetricSeverity> {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork
                ?: return Triple("OFFLINE", "NO ACTIVE INTERFACE", MetricSeverity.ERROR)
            val caps = cm.getNetworkCapabilities(network)
                ?: return Triple("OFFLINE", "NO CAPABILITIES", MetricSeverity.ERROR)

            val linkType = when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WIFI"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "CELLULAR"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ETHERNET"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN TUNNEL"
                else -> "LINK UP"
            }

            val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            if (validated) {
                Triple("ONLINE", "$linkType // VALIDATED", MetricSeverity.NORMAL)
            } else {
                Triple("LIMITED", "$linkType // NO INTERNET", MetricSeverity.WARNING)
            }
        } catch (_: SecurityException) {
            Triple("UNKNOWN", "MISSING NETWORK PERMISSION", MetricSeverity.WARNING)
        } catch (_: Exception) {
            Triple("ERROR", "TELEMETRY READ FAILED", MetricSeverity.ERROR)
        }
    }

    private data class MemoryReadout(
        val valueText: String,
        val detailText: String,
        val ratio: Float,
        val severity: MetricSeverity
    )
}
