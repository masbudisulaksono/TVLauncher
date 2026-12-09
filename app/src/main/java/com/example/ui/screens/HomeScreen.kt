package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.apps.InstalledApp
import com.example.data.BacksoundPreset
import com.example.doa.DoaRotationState
import com.example.prayer.PrayerScheduleState
import com.example.system.TvSystemInfo
import com.example.ui.ActiveOverlay
import com.example.ui.LauncherUiState
import com.example.ui.components.TvFocusCard
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.CardGlassDark
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyTeal
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmGold

@Composable
fun HomeScreen(
    state: LauncherUiState,
    onToggleBacksound: () -> Unit,
    onTogglePrayerWidget: () -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
    onRefreshLocation: () -> Unit,
    onPrevDoa: () -> Unit,
    onNextDoa: () -> Unit,
    onCleanRam: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize()) {
        // Atmospheric STB wallpaper background
        Image(
            painter = painterResource(id = R.drawable.img_stb_wallpaper),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xB3071113),
                            Color(0x8809171A),
                            Color(0xCC060E10)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            TopLauncherHeader(
                state = state,
                onToggleBacksound = onToggleBacksound,
                onTogglePrayerWidget = onTogglePrayerWidget,
                onRefreshLocation = onRefreshLocation,
                onOpenTvInfo = { onOpenOverlay(ActiveOverlay.TV_INFO) },
                onOpenSettings = { onOpenOverlay(ActiveOverlay.SETTINGS) }
            )

            // Status / feedback banner if present
            val bannerMessage = state.cleanStatusMessage
                ?: state.locationStatusMessage
                ?: state.launchFeedbackMessage
            AnimatedVisibility(visible = !bannerMessage.isNullOrBlank()) {
                Surface(
                    color = EmeraldContainer.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = bannerMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MintEmerald,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val isWideTvLayout = maxWidth >= 700.dp
                if (isWideTvLayout) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Main Left Stage: Do'a Harian + Favorite Apps Dock
                        Column(
                            modifier = Modifier
                                .weight(1.35f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DailyDoaCard(
                                doaState = state.doaState,
                                onPrev = onPrevDoa,
                                onNext = onNextDoa
                            )

                            AppsLauncherSection(
                                pinnedApps = state.pinnedApps,
                                onLaunchApp = onLaunchApp,
                                onOpenAllApps = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                                onOpenSystemSettings = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                }
                            )

                            if (!state.settings.prayerWidgetVisible) {
                                CompactTvMonitorStrip(
                                    tvInfo = state.tvSystemInfo,
                                    isCleaning = state.isCleaningRam,
                                    onCleanRam = onCleanRam,
                                    onOpenTvInfo = { onOpenOverlay(ActiveOverlay.TV_INFO) }
                                )
                            }
                        }

                        // Right Collapsible Sidebar: Jadwal Sholat + Kalender Hijriyah + TV Info
                        AnimatedVisibility(
                            visible = state.settings.prayerWidgetVisible,
                            enter = fadeIn() + expandHorizontally(),
                            exit = fadeOut() + shrinkHorizontally(),
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PrayerAndHijriWidget(
                                    schedule = state.prayerSchedule,
                                    cityName = state.settings.cityName,
                                    adzanGlobalEnabled = state.settings.adzanEnabled,
                                    onHideWidget = onTogglePrayerWidget
                                )

                                CompactTvMonitorStrip(
                                    tvInfo = state.tvSystemInfo,
                                    isCleaning = state.isCleaningRam,
                                    onCleanRam = onCleanRam,
                                    onOpenTvInfo = { onOpenOverlay(ActiveOverlay.TV_INFO) }
                                )
                            }
                        }
                    }
                } else {
                    // Portrait / Narrow Tablet & Phone Layout
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        item {
                            DailyDoaCard(
                                doaState = state.doaState,
                                onPrev = onPrevDoa,
                                onNext = onNextDoa
                            )
                        }

                        item {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = state.settings.prayerWidgetVisible,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                PrayerAndHijriWidget(
                                    schedule = state.prayerSchedule,
                                    cityName = state.settings.cityName,
                                    adzanGlobalEnabled = state.settings.adzanEnabled,
                                    onHideWidget = onTogglePrayerWidget
                                )
                            }
                        }

                        item {
                            AppsLauncherSection(
                                pinnedApps = state.pinnedApps,
                                onLaunchApp = onLaunchApp,
                                onOpenAllApps = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                                onOpenSystemSettings = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                }
                            )
                        }

                        item {
                            CompactTvMonitorStrip(
                                tvInfo = state.tvSystemInfo,
                                isCleaning = state.isCleaningRam,
                                onCleanRam = onCleanRam,
                                onOpenTvInfo = { onOpenOverlay(ActiveOverlay.TV_INFO) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopLauncherHeader(
    state: LauncherUiState,
    onToggleBacksound: () -> Unit,
    onTogglePrayerWidget: () -> Unit,
    onRefreshLocation: () -> Unit,
    onOpenTvInfo: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Clock & Date cluster
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = state.clockTimeText,
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                    color = TextPrimary
                )
                Text(
                    text = ":${state.clockSecondsText}",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmGold,
                    modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
                )
            }

            Column {
                Text(
                    text = state.prayerSchedule.gregorianDateText,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = state.prayerSchedule.hijriDate.formatted,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Quick action pills (scrollable on narrow screens)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                HeaderPillButton(
                    icon = Icons.Default.LocationOn,
                    label = if (state.isDetectingLocation) "Deteksi..." else state.settings.cityName,
                    accentColor = SkyTeal,
                    onClick = onRefreshLocation,
                    modifier = Modifier.testTag("location_pill_button")
                )
            }
            item {
                val trackLabel = if (state.settings.backsoundEnabled) {
                    when (state.settings.backsoundPreset) {
                        BacksoundPreset.CUSTOM -> state.settings.backsoundCustomName ?: "Lagu ON"
                        else -> "Musik ON"
                    }
                } else {
                    "Musik OFF"
                }
                HeaderPillButton(
                    icon = if (state.settings.backsoundEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                    label = trackLabel,
                    accentColor = if (state.settings.backsoundEnabled) MintEmerald else TextMuted,
                    onClick = onToggleBacksound,
                    modifier = Modifier.testTag("backsound_toggle_button")
                )
            }
            item {
                val ramPct = ((state.tvSystemInfo?.ramUsagePercent ?: 0f) * 100).toInt()
                val tempText = state.tvSystemInfo?.temperatureCelsius?.let { "${it.toInt()}°C" } ?: "--°C"
                HeaderPillButton(
                    icon = Icons.Default.Memory,
                    label = "RAM $ramPct% • $tempText",
                    accentColor = WarmAmber,
                    onClick = onOpenTvInfo,
                    modifier = Modifier.testTag("tv_info_pill_button")
                )
            }
            item {
                HeaderPillButton(
                    icon = if (state.settings.prayerWidgetVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    label = if (state.settings.prayerWidgetVisible) "Sembunyikan Sholat" else "Tampilkan Sholat",
                    accentColor = WarmGold,
                    onClick = onTogglePrayerWidget,
                    modifier = Modifier.testTag("toggle_prayer_widget_button")
                )
            }
            item {
                HeaderPillButton(
                    icon = Icons.Default.Settings,
                    label = "Setelan",
                    accentColor = TextPrimary,
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("settings_button")
                )
            }
        }
    }
}

@Composable
private fun HeaderPillButton(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvFocusCard(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        scaleOnFocus = 1.05f,
        modifier = modifier
    ) { _ ->
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DailyDoaCard(
    doaState: DoaRotationState,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardGlassDark,
        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MintEmerald)
                    )
                    Text(
                        text = "Do'a Harian (${doaState.currentIndex + 1}/${doaState.totalCount}) • ${doaState.currentDoa.title}",
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Ganti ${doaState.countdownToNextText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    TvFocusCard(
                        onClick = onPrev,
                        shape = CircleShape,
                        modifier = Modifier.testTag("prev_doa_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Doa Sebelumnya",
                            tint = TextPrimary,
                            modifier = Modifier.padding(6.dp).size(20.dp)
                        )
                    }
                    TvFocusCard(
                        onClick = onNext,
                        shape = CircleShape,
                        modifier = Modifier.testTag("next_doa_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Doa Berikutnya",
                            tint = TextPrimary,
                            modifier = Modifier.padding(6.dp).size(20.dp)
                        )
                    }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = doaState.currentDoa.arabic,
                    fontFamily = AmiriArabicFontFamily,
                    fontSize = 24.sp,
                    lineHeight = 38.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(
                text = doaState.currentDoa.latin,
                style = MaterialTheme.typography.bodyMedium,
                color = SoftGold
            )

            Text(
                text = "\"${doaState.currentDoa.translation}\" (${doaState.currentDoa.source})",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            LinearProgressIndicator(
                progress = { doaState.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MintEmerald,
                trackColor = Color(0x33FFFFFF)
            )
        }
    }
}

@Composable
private fun AppsLauncherSection(
    pinnedApps: List<InstalledApp>,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenSystemSettings: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Aplikasi TV & Pintasan Cepat",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            TvFocusCard(
                onClick = onOpenAllApps,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("all_apps_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = "Semua Aplikasi",
                        tint = WarmGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Semua Aplikasi",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmGold
                    )
                }
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(pinnedApps, key = { it.packageName }) { app ->
                AppShortcutTile(
                    app = app,
                    onClick = { onLaunchApp(app) }
                )
            }

            item {
                SystemActionTile(
                    icon = Icons.Default.Apps,
                    label = "Semua Apk",
                    accent = WarmGold,
                    onClick = onOpenAllApps,
                    modifier = Modifier.testTag("tile_all_apps")
                )
            }

            item {
                SystemActionTile(
                    icon = Icons.Outlined.Tune,
                    label = "Setelan Android",
                    accent = SkyTeal,
                    onClick = onOpenSystemSettings,
                    modifier = Modifier.testTag("tile_android_settings")
                )
            }
        }
    }
}

@Composable
private fun AppShortcutTile(
    app: InstalledApp,
    onClick: () -> Unit
) {
    TvFocusCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .width(114.dp)
            .height(114.dp)
            .testTag("app_tile_${app.packageName}")
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = app.label,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = app.label,
                    tint = WarmGold,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SystemActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvFocusCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .width(114.dp)
            .height(114.dp)
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PrayerAndHijriWidget(
    schedule: PrayerScheduleState,
    cityName: String,
    adzanGlobalEnabled: Boolean,
    onHideWidget: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardGlassDark,
        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_hijri_widget")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = WarmGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Jadwal Sholat • $cityName",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = schedule.hijriDate.formatted,
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftGold
                        )
                    }
                }

                TvFocusCard(
                    onClick = onHideWidget,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("hide_widget_inline_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VisibilityOff,
                            contentDescription = "Sembunyikan Widget",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Tutup",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Next prayer countdown highlight
            schedule.nextPrayer?.let { next ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldContainer.copy(alpha = 0.85f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Waktu Berikutnya",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftGold
                            )
                            Text(
                                text = "${next.name} (${next.formattedTime})",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "-${schedule.countdownText}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Prayer list
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                schedule.items.forEach { item ->
                    val bgColor = if (item.isNext) {
                        EmeraldContainer.copy(alpha = 0.85f)
                    } else {
                        Color(0x22FFFFFF)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .border(
                                width = if (item.isNext) 1.dp else 0.dp,
                                color = if (item.isNext) MintEmerald.copy(alpha = 0.7f) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (item.isAdzanCapable) {
                                Icon(
                                    imageVector = if (adzanGlobalEnabled && item.isAdzanEnabled) {
                                        Icons.Default.NotificationsActive
                                    } else {
                                        Icons.Default.NotificationsOff
                                    },
                                    contentDescription = "Status Adzan ${item.name}",
                                    tint = if (adzanGlobalEnabled && item.isAdzanEnabled) MintEmerald else TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.width(16.dp))
                            }
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (item.isNext) FontWeight.Bold else FontWeight.Medium,
                                color = if (item.isNext) MintEmerald else TextPrimary
                            )
                        }

                        Text(
                            text = item.formattedTime,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (item.isNext) WarmGold else TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactTvMonitorStrip(
    tvInfo: TvSystemInfo?,
    isCleaning: Boolean,
    onCleanRam: () -> Unit,
    onOpenTvInfo: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardGlassDark,
        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Info & Kesehatan TV",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = tvInfo?.networkType ?: "Memuat...",
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyTeal
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniMetricBox(
                    icon = Icons.Default.Memory,
                    title = "RAM",
                    value = tvInfo?.let { "${(it.ramUsagePercent * 100).toInt()}%" } ?: "--",
                    sub = tvInfo?.let { "${it.availableRamMb} MB bebas" } ?: "",
                    tint = MintEmerald,
                    modifier = Modifier.weight(1f)
                )
                MiniMetricBox(
                    icon = Icons.Default.Storage,
                    title = "Internal",
                    value = tvInfo?.let { String.format("%.1f GB", it.availableStorageGb) } ?: "--",
                    sub = tvInfo?.let { "dari ${String.format("%.0f", it.totalStorageGb)} GB" } ?: "",
                    tint = SkyTeal,
                    modifier = Modifier.weight(1f)
                )
                MiniMetricBox(
                    icon = Icons.Default.Thermostat,
                    title = "Suhu",
                    value = tvInfo?.temperatureCelsius?.let { "${it.toInt()}°C" } ?: "N/A",
                    sub = tvInfo?.temperatureStatus ?: "",
                    tint = if ((tvInfo?.temperatureCelsius ?: 0f) >= 65f) AlertCoral else WarmAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TvFocusCard(
                    onClick = onCleanRam,
                    containerColor = EmeraldContainer,
                    focusedContainerColor = MintEmerald.copy(alpha = 0.25f),
                    borderColor = MintEmerald.copy(alpha = 0.5f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("clean_ram_home_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isCleaning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MintEmerald,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CleaningServices,
                                contentDescription = "Hapus Apk Latar Belakang",
                                tint = MintEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCleaning) "Membersihkan..." else "Hapus Apk Latar",
                            style = MaterialTheme.typography.labelLarge,
                            color = MintEmerald,
                            maxLines = 1
                        )
                    }
                }

                TvFocusCard(
                    onClick = onOpenTvInfo,
                    modifier = Modifier.testTag("detail_tv_info_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Detail TV",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniMetricBox(
    icon: ImageVector,
    title: String,
    value: String,
    sub: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x22FFFFFF))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
