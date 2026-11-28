package com.example.sipolahmobile.util

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun View.applyTopSystemBarInset() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val statusBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
        v.setPadding(
            v.paddingLeft,
            statusBars.top,
            v.paddingRight,
            v.paddingBottom
        )
        insets
    }
}

fun View.applyBottomNavigationBarInset() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val navBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
        v.setPadding(
            v.paddingLeft,
            v.paddingTop,
            v.paddingRight,
            navBars.bottom
        )
        insets
    }
}
