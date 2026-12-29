package com.example.core

sealed interface PkrParseResult {
    data class Valid(val amountPkr: Long) : PkrParseResult
    data object Empty : PkrParseResult
    data object HasDecimal : PkrParseResult
    data object Invalid : PkrParseResult
}

object DigitUtils {
    /**
     * Converts Urdu/Persian (۰-۹) and Arabic-Indic (٠-٩) digits to ASCII (0-9).
     */
    fun normalizeDigits(input: String): String {
        if (input.isEmpty()) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append((ch - '۰' + '0'.code).toChar())
                in '٠'..'٩' -> sb.append((ch - '٠' + '0'.code).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Strictly parses whole-rupee PKR inputs.
     * Rejects decimal values (e.g. "500.50") explicitly instead of multiplying by 100.
     */
    fun parseWholePkrInput(raw: String): PkrParseResult {
        val normalized = normalizeDigits(raw)
            .replace(",", "")
            .replace(" ", "")
            .replace("\u00A0", "")
            .trim()
        if (normalized.isEmpty()) return PkrParseResult.Empty
        if (normalized.contains('.')) {
            val parts = normalized.split('.')
            if (parts.size == 2 && parts[1].all { it == '0' } && parts[0].all { it.isDigit() } && parts[0].isNotEmpty()) {
                val value = parts[0].toLongOrNull() ?: return PkrParseResult.Invalid
                return if (value >= 0L) PkrParseResult.Valid(value) else PkrParseResult.Invalid
            }
            return PkrParseResult.HasDecimal
        }
        if (!normalized.all { it.isDigit() }) return PkrParseResult.Invalid
        val value = normalized.toLongOrNull() ?: return PkrParseResult.Invalid
        return if (value >= 0L) PkrParseResult.Valid(value) else PkrParseResult.Invalid
    }
}
