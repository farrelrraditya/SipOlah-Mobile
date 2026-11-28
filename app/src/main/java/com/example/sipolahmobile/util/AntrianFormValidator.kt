package com.example.sipolahmobile.util

object AntrianFormValidator {

    sealed class ValidationResult {
        object Valid : ValidationResult()
        data class Invalid(val messageResId: Int) : ValidationResult()
    }

    fun validateName(raw: String): Boolean {
        val trimmed = raw.trim().replace("\\s+".toRegex(), " ")
        return trimmed.length >= 2
    }

    fun validateWhatsapp(raw: String): Boolean {
        return WhatsappValidator.isValid(raw)
    }
}
