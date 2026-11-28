package com.example.sipolahmobile.util

import java.math.BigDecimal
import java.math.RoundingMode

object StockMath {
    fun exceeds(weight: Double, stock: Double): Boolean {
        val weightBd = BigDecimal.valueOf(weight).setScale(3, RoundingMode.HALF_UP)
        val stockBd = BigDecimal.valueOf(stock).setScale(3, RoundingMode.HALF_UP)
        return weightBd > stockBd
    }

    fun round(value: Double): Double {
        return BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP).toDouble()
    }
}
