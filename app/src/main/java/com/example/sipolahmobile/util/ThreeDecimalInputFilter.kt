package com.example.sipolahmobile.util

import android.text.InputFilter
import android.text.Spanned

/**
 * InputFilter yang membatasi input angka desimal maksimal 3 digit di belakang koma.
 * Mendukung koma (,) dan titik (.) sebagai separator desimal.
 */
class ThreeDecimalInputFilter : InputFilter {
    private val pattern = Regex("^\\d*([.,]\\d{0,3})?$")

    override fun filter(
        source: CharSequence,
        start: Int,
        end: Int,
        dest: Spanned,
        dstart: Int,
        dend: Int
    ): CharSequence? {
        val result = StringBuilder(dest).replace(dstart, dend, source.subSequence(start, end).toString()).toString()
        return if (result.isEmpty() || pattern.matches(result)) null else ""
    }
}
