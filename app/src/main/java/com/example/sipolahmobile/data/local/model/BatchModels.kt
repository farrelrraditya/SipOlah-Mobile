package com.example.sipolahmobile.data.local.model

import com.example.sipolahmobile.domain.model.BatchStatus
import com.example.sipolahmobile.domain.model.ResultState

data class StockItem(
    val wasteTypeId: Long,
    val name: String,
    val stockKg: Double
)

data class BatchListItem(
    val id: Long,
    val code: String,
    val typeName: String,
    val picName: String,
    val status: BatchStatus,
    val startedAt: Long,
    val finishedAt: Long?,
    val resultState: ResultState,
    val resultWeightKg: Double?,
    val resultValue: Long?,
    val totalMaterialKg: Double
)

data class IngredientOption(
    val wasteTypeId: Long,
    val name: String,
    val stockKg: Double
)
