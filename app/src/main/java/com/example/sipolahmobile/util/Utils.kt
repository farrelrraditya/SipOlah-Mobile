package com.example.sipolahmobile.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object PasswordHasher {
    fun generateSalt(): String {
        val random = SecureRandom()
        val salt = ByteArray(16)
        random.nextBytes(salt)
        return salt.joinToString("") { "%02x".format(it) }
    }

    fun hash(password: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val combined = password + salt
        val bytes = md.digest(combined.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verify(password: String, salt: String, expectedHash: String): Boolean {
        val computed = hash(password, salt)
        return MessageDigest.isEqual(
            computed.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }
}

object WhatsappValidator {
    fun normalize(input: String): String {
        var clean = input.replace("[^0-9+]".toRegex(), "")
        if (clean.startsWith("+62")) {
            clean = "62" + clean.substring(3)
        } else if (clean.startsWith("0")) {
            clean = "62" + clean.substring(1)
        }
        return clean
    }

    fun isValid(input: String): Boolean {
        val clean = input.replace("[^0-9+]".toRegex(), "")
        val local = when {
            clean.startsWith("+62") -> "0" + clean.substring(3)
            clean.startsWith("62") -> "0" + clean.substring(2)
            clean.startsWith("0") -> clean
            else -> return false
        }
        // Pola: 08[1-9] diikuti 7-10 digit
        val regex = "^08[1-9][0-9]{7,10}$".toRegex()
        return regex.matches(local)
    }

    fun formatDisplay(normalized: String): String {
        return if (normalized.startsWith("62")) {
            "0" + normalized.substring(2)
        } else {
            normalized
        }
    }
}

object RupiahFormat {
    fun format(amount: Long): String {
        val format = NumberFormat.getNumberInstance(Locale("id", "ID"))
        return "Rp" + format.format(amount)
    }
}

object WeightFormat {
    fun format(weightKg: Double): String {
        val rounded = BigDecimal.valueOf(weightKg)
            .setScale(1, RoundingMode.HALF_UP)
            .toDouble()
        return if (rounded % 1.0 == 0.0) {
            "${rounded.toLong()} kg"
        } else {
            String.format(Locale.US, "%.1f kg", rounded)
        }
    }
}

object DateFormatId {
    private val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
    private val monthsShort = arrayOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

    fun format(epochMillis: Long): String {
        return sdf.format(Date(epochMillis))
    }

    fun shortDate(epochMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        val day = "%02d".format(cal.get(Calendar.DAY_OF_MONTH))
        val monthIdx = cal.get(Calendar.MONTH)
        val month = if (monthIdx in monthsShort.indices) monthsShort[monthIdx] else ""
        val year = cal.get(Calendar.YEAR)
        return "$day $month $year"
    }
}

object Initials {
    fun of(name: String): String {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return "AD"
        val firstWord = trimmed.split("\\s+".toRegex()).firstOrNull() ?: ""
        return if (firstWord.length >= 2) {
            firstWord.substring(0, 2).uppercase(Locale.ROOT)
        } else {
            firstWord.uppercase(Locale.ROOT)
        }
    }
}

object MoneyCalculator {
    fun lineValue(weightKg: Double, tariffPerUnit: Long): Long {
        if (weightKg <= 0.0 || tariffPerUnit <= 0L) return 0L
        val weightBd = BigDecimal.valueOf(weightKg)
        val tariffBd = BigDecimal.valueOf(tariffPerUnit)
        return weightBd.multiply(tariffBd).setScale(0, RoundingMode.HALF_UP).toLong()
    }

    fun lineValue(weightBd: BigDecimal?, tariffPerUnit: Long): Long {
        if (weightBd == null || weightBd <= BigDecimal.ZERO || tariffPerUnit <= 0L) return 0L
        val tariffBd = BigDecimal.valueOf(tariffPerUnit)
        return weightBd.multiply(tariffBd).setScale(0, RoundingMode.HALF_UP).toLong()
    }
}

object WeightInput {
    fun parse(text: String): Double? {
        val clean = text.trim().replace(',', '.')
        if (clean.isEmpty()) return null
        return clean.toDoubleOrNull()
    }

    fun parseBigDecimal(text: String): BigDecimal? {
        val clean = text.trim().replace(',', '.')
        if (clean.isEmpty()) return null
        return try {
            BigDecimal(clean)
        } catch (e: Exception) {
            null
        }
    }

    sealed class ValidationResult {
        object Valid : ValidationResult()
        data class Error(val message: String) : ValidationResult()
    }

    fun validate(text: String): ValidationResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult.Error("Berat harus lebih dari 0")
        }
        val clean = trimmed.replace(',', '.')
        val bd = try {
            BigDecimal(clean)
        } catch (e: Exception) {
            return ValidationResult.Error("Format berat tidak valid")
        }

        if (bd <= BigDecimal.ZERO) {
            return ValidationResult.Error("Berat harus lebih dari 0")
        }
        if (bd > BigDecimal(99999)) {
            return ValidationResult.Error("Berat maksimal 99999 kg")
        }
        // Validasi maksimal 3 desimal
        val scale = bd.scale()
        if (scale > 3) {
            return ValidationResult.Error("Format berat tidak valid")
        }
        return ValidationResult.Valid
    }
}
