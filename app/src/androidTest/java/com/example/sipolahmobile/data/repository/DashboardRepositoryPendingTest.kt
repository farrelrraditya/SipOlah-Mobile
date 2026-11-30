package com.example.sipolahmobile.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.sipolahmobile.data.local.SipOlahDatabase
import com.example.sipolahmobile.data.local.entity.BatchEntity
import com.example.sipolahmobile.data.local.entity.DepositEntity
import com.example.sipolahmobile.data.local.entity.PicEntity
import com.example.sipolahmobile.data.local.entity.ProcessingTypeEntity
import com.example.sipolahmobile.data.local.entity.ResidentEntity
import com.example.sipolahmobile.domain.model.BatchStatus
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.domain.model.ResultState
import com.example.sipolahmobile.util.Clock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DashboardRepositoryPendingTest {

    private lateinit var db: SipOlahDatabase
    private lateinit var repository: DashboardRepository
    private val fixedNow = 1_700_000_000_000L

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SipOlahDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = DashboardRepository(
            dashboardDao = db.dashboardDao(),
            clock = object : Clock {
                override fun now(): Long = fixedNow
            }
        )
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun observePending_countsSortPayAndRecordAccurately() = runBlocking {
        val residentId = db.residentDao().insert(
            ResidentEntity(name = "Pak Budi", whatsapp = "628111111111", createdAt = fixedNow)
        )
        val typeId = db.processingTypeDao().insert(
            ProcessingTypeEntity(name = "Kompos", unit = "kg", valuePerUnit = 5000L, description = "")
        )
        val picId = db.picDao().insert(PicEntity(name = "Pak Hadi", whatsapp = "628222222222"))

        // 1 menunggu pilah, 2 menunggu bayar, 1 selesai (diabaikan)
        db.depositDao().insert(
            DepositEntity(
                code = "STR-001",
                residentId = residentId,
                status = DepositStatus.MENUNGGU_PILAH,
                queuedAt = fixedNow
            )
        )
        db.depositDao().insert(
            DepositEntity(
                code = "STR-002",
                residentId = residentId,
                status = DepositStatus.MENUNGGU_BAYAR,
                queuedAt = fixedNow,
                sortedAt = fixedNow,
                totalCost = 5000L
            )
        )
        db.depositDao().insert(
            DepositEntity(
                code = "STR-003",
                residentId = residentId,
                status = DepositStatus.MENUNGGU_BAYAR,
                queuedAt = fixedNow,
                sortedAt = fixedNow,
                totalCost = 7000L
            )
        )
        db.depositDao().insert(
            DepositEntity(
                code = "STR-004",
                residentId = residentId,
                status = DepositStatus.SELESAI,
                queuedAt = fixedNow,
                sortedAt = fixedNow,
                paidAt = fixedNow,
                totalCost = 9000L
            )
        )

        // 1 batch SELESAI + BELUM_DICATAT (dihitung), 1 batch DIOLAH (diabaikan), 1 batch SELESAI + DICATAT (diabaikan)
        db.batchDao().insert(
            BatchEntity(
                code = "BCH-001",
                processingTypeId = typeId,
                picId = picId,
                status = BatchStatus.SELESAI,
                startedAt = fixedNow,
                finishedAt = fixedNow,
                resultState = ResultState.BELUM_DICATAT
            )
        )
        db.batchDao().insert(
            BatchEntity(
                code = "BCH-002",
                processingTypeId = typeId,
                picId = picId,
                status = BatchStatus.DIOLAH,
                startedAt = fixedNow,
                resultState = ResultState.BELUM_DICATAT
            )
        )
        db.batchDao().insert(
            BatchEntity(
                code = "BCH-003",
                processingTypeId = typeId,
                picId = picId,
                status = BatchStatus.SELESAI,
                startedAt = fixedNow,
                finishedAt = fixedNow,
                resultState = ResultState.DICATAT,
                resultWeightKg = 4.0,
                resultValue = 20000L,
                resultRecordedAt = fixedNow
            )
        )

        val pending = repository.observePending().first()
        assertEquals(1, pending.sort)
        assertEquals(2, pending.pay)
        assertEquals(1, pending.record)
        assertEquals(4, pending.total)
    }

    @Test
    fun observePending_returnsZeroWhenEmpty() = runBlocking {
        val pending = repository.observePending().first()
        assertEquals(0, pending.sort)
        assertEquals(0, pending.pay)
        assertEquals(0, pending.record)
        assertEquals(0, pending.total)
    }
}
