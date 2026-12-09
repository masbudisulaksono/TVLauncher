package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nurbox_launcher_prefs")

enum class BacksoundPreset(val id: String, val label: String) {
    SERENITY("serenity", "Serambi Malam (Default)"),
    CHIME("chime", "Harmoni Dzikir"),
    CUSTOM("custom", "Lagu Pilihan Sendiri")
}

enum class AdzanPreset(val id: String, val label: String) {
    DEFAULT_CHIME("default", "Nada Adzan Bawaan"),
    CUSTOM("custom", "Suara Adzan Sendiri")
}

enum class PrayerMethod(
    val id: String,
    val displayName: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    KEMENAG("KEMENAG", "Kemenag RI (20° / 18°)", 20.0, 18.0),
    MWL("MWL", "Muslim World League (18° / 17°)", 18.0, 17.0),
    ISNA("ISNA", "ISNA Amerika Utara (15° / 15°)", 15.0, 15.0),
    MAKKAH("MAKKAH", "Umm al-Qura Makkah (18.5° / 90m)", 18.5, 0.0, 90),
    EGYPT("EGYPT", "Mesir / Egyptian (19.5° / 17.5°)", 19.5, 17.5);

    companion object {
        fun fromId(id: String?): PrayerMethod = entries.find { it.id == id } ?: KEMENAG
    }
}

data class LauncherSettings(
    val backsoundEnabled: Boolean = true,
    val backsoundPreset: BacksoundPreset = BacksoundPreset.SERENITY,
    val backsoundCustomUri: String? = null,
    val backsoundCustomName: String? = null,
    val backsoundVolume: Float = 0.55f,
    val prayerWidgetVisible: Boolean = true,
    val autoLocationEnabled: Boolean = true,
    val latitude: Double = -6.2088,
    val longitude: Double = 106.8456,
    val cityName: String = "Jakarta",
    val calculationMethod: PrayerMethod = PrayerMethod.KEMENAG,
    val hijriAdjustmentDays: Int = 0,
    val adzanEnabled: Boolean = true,
    val adzanPreset: AdzanPreset = AdzanPreset.DEFAULT_CHIME,
    val adzanCustomUri: String? = null,
    val adzanCustomName: String? = null,
    val adzanSubuhEnabled: Boolean = true,
    val adzanDzuhurEnabled: Boolean = true,
    val adzanAsharEnabled: Boolean = true,
    val adzanMaghribEnabled: Boolean = true,
    val adzanIsyaEnabled: Boolean = true,
    val pinnedPackages: Set<String> = emptySet(),
    val lastTriggeredAdzanKey: String = ""
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val BACKSOUND_ENABLED = booleanPreferencesKey("backsound_enabled")
        val BACKSOUND_PRESET = stringPreferencesKey("backsound_preset")
        val BACKSOUND_CUSTOM_URI = stringPreferencesKey("backsound_custom_uri")
        val BACKSOUND_CUSTOM_NAME = stringPreferencesKey("backsound_custom_name")
        val BACKSOUND_VOLUME = floatPreferencesKey("backsound_volume")
        val PRAYER_WIDGET_VISIBLE = booleanPreferencesKey("prayer_widget_visible")
        val AUTO_LOCATION_ENABLED = booleanPreferencesKey("auto_location_enabled")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val CITY_NAME = stringPreferencesKey("city_name")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val HIJRI_ADJUSTMENT = intPreferencesKey("hijri_adjustment")
        val ADZAN_ENABLED = booleanPreferencesKey("adzan_enabled")
        val ADZAN_PRESET = stringPreferencesKey("adzan_preset")
        val ADZAN_CUSTOM_URI = stringPreferencesKey("adzan_custom_uri")
        val ADZAN_CUSTOM_NAME = stringPreferencesKey("adzan_custom_name")
        val ADZAN_SUBUH = booleanPreferencesKey("adzan_subuh")
        val ADZAN_DZUHUR = booleanPreferencesKey("adzan_dzuhur")
        val ADZAN_ASHAR = booleanPreferencesKey("adzan_ashar")
        val ADZAN_MAGHRIB = booleanPreferencesKey("adzan_maghrib")
        val ADZAN_ISYA = booleanPreferencesKey("adzan_isya")
        val PINNED_PACKAGES = stringSetPreferencesKey("pinned_packages")
        val LAST_TRIGGERED_ADZAN_KEY = stringPreferencesKey("last_triggered_adzan_key")
    }

    val settingsFlow: Flow<LauncherSettings> = context.dataStore.data.map { prefs ->
        LauncherSettings(
            backsoundEnabled = prefs[Keys.BACKSOUND_ENABLED] ?: true,
            backsoundPreset = BacksoundPreset.entries.find { it.id == prefs[Keys.BACKSOUND_PRESET] }
                ?: BacksoundPreset.SERENITY,
            backsoundCustomUri = prefs[Keys.BACKSOUND_CUSTOM_URI],
            backsoundCustomName = prefs[Keys.BACKSOUND_CUSTOM_NAME],
            backsoundVolume = (prefs[Keys.BACKSOUND_VOLUME] ?: 0.55f).coerceIn(0.05f, 1f),
            prayerWidgetVisible = prefs[Keys.PRAYER_WIDGET_VISIBLE] ?: true,
            autoLocationEnabled = prefs[Keys.AUTO_LOCATION_ENABLED] ?: true,
            latitude = prefs[Keys.LATITUDE] ?: -6.2088,
            longitude = prefs[Keys.LONGITUDE] ?: 106.8456,
            cityName = prefs[Keys.CITY_NAME] ?: "Jakarta",
            calculationMethod = PrayerMethod.fromId(prefs[Keys.CALCULATION_METHOD]),
            hijriAdjustmentDays = (prefs[Keys.HIJRI_ADJUSTMENT] ?: 0).coerceIn(-2, 2),
            adzanEnabled = prefs[Keys.ADZAN_ENABLED] ?: true,
            adzanPreset = AdzanPreset.entries.find { it.id == prefs[Keys.ADZAN_PRESET] }
                ?: AdzanPreset.DEFAULT_CHIME,
            adzanCustomUri = prefs[Keys.ADZAN_CUSTOM_URI],
            adzanCustomName = prefs[Keys.ADZAN_CUSTOM_NAME],
            adzanSubuhEnabled = prefs[Keys.ADZAN_SUBUH] ?: true,
            adzanDzuhurEnabled = prefs[Keys.ADZAN_DZUHUR] ?: true,
            adzanAsharEnabled = prefs[Keys.ADZAN_ASHAR] ?: true,
            adzanMaghribEnabled = prefs[Keys.ADZAN_MAGHRIB] ?: true,
            adzanIsyaEnabled = prefs[Keys.ADZAN_ISYA] ?: true,
            pinnedPackages = prefs[Keys.PINNED_PACKAGES] ?: emptySet(),
            lastTriggeredAdzanKey = prefs[Keys.LAST_TRIGGERED_ADZAN_KEY] ?: ""
        )
    }

    suspend fun setBacksoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BACKSOUND_ENABLED] = enabled }
    }

    suspend fun setBacksoundPreset(preset: BacksoundPreset) {
        context.dataStore.edit { it[Keys.BACKSOUND_PRESET] = preset.id }
    }

    suspend fun setBacksoundCustom(uri: String, displayName: String) {
        context.dataStore.edit {
            it[Keys.BACKSOUND_CUSTOM_URI] = uri
            it[Keys.BACKSOUND_CUSTOM_NAME] = displayName
            it[Keys.BACKSOUND_PRESET] = BacksoundPreset.CUSTOM.id
        }
    }

    suspend fun setBacksoundVolume(volume: Float) {
        context.dataStore.edit { it[Keys.BACKSOUND_VOLUME] = volume.coerceIn(0.05f, 1f) }
    }

    suspend fun setPrayerWidgetVisible(visible: Boolean) {
        context.dataStore.edit { it[Keys.PRAYER_WIDGET_VISIBLE] = visible }
    }

    suspend fun setAutoLocationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_LOCATION_ENABLED] = enabled }
    }

    suspend fun updateLocation(latitude: Double, longitude: Double, cityName: String) {
        context.dataStore.edit {
            it[Keys.LATITUDE] = latitude
            it[Keys.LONGITUDE] = longitude
            it[Keys.CITY_NAME] = cityName
        }
    }

    suspend fun setCalculationMethod(method: PrayerMethod) {
        context.dataStore.edit { it[Keys.CALCULATION_METHOD] = method.id }
    }

    suspend fun setHijriAdjustment(days: Int) {
        context.dataStore.edit { it[Keys.HIJRI_ADJUSTMENT] = days.coerceIn(-2, 2) }
    }

    suspend fun setAdzanEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADZAN_ENABLED] = enabled }
    }

    suspend fun setAdzanPreset(preset: AdzanPreset) {
        context.dataStore.edit { it[Keys.ADZAN_PRESET] = preset.id }
    }

    suspend fun setAdzanCustom(uri: String, displayName: String) {
        context.dataStore.edit {
            it[Keys.ADZAN_CUSTOM_URI] = uri
            it[Keys.ADZAN_CUSTOM_NAME] = displayName
            it[Keys.ADZAN_PRESET] = AdzanPreset.CUSTOM.id
        }
    }

    suspend fun setPrayerAdzanToggle(prayerId: String, enabled: Boolean) {
        context.dataStore.edit {
            when (prayerId) {
                "subuh" -> it[Keys.ADZAN_SUBUH] = enabled
                "dzuhur" -> it[Keys.ADZAN_DZUHUR] = enabled
                "ashar" -> it[Keys.ADZAN_ASHAR] = enabled
                "maghrib" -> it[Keys.ADZAN_MAGHRIB] = enabled
                "isya" -> it[Keys.ADZAN_ISYA] = enabled
            }
        }
    }

    suspend fun togglePinnedPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_PACKAGES] ?: emptySet()
            prefs[Keys.PINNED_PACKAGES] = if (current.contains(packageName)) {
                current - packageName
            } else {
                current + packageName
            }
        }
    }

    suspend fun setLastTriggeredAdzanKey(key: String) {
        context.dataStore.edit { it[Keys.LAST_TRIGGERED_ADZAN_KEY] = key }
    }
}
