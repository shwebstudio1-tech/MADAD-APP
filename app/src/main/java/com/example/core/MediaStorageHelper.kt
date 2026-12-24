package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.model.WithdrawalMethod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max
import kotlin.math.roundToInt

data class CompressedMediaPayload(
    val base64Data: String,
    val byteSize: Long,
    val mimeType: String = "image/jpeg"
)

data class PaymentValidationResult(
    val valid: Boolean,
    val normalizedChannel: String,
    val normalizedReference: String,
    val errorKey: String? = null
)

data class WithdrawalValidationResult(
    val valid: Boolean,
    val formattedAccountLabel: String,
    val errorKey: String? = null
)

object MediaStorageHelper {
    const val MAX_IMAGE_BYTES = 220_000
    private const val MAX_DIMENSION_PX = 640
    private val decodedBitmapCache = ConcurrentHashMap<String, ImageBitmap>()

    suspend fun compressImageToBase64(
        context: Context,
        uri: Uri
    ): Result<CompressedMediaPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val isAppCacheFile = isAppOwnedCacheFileUri(context, uri)
            require(MadadStrings.isSafeContentUri(uri) || isAppCacheFile) {
                "Only content:// URIs from the system Photo Picker are permitted."
            }

            val rawBytes = readUriBytesSafely(context, uri)
                ?: error("Unable to open selected image. Please pick another photo from your gallery.")

            val decoded = decodeBitmapRobust(context, uri, rawBytes, MAX_DIMENSION_PX)
                ?: error("Selected file is not a readable image.")

            val scaled = scaleDownIfNeeded(decoded, MAX_DIMENSION_PX)
            if (scaled !== decoded) {
                decoded.recycle()
            }

            val jpegBytes = compressJpegWithinBudget(scaled, MAX_IMAGE_BYTES)
            scaled.recycle()

            val encoded = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
            CompressedMediaPayload(
                base64Data = encoded,
                byteSize = jpegBytes.size.toLong(),
                mimeType = "image/jpeg"
            )
        }
    }

    /**
     * Immediately copies a Photo Picker URI into app-private cache while the temporary
     * read permission grant is active, preventing "Unable to open image stream." on Save.
     */
    suspend fun copyPickedImageToTempCache(
        context: Context,
        sourceUri: Uri
    ): Uri? = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = readUriBytesSafely(context, sourceUri) ?: return@runCatching null
            if (bytes.isEmpty()) return@runCatching null
            val dir = File(context.cacheDir, "picked_images").apply { mkdirs() }
            val outFile = File(dir, "pick_${System.currentTimeMillis()}.img")
            outFile.writeBytes(bytes)
            Uri.fromFile(outFile)
        }.getOrNull()
    }

    fun isAppOwnedCacheFileUri(context: Context, uri: Uri): Boolean {
        if (!uri.scheme.equals("file", ignoreCase = true)) return false
        val path = uri.path ?: return false
        return runCatching {
            val target = File(path).canonicalPath
            val cacheRoot = context.cacheDir.canonicalPath
            target.startsWith(cacheRoot)
        }.getOrDefault(false)
    }

    suspend fun decodePreviewBitmap(
        context: Context,
        uri: Uri,
        maxDimension: Int
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        if (!MadadStrings.isSafeContentUri(uri) && !isAppOwnedCacheFileUri(context, uri)) {
            return@withContext null
        }
        runCatching {
            val bytes = readUriBytesSafely(context, uri) ?: return@runCatching null
            decodeBitmapRobust(context, uri, bytes, maxDimension)?.asImageBitmap()
        }.getOrNull()
    }

    private fun readUriBytesSafely(context: Context, uri: Uri): ByteArray? {
        if (isAppOwnedCacheFileUri(context, uri)) {
            val path = uri.path ?: return null
            return runCatching {
                File(path).takeIf { it.exists() && it.length() > 0L }?.readBytes()
            }.getOrNull()
        }
        val resolver = context.contentResolver
        // Attempt 1: standard ContentResolver input stream
        val fromStream = runCatching {
            resolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()
        if (fromStream != null && fromStream.isNotEmpty()) return fromStream

        // Attempt 2: ParcelFileDescriptor fallback (helps on some OEM gallery / cloud providers)
        return runCatching {
            resolver.openFileDescriptor(uri, "r")?.use { pfd ->
                android.os.ParcelFileDescriptor.AutoCloseInputStream(pfd).use { it.readBytes() }
            }
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    private fun decodeBitmapRobust(
        context: Context,
        uri: Uri,
        rawBytes: ByteArray,
        maxDim: Int
    ): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
        if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            var inSampleSize = 1
            while ((bounds.outWidth / inSampleSize) > maxDim * 2 || (bounds.outHeight / inSampleSize) > maxDim * 2) {
                inSampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val bmp = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
            if (bmp != null) return bmp
        }
        // Fallback for HEIC / AVIF / newer Photo Picker formats on API 28+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val fromBytes = runCatching {
                val src = android.graphics.ImageDecoder.createSource(java.nio.ByteBuffer.wrap(rawBytes))
                android.graphics.ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                    decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                }
            }.getOrNull()
            if (fromBytes != null) return fromBytes

            return runCatching {
                val src = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
                android.graphics.ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                    decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                }
            }.getOrNull()
        }
        return null
    }

    fun cacheMediaLocally(context: Context, mediaId: String, base64Data: String) {
        if (mediaId.isBlank() || base64Data.isBlank()) return
        runCatching {
            val bytes = Base64.decode(base64Data, Base64.DEFAULT)
            val cacheDir = File(context.filesDir, "media_cache").apply { mkdirs() }
            val safeName = mediaId.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            File(cacheDir, "$safeName.jpg").writeBytes(bytes)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()?.let { bmp ->
                decodedBitmapCache[mediaId] = bmp
            }
        }
    }

    fun loadCachedBase64(context: Context, mediaId: String): String? {
        if (mediaId.isBlank()) return null
        return runCatching {
            val safeName = mediaId.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val file = File(File(context.filesDir, "media_cache"), "$safeName.jpg")
            if (file.exists() && file.length() > 0L) {
                Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
            } else {
                null
            }
        }.getOrNull()
    }

    fun decodeBase64ToImageBitmap(mediaId: String?, base64Data: String?): ImageBitmap? {
        if (base64Data.isNullOrBlank()) return null
        if (!mediaId.isNullOrBlank()) {
            decodedBitmapCache[mediaId]?.let { return it }
        }
        return runCatching {
            val bytes = Base64.decode(base64Data, Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            if (bmp != null && !mediaId.isNullOrBlank()) {
                decodedBitmapCache[mediaId] = bmp
            }
            bmp
        }.getOrNull()
    }

    fun clearLocalMediaCache(context: Context) {
        decodedBitmapCache.clear()
        runCatching {
            File(context.filesDir, "media_cache").deleteRecursively()
        }
    }

    fun getLocalCacheSizeBytes(context: Context): Long {
        fun dirSize(dir: File?): Long {
            if (dir == null || !dir.exists()) return 0L
            return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
        return runCatching {
            dirSize(File(context.filesDir, "media_cache")) + dirSize(context.cacheDir)
        }.getOrDefault(0L)
    }

    fun clearAllLocalCache(context: Context): Long {
        decodedBitmapCache.clear()
        runCatching {
            File(context.filesDir, "media_cache").deleteRecursively()
        }
        runCatching {
            context.cacheDir?.listFiles()?.forEach { child ->
                child.deleteRecursively()
            }
        }
        return getLocalCacheSizeBytes(context)
    }

    fun formatCacheSize(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        return if (kb < 1024.0) {
            String.format(java.util.Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
        } else {
            String.format(java.util.Locale.US, "%.1f MB", kb / 1024.0)
        }
    }

    private fun scaleDownIfNeeded(source: Bitmap, maxDim: Int): Bitmap {
        val largest = max(source.width, source.height)
        if (largest <= maxDim) return source
        val scale = maxDim.toFloat() / largest.toFloat()
        val targetW = (source.width * scale).roundToInt().coerceAtLeast(1)
        val targetH = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }

    private fun compressJpegWithinBudget(bitmap: Bitmap, maxBytes: Int): ByteArray {
        val qualities = intArrayOf(75, 62, 50, 38, 28)
        var lastBytes = ByteArray(0)
        for (q in qualities) {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, q, out)
            lastBytes = out.toByteArray()
            if (lastBytes.size <= maxBytes) {
                return lastBytes
            }
        }
        // Final resize pass if high-entropy photo still exceeded maxBytes
        val half = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * 0.7f).roundToInt().coerceAtLeast(1),
            (bitmap.height * 0.7f).roundToInt().coerceAtLeast(1),
            true
        )
        val out = ByteArrayOutputStream()
        half.compress(Bitmap.CompressFormat.JPEG, 40, out)
        half.recycle()
        return out.toByteArray().also {
            if (it.size > maxBytes) error("Compressed image exceeds maximum permitted upload size.")
        }
    }
}

object PaymentValidationHelper {
    private val PK_IBAN_REGEX = Regex("^PK[0-9]{2}[A-Z0-9]{20}$")
    private val BANK_ACCT_REGEX = Regex("^[0-9]{10,18}$")
    private val REFERENCE_REGEX = Regex("^[A-Za-z0-9+\\-_./# ]{5,64}$")

    fun requiresReference(channel: String): Boolean {
        val upper = channel.trim().uppercase()
        return upper in setOf("CARD", "JAZZCASH", "EASYPAISA", "BANK_TRANSFER")
    }

    fun validateBookingPaymentInput(
        channel: String,
        reference: String
    ): PaymentValidationResult {
        val normalizedChannel = channel.trim().uppercase().ifBlank { "CASH" }.take(32)
        val cleanedRef = reference.trim().take(64)
        if (!requiresReference(normalizedChannel)) {
            return PaymentValidationResult(
                valid = true,
                normalizedChannel = "CASH",
                normalizedReference = ""
            )
        }
        if (cleanedRef.length < 5 || !REFERENCE_REGEX.matches(cleanedRef)) {
            return PaymentValidationResult(
                valid = false,
                normalizedChannel = normalizedChannel,
                normalizedReference = cleanedRef,
                errorKey = "INVALID_TID"
            )
        }
        return PaymentValidationResult(
            valid = true,
            normalizedChannel = normalizedChannel,
            normalizedReference = cleanedRef
        )
    }

    fun validateWithdrawalInput(
        method: WithdrawalMethod,
        accountRaw: String,
        holderTitle: String,
        bankName: String
    ): WithdrawalValidationResult {
        val cleanTitle = holderTitle.trim().replace("|", " ")
        if (cleanTitle.length < 2) {
            return WithdrawalValidationResult(false, "", "INVALID_HOLDER_TITLE")
        }
        val cleanAccount = accountRaw.trim()
        return when (method) {
            WithdrawalMethod.JAZZCASH, WithdrawalMethod.EASYPAISA -> {
                val e164 = MadadStrings.normalizePakistanPhoneToE164(cleanAccount)
                if (e164 == null) {
                    WithdrawalValidationResult(false, "", "INVALID_WALLET_PHONE")
                } else {
                    val label = "$e164 • $cleanTitle".take(80)
                    WithdrawalValidationResult(true, label)
                }
            }
            WithdrawalMethod.BANK_TRANSFER -> {
                val cleanBank = bankName.trim().replace("|", " ")
                if (cleanBank.length < 2) {
                    return WithdrawalValidationResult(false, "", "INVALID_BANK_NAME")
                }
                val normalizedAcct = cleanAccount.replace(" ", "").replace("-", "").uppercase()
                val validIbanOrAcct = PK_IBAN_REGEX.matches(normalizedAcct) ||
                    BANK_ACCT_REGEX.matches(normalizedAcct)
                if (!validIbanOrAcct) {
                    return WithdrawalValidationResult(false, "", "INVALID_BANK_ACCOUNT")
                }
                val masked = if (normalizedAcct.length > 8) {
                    "${normalizedAcct.take(4)}…${normalizedAcct.takeLast(4)}"
                } else {
                    normalizedAcct
                }
                val label = "$cleanBank ($masked) • $cleanTitle".take(80)
                WithdrawalValidationResult(true, label)
            }
        }
    }
}
