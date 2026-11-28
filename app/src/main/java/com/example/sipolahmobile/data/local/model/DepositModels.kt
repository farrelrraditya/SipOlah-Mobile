package com.example.sipolahmobile.data.local.model

import com.example.sipolahmobile.domain.model.DepositStatus

data class DepositListItem(
    val id: Long,
    val code: String,
    val residentName: String,
    val status: DepositStatus,
    val queuedAt: Long,
    val totalCost: Long,
    val totalWeightKg: Double
)

data class StatusCount(
    val status: DepositStatus,
    val total: Int
)

data class DepositHeader(
    val id: Long,
    val code: String,
    val residentName: String,
    val whatsapp: String,
    val status: DepositStatus,
    val queuedAt: Long,
    val paidAt: Long?,
    val totalCost: Long
)

data class DepositLine(
    val id: Long,
    val wasteTypeName: String,
    val weightKg: Double,
    val tariffSnapshot: Long,
    val lineValue: Long
)
