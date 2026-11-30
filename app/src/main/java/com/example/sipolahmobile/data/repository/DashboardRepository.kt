package com.example.sipolahmobile.data.repository

import com.example.sipolahmobile.data.local.dao.DashboardDao
import com.example.sipolahmobile.domain.model.Period
import com.example.sipolahmobile.util.Clock
import com.example.sipolahmobile.util.PeriodRange
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class DashboardStats(
    val collectedKg: Double,
    val valueRp: Long,
    val resultKg: Double,
    val activeBatches: Int
)

data class PendingCounts(
    val sort: Int,
    val pay: Int,
    val record: Int
) {
    val total: Int get() = sort + pay + record
}

class DashboardRepository(
    private val dashboardDao: DashboardDao,
    private val clock: Clock
) {
    fun observeStats(period: Period): Flow<DashboardStats> {
        val start = PeriodRange.startOf(period, clock.now())
        return combine(
            dashboardDao.observeCollectedKg(start),
            dashboardDao.observeValueRp(start),
            dashboardDao.observeResultKg(start),
            dashboardDao.observeActiveBatches()
        ) { collectedKg, valueRp, resultKg, activeBatches ->
            DashboardStats(
                collectedKg = collectedKg,
                valueRp = valueRp,
                resultKg = resultKg,
                activeBatches = activeBatches
            )
        }
    }

    fun observePending(): Flow<PendingCounts> = combine(
        dashboardDao.observePendingSort(),
        dashboardDao.observePendingPay(),
        dashboardDao.observePendingRecord()
    ) { sort, pay, record ->
        PendingCounts(sort = sort, pay = pay, record = record)
    }
}
