package com.example.data.preferences

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.wareBahDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "warebah_settings"
)

enum class AppLanguage(val code: String, val displayLabel: String) {
    EN("EN", "EN"),
    BM("BM", "BM"),
    ZH("ZH", "中文");

    fun next(): AppLanguage = when (this) {
        EN -> BM
        BM -> ZH
        ZH -> EN
    }

    companion object {
        fun fromCode(code: String?): AppLanguage = when (code) {
            BM.code -> BM
            ZH.code -> ZH
            else -> EN
        }
    }
}

@Immutable
data class AppSettings(
    val isProEnabled: Boolean = false, // Free Tier by default per user choice
    val language: AppLanguage = AppLanguage.EN,
    val ownerPin: String = "1234",
    val shopName: String = "Kedai Runcit WareBah",
    val duitNowQrPath: String? = null
)

class AppPreferencesStore(private val context: Context) {

    private object Keys {
        val IS_PRO_ENABLED = booleanPreferencesKey("is_pro_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val OWNER_PIN = stringPreferencesKey("owner_pin")
        val SHOP_NAME = stringPreferencesKey("shop_name")
        val DUITNOW_QR_PATH = stringPreferencesKey("duitnow_qr_path")
    }

    val settingsFlow: Flow<AppSettings> = context.wareBahDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
        AppSettings(
            isProEnabled = prefs[Keys.IS_PRO_ENABLED] ?: false,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            ownerPin = prefs[Keys.OWNER_PIN] ?: "1234",
            shopName = prefs[Keys.SHOP_NAME]?.takeIf { it.isNotBlank() } ?: "Kedai Runcit WareBah",
            duitNowQrPath = prefs[Keys.DUITNOW_QR_PATH]?.takeIf { it.isNotBlank() }
        )
    }

    suspend fun setProEnabled(enabled: Boolean) {
        context.wareBahDataStore.edit { prefs ->
            prefs[Keys.IS_PRO_ENABLED] = enabled
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.wareBahDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setShopSettings(shopName: String, newPin: String? = null) {
        val cleanName = shopName.trim()
        context.wareBahDataStore.edit { prefs ->
            if (cleanName.isNotEmpty()) {
                prefs[Keys.SHOP_NAME] = cleanName
            }
            if (!newPin.isNullOrBlank() && newPin.length == 4 && newPin.all { it.isDigit() }) {
                prefs[Keys.OWNER_PIN] = newPin
            }
        }
    }

    suspend fun resetOwnerPinToDefault() {
        context.wareBahDataStore.edit { prefs ->
            prefs[Keys.OWNER_PIN] = "1234"
        }
    }

    suspend fun setDuitNowQrPath(path: String?) {
        context.wareBahDataStore.edit { prefs ->
            if (path.isNullOrBlank()) {
                prefs.remove(Keys.DUITNOW_QR_PATH)
            } else {
                prefs[Keys.DUITNOW_QR_PATH] = path
            }
        }
    }
}
