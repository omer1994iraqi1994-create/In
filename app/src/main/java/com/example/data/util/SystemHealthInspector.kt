package com.example.data.util

import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.example.BuildConfig

data class SystemHealthSnapshot(
    val totalStorageBytes: Long,
    val usedStorageBytes: Long,
    val freeStorageBytes: Long,
    val usedPercent: Int,
    val isOnline: Boolean,
    val transportLabel: String,
    val androidVersion: String,
    val sdkInt: Int,
    val appVersion: String,
    val declaredPermissions: List<String>,
    val usesBroadStoragePermission: Boolean
)

/**
 * Computes strictly real device/application telemetry — zero fabricated numbers.
 */
object SystemHealthInspector {
    fun inspect(context: Context): SystemHealthSnapshot {
        val stat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val total = stat?.totalBytes ?: 0L
        val avail = stat?.availableBytes ?: 0L
        val used = (total - avail).coerceAtLeast(0L)
        val pct = if (total > 0L) ((used.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100) else 0

        val cm = context.getSystemService(ConnectivityManager::class.java)
        val network = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(network)
        val isOnline = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        val transport = when {
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Cellular"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
            isOnline -> "Connected"
            else -> "Offline"
        }

        val perms = runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            }
            info.requestedPermissions?.toList().orEmpty()
        }.getOrDefault(emptyList())

        val hasBroadStorage = perms.any {
            it.contains("MANAGE_EXTERNAL_STORAGE") ||
                it.contains("READ_MEDIA_IMAGES") ||
                it.contains("READ_EXTERNAL_STORAGE")
        }

        return SystemHealthSnapshot(
            totalStorageBytes = total,
            usedStorageBytes = used,
            freeStorageBytes = avail,
            usedPercent = pct,
            isOnline = isOnline,
            transportLabel = transport,
            androidVersion = Build.VERSION.RELEASE ?: "?",
            sdkInt = Build.VERSION.SDK_INT,
            appVersion = BuildConfig.VERSION_NAME,
            declaredPermissions = perms,
            usesBroadStoragePermission = hasBroadStorage
        )
    }
}
