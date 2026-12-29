package com.example.core

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Calendar
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class ProviderCredentialMetadata(
    val cnicHash: String,
    val maskedCnic: String,
    val dobIso: String,
    val providerEmail: String,
    val providerName: String,
    val phoneE164: String,
    val firebaseUid: String,
    val authProvider: String = "",
    val kycSubmitted: Boolean
)

sealed interface ProviderAuthCheckResult {
    data class Success(val metadata: ProviderCredentialMetadata) : ProviderAuthCheckResult
    data object NotFound : ProviderAuthCheckResult
    data object WrongPassword : ProviderAuthCheckResult
    data class LockedOut(val secondsRemaining: Long) : ProviderAuthCheckResult
}

object ProviderCredentialStore {
    private const val PREFS_NAME = "madad_provider_creds"
    private const val KEY_BY_CNIC_PREFIX = "cred_cnic_"
    private const val KEY_UID_MAP_PREFIX = "uid_cnic_"
    private const val KEY_GLOBAL_CNIC_SALT = "cnic_index_salt"
    private const val KEY_FAIL_COUNT_PREFIX = "fail_count_"
    private const val KEY_LOCK_UNTIL_PREFIX = "lock_until_"

    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 20_000
    private const val PBKDF2_KEY_BITS = 256
    private const val SALT_BYTES = 16
    private const val MAX_FAILED_ATTEMPTS = 5
    private const val LOCKOUT_MS = 60_000L

    private val dummyPhones = setOf(
        "+923001234567",
        "03001234567",
        "923001234567",
        "3001234567"
    )
    private val dummyNames = setOf(
        "mardan demo tester",
        "demo user",
        "test user",
        "madad demo"
    )

    fun isDummyPhone(raw: String?): Boolean {
        val cleaned = raw?.trim().orEmpty()
        if (cleaned.isEmpty()) return false
        val digits = cleaned.filter { it.isDigit() }
        return cleaned in dummyPhones || digits in dummyPhones
    }

    fun isDummyName(raw: String?): Boolean {
        val cleaned = raw?.trim()?.lowercase(Locale.US).orEmpty()
        return cleaned in dummyNames
    }

    fun normalizeCnicDigits(raw: String): String =
        raw.filter { it.isDigit() }.take(13)

    fun isValidCnic(raw: String): Boolean =
        normalizeCnicDigits(raw).length == 13

    fun formatCnic(raw: String): String {
        val digits = normalizeCnicDigits(raw)
        return buildString {
            digits.forEachIndexed { index, ch ->
                if (index == 5 || index == 12) append('-')
                append(ch)
            }
        }
    }

    fun maskCnic(raw: String): String {
        val digits = normalizeCnicDigits(raw)
        if (digits.length != 13) return ""
        return "${digits.substring(0, 5)}-*******-${digits.last()}"
    }

    /** Validates ISO DOB format `YYYY-MM-DD` and confirms age is at least 18 years. */
    fun isValidAdultDobIso(dobIso: String): Boolean {
        val parts = dobIso.trim().split("-")
        if (parts.size != 3) return false
        val year = parts[0].toIntOrNull() ?: return false
        val month = parts[1].toIntOrNull() ?: return false
        val day = parts[2].toIntOrNull() ?: return false
        if (year < 1920 || month !in 1..12 || day !in 1..31) return false

        val checkCal = Calendar.getInstance().apply {
            isLenient = false
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        return try {
            checkCal.timeInMillis
            val today = Calendar.getInstance()
            var age = today.get(Calendar.YEAR) - year
            val todayMonth = today.get(Calendar.MONTH) + 1
            val todayDay = today.get(Calendar.DAY_OF_MONTH)
            if (todayMonth < month || (todayMonth == month && todayDay < day)) {
                age--
            }
            age in 18..105
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    fun formatDobDisplay(dobIso: String): String {
        val parts = dobIso.trim().split("-")
        if (parts.size != 3) return dobIso
        return "${parts[2].padStart(2, '0')}/${parts[1].padStart(2, '0')}/${parts[0]}"
    }

    fun dobMillisToIso(millis: Long): String {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = millis
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    suspend fun saveProviderCredential(
        context: Context,
        firebaseUid: String,
        rawCnic: String,
        dobIso: String,
        providerEmail: String,
        providerName: String,
        phoneE164: String,
        rawPassword: String?,
        authProvider: String = "",
        kycSubmitted: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        val cnicDigits = normalizeCnicDigits(rawCnic)
        if (cnicDigits.length != 13 || !isValidAdultDobIso(dobIso)) return@withContext false

        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cnicSalt = getOrCreateIndexSalt(prefs)
        val cnicHash = sha256Hex("$cnicSalt:$cnicDigits")
        val existingJson = prefs.getString("$KEY_BY_CNIC_PREFIX$cnicHash", null)
            ?.let { runCatching { JSONObject(it) }.getOrNull() }

        val saltBytes: ByteArray
        val passwordHashB64: String
        if (!rawPassword.isNullOrEmpty()) {
            saltBytes = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
            passwordHashB64 = derivePasswordHashBase64(rawPassword, saltBytes)
        } else if (existingJson != null && existingJson.optString("salt").isNotBlank() && existingJson.optString("pwHash").isNotBlank()) {
            saltBytes = Base64.decode(existingJson.optString("salt"), Base64.NO_WRAP)
            passwordHashB64 = existingJson.optString("pwHash")
        } else {
            return@withContext false
        }

        val saltB64 = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val json = JSONObject().apply {
            put("cnicHash", cnicHash)
            put("maskedCnic", maskCnic(cnicDigits))
            put("dobIso", dobIso.trim())
            put("providerEmail", providerEmail.trim().lowercase(Locale.US))
            put("providerName", providerName.trim().take(60))
            put("phoneE164", phoneE164.trim().take(20))
            put("firebaseUid", firebaseUid.trim())
            put("authProvider", authProvider.trim().ifBlank { existingJson?.optString("authProvider").orEmpty() })
            put("salt", saltB64)
            put("pwHash", passwordHashB64)
            put("kycSubmitted", kycSubmitted || (existingJson?.optBoolean("kycSubmitted", false) == true))
            put("updatedAtMs", System.currentTimeMillis())
        }

        prefs.edit()
            .putString("$KEY_BY_CNIC_PREFIX$cnicHash", json.toString())
            .putString("$KEY_UID_MAP_PREFIX${firebaseUid.trim()}", cnicHash)
            .remove("$KEY_FAIL_COUNT_PREFIX$cnicHash")
            .remove("$KEY_LOCK_UNTIL_PREFIX$cnicHash")
            .apply()
        true
    }

    suspend fun updateKycIdentityForUid(
        context: Context,
        firebaseUid: String,
        rawCnic: String,
        dobIso: String
    ): Boolean = withContext(Dispatchers.IO) {
        val cnicDigits = normalizeCnicDigits(rawCnic)
        if (cnicDigits.length != 13 || !isValidAdultDobIso(dobIso)) return@withContext false

        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = getMetadataByUidInternal(prefs, firebaseUid)
        if (existing != null && existing.maskedCnic.isNotBlank() && existing.dobIso.isNotBlank() && existing.kycSubmitted) {
            return@withContext false
        }
        val cnicSalt = getOrCreateIndexSalt(prefs)
        val cnicHash = sha256Hex("$cnicSalt:$cnicDigits")
        val existingJson = prefs.getString("$KEY_BY_CNIC_PREFIX$cnicHash", null)
            ?.let { runCatching { JSONObject(it) }.getOrNull() }
            ?: existing?.let { meta ->
                prefs.getString("$KEY_BY_CNIC_PREFIX${meta.cnicHash}", null)
                    ?.let { runCatching { JSONObject(it) }.getOrNull() }
            }

        val lockedMasked = existing?.maskedCnic?.takeIf { it.isNotBlank() } ?: maskCnic(cnicDigits)
        val lockedDob = existing?.dobIso?.takeIf { it.isNotBlank() } ?: dobIso.trim()
        val json = (existingJson ?: JSONObject()).apply {
            put("cnicHash", existing?.cnicHash?.takeIf { it.isNotBlank() } ?: cnicHash)
            put("maskedCnic", lockedMasked)
            put("dobIso", lockedDob)
            put("firebaseUid", firebaseUid.trim())
            put("kycSubmitted", true)
            put("updatedAtMs", System.currentTimeMillis())
        }

        val finalHash = existing?.cnicHash?.takeIf { it.isNotBlank() } ?: cnicHash
        prefs.edit()
            .putString("$KEY_BY_CNIC_PREFIX$finalHash", json.toString())
            .putString("$KEY_UID_MAP_PREFIX${firebaseUid.trim()}", finalHash)
            .apply()
        true
    }

    suspend fun getMetadataForUid(
        context: Context,
        firebaseUid: String
    ): ProviderCredentialMetadata? = withContext(Dispatchers.IO) {
        if (firebaseUid.isBlank()) return@withContext null
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        getMetadataByUidInternal(prefs, firebaseUid)
    }

    suspend fun verifyCredentials(
        context: Context,
        rawCnic: String,
        rawPassword: String
    ): ProviderAuthCheckResult = withContext(Dispatchers.IO) {
        val cnicDigits = normalizeCnicDigits(rawCnic)
        if (cnicDigits.length != 13) return@withContext ProviderAuthCheckResult.NotFound

        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cnicSalt = prefs.getString(KEY_GLOBAL_CNIC_SALT, null)
            ?: return@withContext ProviderAuthCheckResult.NotFound
        val cnicHash = sha256Hex("$cnicSalt:$cnicDigits")

        val lockUntil = prefs.getLong("$KEY_LOCK_UNTIL_PREFIX$cnicHash", 0L)
        val now = System.currentTimeMillis()
        if (lockUntil > now) {
            val remainingSec = ((lockUntil - now) / 1000L).coerceAtLeast(1L)
            return@withContext ProviderAuthCheckResult.LockedOut(remainingSec)
        }

        val storedRaw = prefs.getString("$KEY_BY_CNIC_PREFIX$cnicHash", null)
            ?: return@withContext ProviderAuthCheckResult.NotFound
        val json = runCatching { JSONObject(storedRaw) }.getOrNull()
            ?: return@withContext ProviderAuthCheckResult.NotFound

        val saltB64 = json.optString("salt")
        val storedHashB64 = json.optString("pwHash")
        if (saltB64.isBlank() || storedHashB64.isBlank()) {
            return@withContext ProviderAuthCheckResult.NotFound
        }

        val saltBytes = Base64.decode(saltB64, Base64.NO_WRAP)
        val expectedBytes = Base64.decode(storedHashB64, Base64.NO_WRAP)
        val actualBytes = derivePasswordHashBytes(rawPassword, saltBytes)

        val matched = MessageDigest.isEqual(expectedBytes, actualBytes)
        if (!matched) {
            val nextFails = prefs.getInt("$KEY_FAIL_COUNT_PREFIX$cnicHash", 0) + 1
            val editor = prefs.edit().putInt("$KEY_FAIL_COUNT_PREFIX$cnicHash", nextFails)
            if (nextFails >= MAX_FAILED_ATTEMPTS) {
                editor.putLong("$KEY_LOCK_UNTIL_PREFIX$cnicHash", now + LOCKOUT_MS)
                editor.putInt("$KEY_FAIL_COUNT_PREFIX$cnicHash", 0)
                editor.apply()
                return@withContext ProviderAuthCheckResult.LockedOut(LOCKOUT_MS / 1000L)
            }
            editor.apply()
            return@withContext ProviderAuthCheckResult.WrongPassword
        }

        prefs.edit()
            .remove("$KEY_FAIL_COUNT_PREFIX$cnicHash")
            .remove("$KEY_LOCK_UNTIL_PREFIX$cnicHash")
            .apply()

        ProviderAuthCheckResult.Success(parseMetadata(json))
    }

    private fun getMetadataByUidInternal(
        prefs: android.content.SharedPreferences,
        firebaseUid: String
    ): ProviderCredentialMetadata? {
        val cnicHash = prefs.getString("$KEY_UID_MAP_PREFIX${firebaseUid.trim()}", null) ?: return null
        val raw = prefs.getString("$KEY_BY_CNIC_PREFIX$cnicHash", null) ?: return null
        val json = runCatching { JSONObject(raw) }.getOrNull() ?: return null
        return parseMetadata(json)
    }

    private fun parseMetadata(json: JSONObject): ProviderCredentialMetadata =
        ProviderCredentialMetadata(
            cnicHash = json.optString("cnicHash"),
            maskedCnic = json.optString("maskedCnic"),
            dobIso = json.optString("dobIso"),
            providerEmail = json.optString("providerEmail"),
            providerName = json.optString("providerName"),
            phoneE164 = json.optString("phoneE164"),
            firebaseUid = json.optString("firebaseUid"),
            authProvider = json.optString("authProvider"),
            kycSubmitted = json.optBoolean("kycSubmitted", false)
        )

    private fun getOrCreateIndexSalt(prefs: android.content.SharedPreferences): String {
        val existing = prefs.getString(KEY_GLOBAL_CNIC_SALT, null)
        if (!existing.isNullOrBlank()) return existing
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val encoded = Base64.encodeToString(salt, Base64.NO_WRAP)
        prefs.edit().putString(KEY_GLOBAL_CNIC_SALT, encoded).apply()
        return encoded
    }

    private fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun derivePasswordHashBytes(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun derivePasswordHashBase64(password: String, salt: ByteArray): String =
        Base64.encodeToString(derivePasswordHashBytes(password, salt), Base64.NO_WRAP)
}
