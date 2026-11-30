package com.example.sipolahmobile.data.repository

import androidx.room.withTransaction
import com.example.sipolahmobile.data.local.SipOlahDatabase
import com.example.sipolahmobile.data.local.dao.BatchDao
import com.example.sipolahmobile.data.local.dao.PicDao
import com.example.sipolahmobile.data.local.dao.ProcessingTypeDao
import com.example.sipolahmobile.data.local.dao.WasteTypeDao
import com.example.sipolahmobile.data.local.entity.BatchEntity
import com.example.sipolahmobile.data.local.entity.BatchMaterialEntity
import com.example.sipolahmobile.data.local.entity.PicEntity
import com.example.sipolahmobile.data.local.entity.ProcessingTypeEntity
import com.example.sipolahmobile.data.local.model.BatchListItem
import com.example.sipolahmobile.data.local.model.IngredientOption
import com.example.sipolahmobile.data.local.model.StockItem
import com.example.sipolahmobile.domain.model.BatchStatus
import com.example.sipolahmobile.domain.model.ResultState
import com.example.sipolahmobile.util.StockMath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

sealed class CreateBatchResult {
    data class Success(val code: String) : CreateBatchResult()
    data class StockExceeded(val exceededWasteTypeNames: List<String>) : CreateBatchResult()
    data class Error(val message: String) : CreateBatchResult()
}

sealed class ProcessBatchResult {
    object Success : ProcessBatchResult()
    object AlreadyProcessed : ProcessBatchResult()
    data class Error(val message: String) : ProcessBatchResult()
}

class ProcessingRepository(
    private val database: SipOlahDatabase,
    private val batchDao: BatchDao,
    private val wasteTypeDao: WasteTypeDao,
    private val processingTypeDao: ProcessingTypeDao,
    private val picDao: PicDao
) {

    fun getStockFlow(): Flow<List<StockItem>> {
        return batchDao.getStockItemsFlow().map { list ->
            list.map { item ->
                item.copy(stockKg = maxOf(0.0, item.stockKg))
            }
        }
    }

    fun getProcessingTypesFlow(): Flow<List<ProcessingTypeEntity>> = processingTypeDao.getAllFlow()

    fun getPicsFlow(): Flow<List<PicEntity>> = picDao.getAllFlow()

    fun getBatchListFlow(status: BatchStatus): Flow<List<BatchListItem>> {
        return batchDao.getBatchListItemsFlow(status)
    }

    suspend fun getIngredientOptions(typeId: Long): List<IngredientOption> = withContext(Dispatchers.IO) {
        val activeWasteTypes = batchDao.getActiveWasteTypesForProcessingType(typeId)
        val currentStockList = batchDao.getStockItems().associateBy { it.wasteTypeId }

        activeWasteTypes.map { wasteType ->
            val stockKg = currentStockList[wasteType.id]?.stockKg ?: 0.0
            IngredientOption(
                wasteTypeId = wasteType.id,
                name = wasteType.name,
                stockKg = maxOf(0.0, stockKg)
            )
        }
    }

    suspend fun createBatch(
        typeId: Long,
        picId: Long,
        materials: Map<Long, Double>
    ): CreateBatchResult = withContext(Dispatchers.IO) {
        database.withTransaction {
            val currentStocks = batchDao.getStockItems().associateBy { it.wasteTypeId }
            val exceededNames = mutableListOf<String>()

            for ((wasteTypeId, weight) in materials) {
                if (weight > 0.0) {
                    val stockItem = currentStocks[wasteTypeId]
                    val currentStock = stockItem?.stockKg ?: 0.0
                    if (StockMath.exceeds(weight, currentStock)) {
                        val name = stockItem?.name ?: "Bahan #$wasteTypeId"
                        exceededNames.add(name)
                    }
                }
            }

            if (exceededNames.isNotEmpty()) {
                return@withTransaction CreateBatchResult.StockExceeded(exceededNames)
            }

            val lastCode = batchDao.getLastCode()
            val nextNum = if (lastCode != null && lastCode.startsWith("BTH-")) {
                val numPart = lastCode.substring(4).toIntOrNull() ?: 8
                numPart + 1
            } else {
                9
            }
            val code = "BTH-%03d".format(nextNum)

            val batchEntity = BatchEntity(
                code = code,
                processingTypeId = typeId,
                picId = picId,
                status = BatchStatus.DIOLAH,
                startedAt = System.currentTimeMillis(),
                resultState = ResultState.BELUM_DICATAT
            )
            val batchId = batchDao.insert(batchEntity)

            val materialsToInsert = materials.filter { it.value > 0.0 }.map { (wasteTypeId, weight) ->
                BatchMaterialEntity(
                    batchId = batchId,
                    wasteTypeId = wasteTypeId,
                    weightKg = weight
                )
            }
            batchDao.insertMaterials(materialsToInsert)

            CreateBatchResult.Success(code)
        }
    }

    suspend fun markFinished(id: Long): ProcessBatchResult = withContext(Dispatchers.IO) {
        val rows = batchDao.updateMarkFinished(id, System.currentTimeMillis())
        if (rows > 0) {
            ProcessBatchResult.Success
        } else {
            ProcessBatchResult.AlreadyProcessed
        }
    }

    suspend fun saveResult(id: Long, weightKg: Double, valueRp: Long): ProcessBatchResult = withContext(Dispatchers.IO) {
        val rows = batchDao.updateSaveResult(id, weightKg, valueRp, System.currentTimeMillis())
        if (rows > 0) {
            ProcessBatchResult.Success
        } else {
            ProcessBatchResult.AlreadyProcessed
        }
    }

    suspend fun publish(id: Long): ProcessBatchResult = withContext(Dispatchers.IO) {
        val rows = batchDao.updatePublish(id, System.currentTimeMillis())
        if (rows > 0) {
            ProcessBatchResult.Success
        } else {
            ProcessBatchResult.AlreadyProcessed
        }
    }
}
