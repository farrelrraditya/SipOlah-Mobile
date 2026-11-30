package com.example.sipolahmobile.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.sipolahmobile.data.local.SipOlahDatabase
import com.example.sipolahmobile.data.local.entity.BatchEntity
import com.example.sipolahmobile.data.local.entity.DepositEntity
import com.example.sipolahmobile.data.local.entity.DepositItemEntity
import com.example.sipolahmobile.data.local.entity.PicEntity
import com.example.sipolahmobile.data.local.entity.ProcessingTypeEntity
import com.example.sipolahmobile.data.local.entity.ResidentEntity
import com.example.sipolahmobile.data.local.entity.WasteTypeEntity
import com.example.sipolahmobile.domain.model.BatchStatus
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.domain.model.Period
import com.example.sipolahmobile.domain.model.ResultState
import com.example.sipolahmobile.util.Clock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar

@RunWith(AndroidJUnit4::class)
class DashboardRepositoryTest {

    private lateinit var db: SipOlahDatabase
    private lateinit var repository: DashboardRepository
    private var fixedNow: Long = 0L

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SipOlahDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        fixedNow = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 30, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        repository = DashboardRepository(
            dashboardDao = db.dashboardDao(),
            clock = object : Clock {
                override fun now(): Long = fixedNow
            }
        )

        val residentId = db.residentDao().insert(
            ResidentEntity(name = "Bu Siti", whatsapp = "628111111111", createdAt = fixedNow)
        )
        val wasteId = db.wasteTypeDao().insert(
            WasteTypeEntity(name = "Botol Plastik", unit = "kg", tariffPerUnit = 2500L, createdAt = fixedNow)
        )
        val typeId = db.processingTypeDao().insert(
            ProcessingTypeEntity(name = "Kompos", unit = "kg", valuePerUnit = 5000L, description = "")
        )
        val picId = db.picDao().insert(PicEntity(name = "Pak Hadi", whatsapp = "628222222222"))

        // Setoran 1: hari ini, sudah dipilah (harus masuk HARI dan BULAN)
        val todayDepositId = db.depositDao().insert(
            DepositEntity(
                code = "STR-001",
                residentId = residentId,
                status = DepositStatus.MENUNGGU_BAYAR,
                queuedAt = fixedNow - 3600_000L,
                sortedAt = fixedNow - 1800_000L,
                totalCost = 10000L
            )
        )
        db.depositDao().insertItems(
            listOf(
                DepositItemEntity(
                    depositId = todayDepositId,
                    wasteTypeId = wasteId,
                    weightKg = 4.0,
                    tariffSnapshot = 2500L,
                    lineValue = 10000L
                )
            )
        )

        // Setoran 2: 3 hari lalu (27 Nov 2026 -> masuk BULAN, tidak masuk HARI)
        val threeDaysAgo = fixedNow - 3L * 24 * 3600_000L
        val earlierMonthDepositId = db.depositDao().insert(
            DepositEntity(
                code = "STR-002",
                residentId = residentId,
                status = DepositStatus.SELESAI,
                queuedAt = threeDaysAgo,
                sortedAt = threeDaysAgo,
                paidAt = threeDaysAgo,
                totalCost = 15000L
            )
        )
        db.depositDao().insertItems(
            listOf(
                DepositItemEntity(
                    depositId = earlierMonthDepositId,
                    wasteTypeId = wasteId,
                    weightKg = 6.0,
                    tariffSnapshot = 2500L,
                    lineValue = 15000L
                )
            )
        )

        // Setoran 3: belum dipilah (sortedAt = null), tidak boleh dihitung
        val unsortedId = db.depositDao().insert(
            DepositEntity(
                code = "STR-003",
                residentId = residentId,
                status = DepositStatus.MENUNGGU_PILAH,
                queuedAt = fixedNow,
                totalCost = 5000L
            )
        )
        db.depositDao().insertItems(
            listOf(
                DepositItemEntity(
                    depositId = unsortedId,
                    wasteTypeId = wasteId,
                    weightKg = 2.0,
                    tariffSnapshot = 2500L,
                    lineValue = 5000L
                )
            )
        )

        // Batch 1: DIOLAH (snapshot = 1)
        db.batchDao().insert(
            BatchEntity(
                code = "BTH-001",
                processingTypeId = typeId,
                picId = picId,
                status = BatchStatus.DIOLAH,
                startedAt = fixedNow - 5000_000L,
                resultState = ResultState.BELUM_DICATAT
            )
        )

        // Batch 2: SELESAI + DICATAT hari ini (4.5 kg)
        db.batchDao().insert(
            BatchEntity(
                code = "BTH-002",
                processingTypeId = typeId,
                picId = picId,
                status = BatchStatus.SELESAI,
                startedAt = fixedNow - 4000_000L,
                finishedAt = fixedNow - 2000_000L,
                resultState = ResultState.DICATAT,
                resultWeightKg = 4.5,
                resultValue = 22500L,
                resultRecordedAt = fixedNow - 1000_000L
            )
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun observeStats_filtersByPeriod_andKeepsActiveBatchesAsSnapshot() = runBlocking {
        val todayStats = repository.observeStats(Period.HARI).first()
        assertEquals(4.0, todayStats.collectedKg, 0.001)
        assertEquals(10000L, todayStats.valueRp)
        assertEquals(4.5, todayStats.resultKg, 0.001)
        assertEquals(1, todayStats.activeBatches)

        val monthStats = repository.observeStats(Period.BULAN).first()
        assertEquals(10.0, monthStats.collectedKg, 0.001)
        assertEquals(25000L, monthStats.valueRp)
        assertEquals(4.5, monthStats.resultKg, 0.001)
        assertEquals(1, monthStats.activeBatches)
    }
}
