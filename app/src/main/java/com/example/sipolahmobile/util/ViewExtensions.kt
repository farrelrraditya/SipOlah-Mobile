package com.example.sipolahmobile.util

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun View.applySystemBarInsets(
    applyTop: Boolean = true,
    applyBottom: Boolean = true
) {
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(
            v.paddingLeft,
            if (applyTop) systemBars.top else v.paddingTop,
            v.paddingRight,
            if (applyBottom) systemBars.bottom else v.paddingBottom
        )
        insets
    }
}
