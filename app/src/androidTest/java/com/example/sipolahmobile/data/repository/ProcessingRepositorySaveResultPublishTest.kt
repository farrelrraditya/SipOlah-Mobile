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
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProcessingRepositorySaveResultPublishTest {

    private lateinit var db: SipOlahDatabase
    private lateinit var repository: ProcessingRepository
    private var typeId: Long = 0L
    private var picId: Long = 0L

    @Before
    fun setup() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SipOlahDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        typeId = db.processingTypeDao().insert(
            ProcessingTypeEntity(name = "Paving Plastik", unit = "buah", valuePerUnit = 2500L, description = "")
        )
        picId = db.picDao().insert(
            PicEntity(name = "Ibu Rina", whatsapp = "628222222222")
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
    fun saveResult_succeedsOnlyWhenSelesaiAndBelumDicatat_setsTimestampAndRejectsInvalidStates() = runBlocking {
        val activeBatchId = db.batchDao().insert(
            BatchEntity(
                code = "BTH-101",
                processingTypeId = typeId,
                picId = picId,
                status = BatchStatus.DIOLAH,
                startedAt = 1_700_000_000_000L,
                resultState = ResultState.BELUM_DICATAT
            )
        )

        // Ditolak jika masih DIOLAH
        val activeAttempt = repository.saveResult(activeBatchId, 15.0, 67500L)
        assertTrue(activeAttempt is ProcessBatchResult.AlreadyProcessed)
        assertNull(db.batchDao().getById(activeBatchId)?.resultRecordedAt)

        // Berhasil jika SELESAI + BELUM_DICATAT
        val finishedBatchId = db.batchDao().insert(
            BatchEntity(
                code = "BTH-102",
                processingTypeId = typeId,
                picId = picId,
                status = BatchStatus.SELESAI,
                startedAt = 1_700_000_000_000L,
                finishedAt = 1_700_000_100_000L,
                resultState = ResultState.BELUM_DICATAT
            )
        )
        val saveAttempt = repository.saveResult(finishedBatchId, 15.0, 67500L)
        assertTrue(saveAttempt is ProcessBatchResult.Success)

        val updated = db.batchDao().getById(finishedBatchId)!!
        assertEquals(ResultState.DICATAT, updated.resultState)
        assertEquals(15.0, updated.resultWeightKg!!, 0.0001)
        assertEquals(67500L, updated.resultValue)
        assertNotNull(updated.resultRecordedAt)

        // Ditolak jika sudah DICATAT
        val repeatAttempt = repository.saveResult(finishedBatchId, 20.0, 90000L)
        assertTrue(repeatAttempt is ProcessBatchResult.AlreadyProcessed)
    }

    @Test
    fun publish_succeedsOnlyFromDicatat_setsPublishedAt_andRejectsOtherStates() = runBlocking {
        val batchId = db.batchDao().insert(
            BatchEntity(
                code = "BTH-103",
                processingTypeId = typeId,
                picId = picId,
                status = BatchStatus.SELESAI,
                startedAt = 1_700_000_000_000L,
                finishedAt = 1_700_000_100_000L,
                resultState = ResultState.BELUM_DICATAT
            )
        )

        // Ditolak dari BELUM_DICATAT
        val beforeRecordAttempt = repository.publish(batchId)
        assertTrue(beforeRecordAttempt is ProcessBatchResult.AlreadyProcessed)
        assertNull(db.batchDao().getById(batchId)?.publishedAt)

        // Catat hasil dulu
        assertTrue(repository.saveResult(batchId, 18.0, 81000L) is ProcessBatchResult.Success)

        // Berhasil dari DICATAT
        val publishAttempt = repository.publish(batchId)
        assertTrue(publishAttempt is ProcessBatchResult.Success)

        val published = db.batchDao().getById(batchId)!!
        assertEquals(ResultState.DIPUBLIKASIKAN, published.resultState)
        assertNotNull(published.resultRecordedAt)
        assertNotNull(published.publishedAt)

        // Ditolak dari DIPUBLIKASIKAN
        val repeatPublishAttempt = repository.publish(batchId)
        assertTrue(repeatPublishAttempt is ProcessBatchResult.AlreadyProcessed)
    }
}
