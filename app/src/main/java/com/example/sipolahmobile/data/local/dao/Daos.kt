package com.example.sipolahmobile.data.local.dao

import androidx.room.*
import com.example.sipolahmobile.data.local.entity.*
import com.example.sipolahmobile.data.local.model.BatchListItem
import com.example.sipolahmobile.data.local.model.StockItem
import com.example.sipolahmobile.domain.model.BatchStatus
import com.example.sipolahmobile.domain.model.DepositStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface AdminUserDao {
    @Query("SELECT * FROM admin_user WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun getByUsername(username: String): AdminUserEntity?

    @Query("SELECT * FROM admin_user LIMIT 1")
    fun getProfileFlow(): Flow<AdminUserEntity?>

    @Query("SELECT * FROM admin_user LIMIT 1")
    suspend fun getProfile(): AdminUserEntity?

    @Query("UPDATE admin_user SET password_hash = :hash, password_salt = :salt WHERE id = :id")
    suspend fun updatePassword(id: Long, hash: String, salt: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(admin: AdminUserEntity)

    @Query("DELETE FROM admin_user")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceProfile(admin: AdminUserEntity) {
        deleteAll()
        insert(admin)
    }
}

@Dao
interface AppSettingDao {
    @Query("SELECT value FROM app_setting WHERE `key` = :key LIMIT 1")
    fun observeValue(key: String): Flow<String?>

    @Query("SELECT value FROM app_setting WHERE `key` = :key LIMIT 1")
    suspend fun getValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setValue(setting: AppSettingEntity)
}

@Dao
interface WasteTypeDao {
    @Query("SELECT * FROM waste_type WHERE is_active = 1 ORDER BY id ASC")
    fun getActiveFlow(): Flow<List<WasteTypeEntity>>

    @Query("SELECT * FROM waste_type WHERE is_active = 1 ORDER BY id ASC")
    suspend fun getActiveList(): List<WasteTypeEntity>

    @Query("SELECT COUNT(*) FROM waste_type WHERE is_active = 1")
    fun countActiveFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(wasteType: WasteTypeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(wasteType: WasteTypeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<WasteTypeEntity>)

    @Query("UPDATE waste_type SET is_active = 0 WHERE id NOT IN (:activeIds)")
    suspend fun deactivateMissing(activeIds: List<Long>)

    @Query("UPDATE waste_type SET is_active = 0")
    suspend fun deactivateAll()

    @Query("UPDATE waste_type SET tariff_per_unit = :tariff WHERE id = :id")
    suspend fun updateTariff(id: Long, tariff: Long)

    @Query("SELECT * FROM waste_type WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getByName(name: String): WasteTypeEntity?

    @Query("SELECT * FROM waste_type WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WasteTypeEntity?
}

@Dao
interface ProcessingTypeDao {
    @Query("SELECT * FROM processing_type ORDER BY id ASC")
    fun getAllFlow(): Flow<List<ProcessingTypeEntity>>

    @Query("SELECT COUNT(*) FROM processing_type")
    fun countFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(processingType: ProcessingTypeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(processingType: ProcessingTypeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ProcessingTypeEntity>)

    @Query("SELECT * FROM processing_type WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ProcessingTypeEntity?

    @Query("UPDATE processing_type SET value_per_unit = :valuePerUnit, unit = :unit, description = :desc WHERE id = :id")
    suspend fun update(id: Long, valuePerUnit: Long, unit: String, desc: String)

    @Query("SELECT * FROM processing_type WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getByName(name: String): ProcessingTypeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompositions(compositions: List<ProcessingCompositionEntity>)

    @Query("DELETE FROM processing_composition WHERE processing_type_id = :typeId")
    suspend fun deleteCompositions(typeId: Long)

    @Query("SELECT waste_type_id FROM processing_composition WHERE processing_type_id = :typeId")
    suspend fun getCompositionWasteTypeIds(typeId: Long): List<Long>

    @Query("DELETE FROM processing_composition WHERE processing_type_id NOT IN (:activeIds)")
    suspend fun deleteMissingCompositions(activeIds: List<Long>)

    @Query("DELETE FROM processing_composition")
    suspend fun deleteAllCompositions()

    @Query("DELETE FROM processing_type WHERE id NOT IN (:activeIds)")
    suspend fun deleteMissing(activeIds: List<Long>)

    @Query("DELETE FROM processing_type")
    suspend fun deleteAll()
}

@Dao
interface PicDao {
    @Query("SELECT * FROM pic ORDER BY id ASC")
    fun getAllFlow(): Flow<List<PicEntity>>

    @Query("SELECT * FROM pic ORDER BY id ASC")
    suspend fun getAllList(): List<PicEntity>

    @Query("SELECT COUNT(*) FROM pic")
    fun countFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(pic: PicEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pic: PicEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PicEntity>)

    @Query("SELECT * FROM pic WHERE whatsapp = :whatsapp LIMIT 1")
    suspend fun getByWhatsapp(whatsapp: String): PicEntity?

    @Query("DELETE FROM pic WHERE id NOT IN (:activeIds)")
    suspend fun deleteMissing(activeIds: List<Long>)

    @Query("DELETE FROM pic")
    suspend fun deleteAll()
}

@Dao
interface ResidentDao {
    @Query("SELECT * FROM resident WHERE whatsapp = :whatsapp LIMIT 1")
    suspend fun getByWhatsapp(whatsapp: String): ResidentEntity?

    @Query("SELECT * FROM resident WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' ORDER BY name ASC LIMIT :limit")
    suspend fun searchByName(query: String, limit: Int = 5): List<ResidentEntity>

    @Query("SELECT * FROM resident ORDER BY name ASC")
    suspend fun getAll(): List<ResidentEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(resident: ResidentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(resident: ResidentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ResidentEntity>)

    @Query("DELETE FROM resident WHERE id NOT IN (:activeIds)")
    suspend fun deleteMissing(activeIds: List<Long>)

    @Query("DELETE FROM resident")
    suspend fun deleteAll()
}

data class DepositWithResident(
    @Embedded val deposit: DepositEntity,
    @Relation(
        parentColumn = "resident_id",
        entityColumn = "id"
    )
    val resident: ResidentEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "deposit_id"
    )
    val items: List<DepositItemEntity>
)

@Dao
interface DepositDao {
    @Query("""
        SELECT d.id AS id, d.code AS code, r.name AS residentName, d.status AS status,
               d.queued_at AS queuedAt, d.total_cost AS totalCost,
               COALESCE((SELECT SUM(i.weight_kg) FROM deposit_item i WHERE i.deposit_id = d.id), 0.0) AS totalWeightKg
        FROM deposit d JOIN resident r ON r.id = d.resident_id
        WHERE (:status IS NULL OR d.status = :status)
        ORDER BY d.queued_at DESC, d.id DESC
        LIMIT :limit
    """)
    fun getDepositListItemsFlow(status: DepositStatus?, limit: Int): Flow<List<com.example.sipolahmobile.data.local.model.DepositListItem>>

    @Query("SELECT status AS status, COUNT(*) AS total FROM deposit GROUP BY status")
    fun observeStatusCounts(): Flow<List<com.example.sipolahmobile.data.local.model.StatusCount>>

    @Transaction
    @Query("SELECT * FROM deposit WHERE (:status IS NULL OR status = :status) ORDER BY queued_at DESC, id DESC LIMIT :limit")
    fun getDepositsPagedFlow(status: DepositStatus?, limit: Int): Flow<List<DepositWithResident>>

    @Query("SELECT COUNT(*) FROM deposit WHERE status = :status")
    fun countByStatusFlow(status: DepositStatus): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(deposit: DepositEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertItems(items: List<DepositItemEntity>)

    @Query("UPDATE deposit SET status = :status, paid_at = :paidAt WHERE id = :id")
    suspend fun updateStatusPaid(id: Long, status: DepositStatus, paidAt: Long): Int

    @Query("DELETE FROM deposit WHERE id = :id AND status = 'MENUNGGU_PILAH'")
    suspend fun deleteWaitingDeposit(id: Long): Int

    @Query("""
        SELECT d.id AS id, d.code AS code, r.name AS residentName, r.whatsapp AS whatsapp,
               d.status AS status, d.queued_at AS queuedAt, d.paid_at AS paidAt, d.total_cost AS totalCost
        FROM deposit d JOIN resident r ON r.id = d.resident_id
        WHERE d.id = :id LIMIT 1
    """)
    suspend fun getHeader(id: Long): com.example.sipolahmobile.data.local.model.DepositHeader?

    @Query("SELECT * FROM deposit WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DepositEntity?

    @Query("SELECT code FROM deposit ORDER BY id DESC LIMIT 1")
    suspend fun getLastCode(): String?

    @Query("UPDATE deposit SET status = :newStatus, sorted_at = :sortedAt, total_cost = :totalCost WHERE id = :id AND status = :expectedStatus")
    suspend fun updateFinishSorting(
        id: Long,
        newStatus: DepositStatus,
        sortedAt: Long,
        totalCost: Long,
        expectedStatus: DepositStatus = DepositStatus.MENUNGGU_PILAH
    ): Int

    @Query("""
        SELECT i.id AS id, w.name AS wasteTypeName, i.weight_kg AS weightKg,
               i.tariff_snapshot AS tariffSnapshot, i.line_value AS lineValue
        FROM deposit_item i JOIN waste_type w ON w.id = i.waste_type_id
        WHERE i.deposit_id = :depositId
        ORDER BY i.id ASC
    """)
    suspend fun getLines(depositId: Long): List<com.example.sipolahmobile.data.local.model.DepositLine>
}

@Dao
interface StockDao {
    @Insert
    suspend fun insertAdjustments(adjustments: List<StockAdjustmentEntity>)
}

@Dao
interface BatchDao {
    @Insert
    suspend fun insert(batch: BatchEntity): Long

    @Insert
    suspend fun insertMaterials(materials: List<BatchMaterialEntity>)

    @Query("""
        SELECT w.id AS wasteTypeId, w.name AS name,
          COALESCE((SELECT SUM(i.weight_kg) FROM deposit_item i
                    JOIN deposit d ON d.id = i.deposit_id
                    WHERE i.waste_type_id = w.id
                      AND d.status IN ('MENUNGGU_BAYAR','SELESAI')), 0.0)
        + COALESCE((SELECT SUM(a.delta_kg) FROM stock_adjustment a
                    WHERE a.waste_type_id = w.id), 0.0)
        - COALESCE((SELECT SUM(m.weight_kg) FROM batch_material m
                    WHERE m.waste_type_id = w.id), 0.0) AS stockKg
        FROM waste_type w WHERE w.is_active = 1 ORDER BY w.id ASC
    """)
    fun getStockItemsFlow(): Flow<List<StockItem>>

    @Query("""
        SELECT w.id AS wasteTypeId, w.name AS name,
          COALESCE((SELECT SUM(i.weight_kg) FROM deposit_item i
                    JOIN deposit d ON d.id = i.deposit_id
                    WHERE i.waste_type_id = w.id
                      AND d.status IN ('MENUNGGU_BAYAR','SELESAI')), 0.0)
        + COALESCE((SELECT SUM(a.delta_kg) FROM stock_adjustment a
                    WHERE a.waste_type_id = w.id), 0.0)
        - COALESCE((SELECT SUM(m.weight_kg) FROM batch_material m
                    WHERE m.waste_type_id = w.id), 0.0) AS stockKg
        FROM waste_type w WHERE w.is_active = 1 ORDER BY w.id ASC
    """)
    suspend fun getStockItems(): List<StockItem>

    @Query("""
        SELECT b.id AS id, b.code AS code, pt.name AS typeName, p.name AS picName,
               b.status AS status, b.started_at AS startedAt, b.finished_at AS finishedAt,
               b.result_state AS resultState, b.result_weight_kg AS resultWeightKg,
               b.result_value AS resultValue,
               COALESCE((SELECT SUM(m.weight_kg) FROM batch_material m
                         WHERE m.batch_id = b.id), 0.0) AS totalMaterialKg
        FROM batch b
        JOIN processing_type pt ON pt.id = b.processing_type_id
        JOIN pic p ON p.id = b.pic_id
        WHERE b.status = :status
        ORDER BY COALESCE(b.finished_at, b.started_at) DESC, b.id DESC
    """)
    fun getBatchListItemsFlow(status: BatchStatus): Flow<List<BatchListItem>>

    @Query("""
        SELECT w.id, w.name, w.unit, w.tariff_per_unit, w.is_active, w.created_at
        FROM processing_composition c
        JOIN waste_type w ON w.id = c.waste_type_id
        WHERE c.processing_type_id = :typeId AND w.is_active = 1
        ORDER BY w.id ASC
    """)
    suspend fun getActiveWasteTypesForProcessingType(typeId: Long): List<WasteTypeEntity>

    @Query("SELECT * FROM batch WHERE id = :id")
    suspend fun getById(id: Long): BatchEntity?

    @Query("SELECT code FROM batch ORDER BY id DESC LIMIT 1")
    suspend fun getLastCode(): String?

    @Query("UPDATE batch SET status = 'SELESAI', finished_at = :finishedAt WHERE id = :id AND status = 'DIOLAH'")
    suspend fun updateMarkFinished(id: Long, finishedAt: Long): Int

    @Query("UPDATE batch SET result_weight_kg = :weightKg, result_value = :valueRp, result_recorded_at = :recordedAt, result_state = 'DICATAT' WHERE id = :id AND status = 'SELESAI' AND result_state = 'BELUM_DICATAT'")
    suspend fun updateSaveResult(id: Long, weightKg: Double, valueRp: Long, recordedAt: Long): Int

    @Query("UPDATE batch SET result_state = 'DIPUBLIKASIKAN', published_at = :publishedAt WHERE id = :id AND result_state = 'DICATAT'")
    suspend fun updatePublish(id: Long, publishedAt: Long): Int
}
