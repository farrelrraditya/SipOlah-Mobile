package com.example.sipolahmobile.ui.common

/**
 * Wrapper untuk data yang dipancarkan lewat LiveData sebagai event sekali jalan
 * (seperti Snackbar atau navigasi), agar tidak diproses ulang saat perubahan konfigurasi.
 */
open class Event<out T>(private val content: T) {

    var hasBeenHandled: Boolean = false
        private set

    fun getContentIfNotHandled(): T? {
        return if (hasBeenHandled) {
            null
        } else {
            hasBeenHandled = true
            content
        }
    }

    fun peekContent(): T = content
}
