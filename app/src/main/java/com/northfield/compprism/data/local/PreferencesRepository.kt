package com.northfield.compprism.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.compPrismDataStore: DataStore<Preferences> by preferencesDataStore(name = "compprism_prefs")

enum class ThemeModePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferences(
    val themeMode: ThemeModePreference = ThemeModePreference.SYSTEM,
    val useDynamicColor: Boolean = false,
    val testProPreview: Boolean = false,
    val defaultTaxRatePct: Double = 28.0,
    val defaultColaIndex: Double = 118.0,
    val lastCloudSyncEpochMs: Long = 0L,
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val TEST_PRO_PREVIEW = booleanPreferencesKey("test_pro_preview")
        val DEFAULT_TAX_PCT = doublePreferencesKey("default_tax_pct")
        val DEFAULT_COLA_INDEX = doublePreferencesKey("default_cola_index")
        val LAST_CLOUD_SYNC = longPreferencesKey("last_cloud_sync")
    }

    val preferencesFlow: Flow<UserPreferences> = context.compPrismDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeModePreference.valueOf(it) }.getOrNull()
            } ?: ThemeModePreference.SYSTEM,
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            testProPreview = prefs[Keys.TEST_PRO_PREVIEW] ?: false,
            defaultTaxRatePct = prefs[Keys.DEFAULT_TAX_PCT] ?: 28.0,
            defaultColaIndex = prefs[Keys.DEFAULT_COLA_INDEX] ?: 118.0,
            lastCloudSyncEpochMs = prefs[Keys.LAST_CLOUD_SYNC] ?: 0L,
        )
    }

    suspend fun getSnapshot(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setThemeMode(mode: ThemeModePreference) {
        withContext(Dispatchers.IO) {
            context.compPrismDataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.compPrismDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setTestProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.compPrismDataStore.edit { it[Keys.TEST_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setDefaults(taxPct: Double, colaIndex: Double) {
        withContext(Dispatchers.IO) {
            context.compPrismDataStore.edit {
                it[Keys.DEFAULT_TAX_PCT] = taxPct.coerceIn(0.0, 65.0)
                it[Keys.DEFAULT_COLA_INDEX] = colaIndex.coerceIn(50.0, 250.0)
            }
        }
    }

    suspend fun recordCloudSync(epochMs: Long) {
        withContext(Dispatchers.IO) {
            context.compPrismDataStore.edit { it[Keys.LAST_CLOUD_SYNC] = epochMs }
        }
    }
}
