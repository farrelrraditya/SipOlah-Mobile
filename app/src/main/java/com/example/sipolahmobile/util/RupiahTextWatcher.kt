package com.example.sipolahmobile.util

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import java.text.NumberFormat
import java.util.Locale

/**
 * TextWatcher yang memformat input angka menjadi format Rupiah (Rp1.000.000).
 * Gunakan bersama inputType="number" (bukan numberDecimal).
 * Maks 9 digit angka (Rp999.999.999).
 */
class RupiahTextWatcher(private val editText: EditText) : TextWatcher {

    private var isUpdating = false
    private val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

    override fun afterTextChanged(s: Editable?) {
        if (isUpdating) return
        isUpdating = true

        val raw = s.toString()
        val digits = raw.replace("[^0-9]".toRegex(), "")

        // Batasi 9 digit
        val trimmed = if (digits.length > 9) digits.substring(0, 9) else digits

        val formatted = if (trimmed.isEmpty()) {
            ""
        } else {
            val amount = trimmed.toLongOrNull() ?: 0L
            "Rp" + formatter.format(amount)
        }

        editText.setText(formatted)
        editText.setSelection(formatted.length)

        isUpdating = false
    }

    companion object {
        /**
         * Ambil nilai Long dari teks yang sudah diformat (misal "Rp1.500.000" → 1500000L).
         * Kembalikan null jika kosong atau bukan angka valid.
         */
        fun parse(text: String): Long? {
            val digits = text.replace("[^0-9]".toRegex(), "")
            if (digits.isEmpty()) return null
            return digits.toLongOrNull()
        }
    }
}
