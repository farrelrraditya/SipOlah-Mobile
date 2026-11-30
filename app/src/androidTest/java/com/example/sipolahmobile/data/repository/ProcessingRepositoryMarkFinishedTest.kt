package com.example.sipolahmobile.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.sipolahmobile.data.local.SipOlahDatabase
import com.example.sipolahmobile.data.local.entity.BatchEntity
import com.example.sipolahmobile.data.local.entity.PicEntity
import com.example.sipolahmobile.data.local.entity.ProcessingTypeEntity
import com.example.sipolahmobile.domain.model.BatchStatus
import com.example.sipolahmobile.domain.model.ResultState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProcessingRepositoryMarkFinishedTest {

    private lateinit var db: SipOlahDatabase
    private lateinit var repository: ProcessingRepository
    private var batchId: Long = 0L

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SipOlahDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        val typeId = db.processingTypeDao().insert(
            ProcessingTypeEntity(name = "Kompos", unit = "kg", valuePerUnit = 5000L, description = "")
        )
        val picId = db.picDao().insert(
            PicEntity(name = "Pak Hadi", whatsapp = "628111111111")
        )
        batchId = db.batchDao().insert(
            BatchEntity(
                code = "BTH-008",
                processingTypeId = typeId,
                picId = picId,
                status = BatchStatus.DIOLAH,
                startedAt = 1_700_000_000_000L,
                resultState = ResultState.BELUM_DICATAT
            )
        )

        repository = ProcessingRepository(
            database = db,
            batchDao = db.batchDao(),
            wasteTypeDao = db.wasteTypeDao(),
            processingTypeDao = db.processingTypeDao(),
            picDao = db.picDao()
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun markFinished_succeedsFromDiolah_setsFinishedAt_keepsResultState_andRejectsRepeat() = runBlocking {
        val firstResult = repository.markFinished(batchId)
        assertTrue(firstResult is ProcessBatchResult.Success)

        val finishedList = repository.getBatchListFlow(BatchStatus.SELESAI).first()
        assertEquals(1, finishedList.size)
        val finished = finishedList.first()
        assertEquals(BatchStatus.SELESAI, finished.status)
        assertNotNull(finished.finishedAt)
        assertEquals(ResultState.BELUM_DICATAT, finished.resultState)

        val secondResult = repository.markFinished(batchId)
        assertTrue(secondResult is ProcessBatchResult.AlreadyProcessed)
    }
}
