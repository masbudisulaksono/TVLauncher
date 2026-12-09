package com.example.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
    val isTvApp: Boolean
)

object InstalledAppsRepository {

    suspend fun loadInstalledApps(context: Context): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val ownPackage = context.packageName
        val map = linkedMapOf<String, InstalledApp>()

        // Query Android TV / Leanback apps first
        val tvIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val tvResolved = runCatching { pm.queryIntentActivities(tvIntent, 0) }.getOrDefault(emptyList())
        for (ri in tvResolved) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == ownPackage) continue
            if (!map.containsKey(pkg)) {
                val label = ri.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                val icon = runCatching { drawableToImageBitmap(ri.loadIcon(pm)) }.getOrNull()
                map[pkg] = InstalledApp(pkg, label, icon, isTvApp = true)
            }
        }

        // Query standard Android launcher apps
        val mobileIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val mobileResolved = runCatching { pm.queryIntentActivities(mobileIntent, 0) }.getOrDefault(emptyList())
        for (ri in mobileResolved) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == ownPackage) continue
            if (!map.containsKey(pkg)) {
                val label = ri.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                val icon = runCatching { drawableToImageBitmap(ri.loadIcon(pm)) }.getOrNull()
                map[pkg] = InstalledApp(pkg, label, icon, isTvApp = false)
            }
        }

        map.values.sortedWith(
            compareByDescending<InstalledApp> { it.isTvApp }
                .thenBy { it.label.lowercase(Locale.getDefault()) }
        )
    }

    fun launchApp(context: Context, packageName: String): Boolean {
        val pm = context.packageManager
        val launchIntent: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            pm.getLeanbackLaunchIntentForPackage(packageName)
                ?: pm.getLaunchIntentForPackage(packageName)
        } else {
            pm.getLaunchIntentForPackage(packageName)
        }
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(launchIntent) }.isSuccess
        } else {
            false
        }
    }

    private fun drawableToImageBitmap(drawable: Drawable): ImageBitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val bmp = drawable.bitmap
            if (bmp.width <= 160 && bmp.height <= 160) {
                return bmp.asImageBitmap()
            }
        }
        val targetSize = 128
        val bitmap = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }
}
