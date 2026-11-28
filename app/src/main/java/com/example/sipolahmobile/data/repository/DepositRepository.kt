package com.example.sipolahmobile.data.repository

import androidx.room.withTransaction
import com.example.sipolahmobile.data.local.SipOlahDatabase
import com.example.sipolahmobile.data.local.dao.DepositDao
import com.example.sipolahmobile.data.local.dao.ResidentDao
import com.example.sipolahmobile.data.local.dao.WasteTypeDao
import com.example.sipolahmobile.data.local.entity.DepositEntity
import com.example.sipolahmobile.data.local.entity.DepositItemEntity
import com.example.sipolahmobile.data.local.entity.ResidentEntity
import com.example.sipolahmobile.data.local.entity.WasteTypeEntity
import com.example.sipolahmobile.data.local.model.DepositHeader
import com.example.sipolahmobile.data.local.model.DepositLine
import com.example.sipolahmobile.data.local.model.DepositListItem
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.util.MoneyCalculator
import com.example.sipolahmobile.util.WhatsappValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class PilahLineInput(
    val wasteTypeId: Long,
    val weightKg: Double
)

sealed class SortingResult {
    data class Success(val code: String, val totalCost: Long) : SortingResult()
    object NotFound : SortingResult()
    object AlreadyProcessed : SortingResult()
    data class Error(val message: String) : SortingResult()
}

sealed class QueueResult {
    data class Success(val depositId: Long, val code: String, val residentName: String) : QueueResult()
    data class Conflict(val registeredName: String) : QueueResult()
    object InvalidInput : QueueResult()
}

class DepositRepository(
    val database: SipOlahDatabase,
    val depositDao: DepositDao,
    val residentDao: ResidentDao,
    val wasteTypeDao: WasteTypeDao
) {
    fun getDepositListFlow(status: DepositStatus?, limit: Int): Flow<List<DepositListItem>> {
        return depositDao.getDepositListItemsFlow(status, limit)
    }

    fun getBadgeCountsFlow(): Flow<Map<DepositStatus, Int>> {
        return depositDao.observeStatusCounts().map { list ->
            val map = mutableMapOf(
                DepositStatus.MENUNGGU_PILAH to 0,
                DepositStatus.MENUNGGU_BAYAR to 0,
                DepositStatus.SELESAI to 0
            )
            for (item in list) {
                map[item.status] = item.total
            }
            map
        }
    }

    fun getActiveWasteTypesFlow(): Flow<List<WasteTypeEntity>> {
        return wasteTypeDao.getActiveFlow()
    }

    suspend fun searchResidents(query: String, limit: Int = 5): List<ResidentEntity> = withContext(Dispatchers.IO) {
        val safeQuery = query.replace("%", "\\%").replace("_", "\\_")
        residentDao.searchByName(safeQuery, limit)
    }

    suspend fun findResidentByWhatsapp(raw: String): ResidentEntity? = withContext(Dispatchers.IO) {
        val normalized = WhatsappValidator.normalize(raw)
        residentDao.getByWhatsapp(normalized)
    }

    suspend fun getDepositHeader(id: Long): DepositHeader? = withContext(Dispatchers.IO) {
        depositDao.getHeader(id)
    }

    suspend fun getDepositDetail(id: Long): Pair<DepositHeader, List<DepositLine>>? = withContext(Dispatchers.IO) {
        val header = depositDao.getHeader(id) ?: return@withContext null
        val lines = depositDao.getLines(id)
        Pair(header, lines)
    }

    suspend fun markPaid(id: Long): Boolean = withContext(Dispatchers.IO) {
        val rows = depositDao.updateStatusPaid(id, DepositStatus.SELESAI, System.currentTimeMillis())
        rows > 0
    }

    suspend fun cancelWaitingDeposit(id: Long): Boolean = withContext(Dispatchers.IO) {
        val rows = depositDao.deleteWaitingDeposit(id)
        rows > 0
    }

    suspend fun createQueue(name: String, whatsappRaw: String): QueueResult = withContext(Dispatchers.IO) {
        val trimmedName = name.trim().replace("\\s+".toRegex(), " ")
        if (trimmedName.isEmpty() || !WhatsappValidator.isValid(whatsappRaw)) {
            return@withContext QueueResult.InvalidInput
        }
        val normalizedWa = WhatsappValidator.normalize(whatsappRaw)

        database.withTransaction {
            val existing = residentDao.getByWhatsapp(normalizedWa)
            val residentId = if (existing != null) {
                if (!existing.name.trim().equals(trimmedName, ignoreCase = true)) {
                    return@withTransaction QueueResult.Conflict(existing.name)
                }
                existing.id
            } else {
                val newResident = ResidentEntity(
                    name = trimmedName,
                    whatsapp = normalizedWa,
                    createdAt = System.currentTimeMillis()
                )
                residentDao.insert(newResident)
            }

            // Kode berurutan: SPL-24017 dst
            val lastCode = depositDao.getLastCode()
            val nextNum = if (lastCode != null && lastCode.startsWith("SPL-")) {
                val numPart = lastCode.substring(4).toIntOrNull() ?: 24000
                numPart + 1
            } else {
                24017
            }
            val code = "SPL-$nextNum"
            val deposit = DepositEntity(
                code = code,
                residentId = residentId,
                status = DepositStatus.MENUNGGU_PILAH,
                queuedAt = System.currentTimeMillis(),
                totalCost = 0L
            )
            val depositId = depositDao.insert(deposit)
            QueueResult.Success(depositId, code, trimmedName)
        }
    }

    suspend fun finishSorting(depositId: Long, lines: List<PilahLineInput>): SortingResult = withContext(Dispatchers.IO) {
        database.withTransaction {
            val header = depositDao.getHeader(depositId) ?: return@withTransaction SortingResult.NotFound
            if (header.status != DepositStatus.MENUNGGU_PILAH) {
                return@withTransaction SortingResult.AlreadyProcessed
            }

            if (lines.isEmpty()) {
                return@withTransaction SortingResult.Error("Rincian sampah tidak boleh kosong")
            }

            // Validasi keunikan jenis sampah
            val uniqueWasteTypeCount = lines.map { it.wasteTypeId }.distinct().size
            if (uniqueWasteTypeCount != lines.size) {
                return@withTransaction SortingResult.Error("Jenis sampah pada setiap baris harus berbeda")
            }

            // Validasi berat
            if (lines.any { it.weightKg <= 0.0 || it.weightKg > 99999.0 }) {
                return@withTransaction SortingResult.Error("Berat pada setiap baris harus valid")
            }

            var totalCost = 0L
            val itemsToInsert = mutableListOf<DepositItemEntity>()

            for (line in lines) {
                val wasteType = wasteTypeDao.getById(line.wasteTypeId)
                    ?: return@withTransaction SortingResult.Error("Jenis sampah tidak ditemukan")
                val tariffSnapshot = wasteType.tariffPerUnit
                val lineValue = MoneyCalculator.lineValue(line.weightKg, tariffSnapshot)
                totalCost += lineValue

                itemsToInsert.add(
                    DepositItemEntity(
                        depositId = depositId,
                        wasteTypeId = line.wasteTypeId,
                        weightKg = line.weightKg,
                        tariffSnapshot = tariffSnapshot,
                        lineValue = lineValue
                    )
                )
            }

            // Simpan rincian baris deposit
            depositDao.insertItems(itemsToInsert)

            // Update status deposit jadi MENUNGGU_BAYAR
            val updatedRows = depositDao.updateFinishSorting(
                id = depositId,
                newStatus = DepositStatus.MENUNGGU_BAYAR,
                sortedAt = System.currentTimeMillis(),
                totalCost = totalCost,
                expectedStatus = DepositStatus.MENUNGGU_PILAH
            )

            if (updatedRows != 1) {
                // Transaksi dibatalkan
                throw IllegalStateException("Status deposit sudah berubah saat proses simpan")
            }

            SortingResult.Success(header.code, totalCost)
        }
    }
}
