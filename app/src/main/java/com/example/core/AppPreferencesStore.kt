package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.madadDataStore by preferencesDataStore(name = "madad_preferences")

enum class AppLanguage(val code: String) {
    EN("en"),
    UR("ur"),
    PS("ps");

    val isRtl: Boolean get() = this == UR || this == PS

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

enum class ThemeMode(val code: String) {
    LIGHT("light"),
    DARK("dark"),
    AUTO("auto");

    companion object {
        fun fromCode(code: String?, legacyDarkMode: Boolean): ThemeMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
                ?: if (legacyDarkMode) DARK else LIGHT
    }
}

data class AppPreferences(
    val language: AppLanguage = AppLanguage.EN,
    val darkMode: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val pushAlertsEnabled: Boolean = true,
    val emailNotifsEnabled: Boolean = false,
    val termsAccepted: Boolean = false,
    val privacyAcknowledged: Boolean = false,
    val selectedAreaId: String = "",
    val onboardingComplete: Boolean = false,
    val pendingPhoneE164: String = "",
    val rememberMe: Boolean = true,
    val rememberedEmail: String = "",
    val lastGpsLat: Double = 0.0,
    val lastGpsLng: Double = 0.0,
    val lastGpsAddress: String = "",
    val alertedNotifIds: Set<String> = emptySet(),
    val savedPayoutMethod: String = "",
    val savedPayoutAccount: String = "",
    val savedPayoutBank: String = "",
    val savedPayoutTitle: String = "",
    val pendingIntendedRole: String = "",
    val googleOtpSkippedForUid: String = ""
)

class AppPreferencesStore(context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val LANGUAGE = stringPreferencesKey("preferred_lang")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PUSH_ALERTS_ENABLED = booleanPreferencesKey("push_alerts_enabled")
        val EMAIL_NOTIFS_ENABLED = booleanPreferencesKey("email_notifs_enabled")
        val TERMS_ACCEPTED = booleanPreferencesKey("terms_accepted")
        val PRIVACY_ACKNOWLEDGED = booleanPreferencesKey("privacy_acknowledged")
        val SELECTED_AREA_ID = stringPreferencesKey("selected_area_id")
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val PENDING_PHONE_E164 = stringPreferencesKey("pending_phone_e164")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val REMEMBERED_EMAIL = stringPreferencesKey("remembered_email")
        val LAST_GPS_LAT = doublePreferencesKey("last_gps_lat")
        val LAST_GPS_LNG = doublePreferencesKey("last_gps_lng")
        val LAST_GPS_ADDRESS = stringPreferencesKey("last_gps_address")
        val ALERTED_NOTIF_IDS = stringSetPreferencesKey("alerted_notif_ids")
        val SAVED_PAYOUT_METHOD = stringPreferencesKey("saved_payout_method")
        val SAVED_PAYOUT_ACCOUNT = stringPreferencesKey("saved_payout_account")
        val SAVED_PAYOUT_BANK = stringPreferencesKey("saved_payout_bank")
        val SAVED_PAYOUT_TITLE = stringPreferencesKey("saved_payout_title")
        val PENDING_INTENDED_ROLE = stringPreferencesKey("pending_intended_role")
        val GOOGLE_OTP_SKIPPED_UID = stringPreferencesKey("google_otp_skipped_uid")
    }

    val preferences: Flow<AppPreferences> = appContext.madadDataStore.data.map { prefs ->
        val legacyDark = prefs[Keys.DARK_MODE] ?: false
        val resolvedTheme = if (prefs[Keys.THEME_MODE] != null) {
            ThemeMode.fromCode(prefs[Keys.THEME_MODE], legacyDark)
        } else {
            if (legacyDark) ThemeMode.DARK else ThemeMode.LIGHT
        }
        AppPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            darkMode = resolvedTheme == ThemeMode.DARK,
            themeMode = resolvedTheme,
            pushAlertsEnabled = prefs[Keys.PUSH_ALERTS_ENABLED] ?: true,
            emailNotifsEnabled = prefs[Keys.EMAIL_NOTIFS_ENABLED] ?: false,
            termsAccepted = prefs[Keys.TERMS_ACCEPTED] ?: false,
            privacyAcknowledged = prefs[Keys.PRIVACY_ACKNOWLEDGED] ?: false,
            selectedAreaId = prefs[Keys.SELECTED_AREA_ID] ?: "",
            onboardingComplete = prefs[Keys.ONBOARDING_COMPLETE] ?: false,
            pendingPhoneE164 = prefs[Keys.PENDING_PHONE_E164] ?: "",
            rememberMe = prefs[Keys.REMEMBER_ME] ?: true,
            rememberedEmail = prefs[Keys.REMEMBERED_EMAIL] ?: "",
            lastGpsLat = prefs[Keys.LAST_GPS_LAT] ?: 0.0,
            lastGpsLng = prefs[Keys.LAST_GPS_LNG] ?: 0.0,
            lastGpsAddress = prefs[Keys.LAST_GPS_ADDRESS] ?: "",
            alertedNotifIds = prefs[Keys.ALERTED_NOTIF_IDS] ?: emptySet(),
            savedPayoutMethod = prefs[Keys.SAVED_PAYOUT_METHOD] ?: "",
            savedPayoutAccount = prefs[Keys.SAVED_PAYOUT_ACCOUNT] ?: "",
            savedPayoutBank = prefs[Keys.SAVED_PAYOUT_BANK] ?: "",
            savedPayoutTitle = prefs[Keys.SAVED_PAYOUT_TITLE] ?: "",
            pendingIntendedRole = prefs[Keys.PENDING_INTENDED_ROLE] ?: "",
            googleOtpSkippedForUid = prefs[Keys.GOOGLE_OTP_SKIPPED_UID] ?: ""
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        appContext.madadDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        appContext.madadDataStore.edit {
            it[Keys.DARK_MODE] = enabled
            it[Keys.THEME_MODE] = if (enabled) ThemeMode.DARK.code else ThemeMode.LIGHT.code
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        appContext.madadDataStore.edit {
            it[Keys.THEME_MODE] = mode.code
            it[Keys.DARK_MODE] = (mode == ThemeMode.DARK)
        }
    }

    suspend fun setPushAlertsEnabled(enabled: Boolean) {
        appContext.madadDataStore.edit { it[Keys.PUSH_ALERTS_ENABLED] = enabled }
    }

    suspend fun setEmailNotifsEnabled(enabled: Boolean) {
        appContext.madadDataStore.edit { it[Keys.EMAIL_NOTIFS_ENABLED] = enabled }
    }

    suspend fun setTermsAccepted(accepted: Boolean) {
        appContext.madadDataStore.edit { it[Keys.TERMS_ACCEPTED] = accepted }
    }

    suspend fun setPrivacyAcknowledged(acknowledged: Boolean) {
        appContext.madadDataStore.edit { it[Keys.PRIVACY_ACKNOWLEDGED] = acknowledged }
    }

    suspend fun resetAppSettings() {
        appContext.madadDataStore.edit {
            it[Keys.THEME_MODE] = ThemeMode.AUTO.code
            it[Keys.DARK_MODE] = false
            it[Keys.LANGUAGE] = AppLanguage.EN.code
            it[Keys.PUSH_ALERTS_ENABLED] = true
            it[Keys.EMAIL_NOTIFS_ENABLED] = false
        }
    }

    suspend fun setSelectedAreaId(areaId: String) {
        appContext.madadDataStore.edit { it[Keys.SELECTED_AREA_ID] = areaId }
    }

    suspend fun setOnboardingComplete(complete: Boolean) {
        appContext.madadDataStore.edit { it[Keys.ONBOARDING_COMPLETE] = complete }
    }

    suspend fun setPendingPhoneE164(phoneE164: String) {
        appContext.madadDataStore.edit { it[Keys.PENDING_PHONE_E164] = phoneE164 }
    }

    suspend fun setRememberedLogin(rememberMe: Boolean, email: String) {
        appContext.madadDataStore.edit {
            it[Keys.REMEMBER_ME] = rememberMe
            it[Keys.REMEMBERED_EMAIL] = if (rememberMe) email.trim() else ""
        }
    }

    suspend fun setLastGpsLocation(lat: Double, lng: Double, address: String) {
        appContext.madadDataStore.edit {
            it[Keys.LAST_GPS_LAT] = lat
            it[Keys.LAST_GPS_LNG] = lng
            it[Keys.LAST_GPS_ADDRESS] = address.take(180)
        }
    }

    suspend fun addAlertedNotifIds(ids: Collection<String>) {
        if (ids.isEmpty()) return
        appContext.madadDataStore.edit { prefs ->
            val current = prefs[Keys.ALERTED_NOTIF_IDS] ?: emptySet()
            val merged = (current + ids).toList().takeLast(200).toSet()
            prefs[Keys.ALERTED_NOTIF_IDS] = merged
        }
    }

    suspend fun setSavedPayoutDefaults(
        method: String,
        account: String,
        bankName: String,
        holderTitle: String
    ) {
        appContext.madadDataStore.edit {
            it[Keys.SAVED_PAYOUT_METHOD] = method.take(32)
            it[Keys.SAVED_PAYOUT_ACCOUNT] = account.take(40)
            it[Keys.SAVED_PAYOUT_BANK] = bankName.take(60)
            it[Keys.SAVED_PAYOUT_TITLE] = holderTitle.take(60)
        }
    }

    suspend fun setPendingIntendedRole(role: String) {
        appContext.madadDataStore.edit { it[Keys.PENDING_INTENDED_ROLE] = role.take(24) }
    }

    suspend fun setGoogleOtpSkippedForUid(uid: String) {
        appContext.madadDataStore.edit { it[Keys.GOOGLE_OTP_SKIPPED_UID] = uid.take(128) }
    }
}
