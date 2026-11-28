package com.example.sipolahmobile.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.sipolahmobile.domain.model.BatchStatus
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.domain.model.ResultState

@Entity(
    tableName = "admin_user",
    indices = [Index(value = ["username"], unique = true)]
)
data class AdminUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String,
    @ColumnInfo(name = "password_salt") val passwordSalt: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "role_label") val roleLabel: String,
    val email: String
)

@Entity(tableName = "app_setting")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Entity(
    tableName = "resident",
    indices = [Index(value = ["whatsapp"], unique = true)]
)
data class ResidentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val whatsapp: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
)

@Entity(
    tableName = "waste_type",
    indices = [Index(value = ["name"], unique = true)]
)
data class WasteTypeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val unit: String,
    @ColumnInfo(name = "tariff_per_unit") val tariffPerUnit: Long,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: Long
)

@Entity(
    tableName = "deposit",
    indices = [Index(value = ["code"], unique = true), Index(value = ["resident_id"])],
    foreignKeys = [
        ForeignKey(
            entity = ResidentEntity::class,
            parentColumns = ["id"],
            childColumns = ["resident_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class DepositEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    @ColumnInfo(name = "resident_id") val residentId: Long,
    val status: DepositStatus,
    @ColumnInfo(name = "queued_at") val queuedAt: Long,
    @ColumnInfo(name = "sorted_at") val sortedAt: Long? = null,
    @ColumnInfo(name = "paid_at") val paidAt: Long? = null,
    @ColumnInfo(name = "total_cost") val totalCost: Long = 0
)

@Entity(
    tableName = "deposit_item",
    indices = [
        Index(value = ["deposit_id", "waste_type_id"], unique = true),
        Index(value = ["waste_type_id"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = DepositEntity::class,
            parentColumns = ["id"],
            childColumns = ["deposit_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WasteTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["waste_type_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class DepositItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "deposit_id") val depositId: Long,
    @ColumnInfo(name = "waste_type_id") val wasteTypeId: Long,
    @ColumnInfo(name = "weight_kg") val weightKg: Double,
    @ColumnInfo(name = "tariff_snapshot") val tariffSnapshot: Long,
    @ColumnInfo(name = "line_value") val lineValue: Long
)

@Entity(
    tableName = "stock_adjustment",
    indices = [Index(value = ["waste_type_id"])],
    foreignKeys = [
        ForeignKey(
            entity = WasteTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["waste_type_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class StockAdjustmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "waste_type_id") val wasteTypeId: Long,
    @ColumnInfo(name = "delta_kg") val deltaKg: Double,
    val note: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
)

@Entity(
    tableName = "processing_type",
    indices = [Index(value = ["name"], unique = true)]
)
data class ProcessingTypeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val unit: String,
    @ColumnInfo(name = "value_per_unit") val valuePerUnit: Long,
    val description: String
)

@Entity(
    tableName = "processing_composition",
    primaryKeys = ["processing_type_id", "waste_type_id"],
    indices = [Index(value = ["waste_type_id"])],
    foreignKeys = [
        ForeignKey(
            entity = ProcessingTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["processing_type_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WasteTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["waste_type_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class ProcessingCompositionEntity(
    @ColumnInfo(name = "processing_type_id") val processingTypeId: Long,
    @ColumnInfo(name = "waste_type_id") val wasteTypeId: Long
)

@Entity(
    tableName = "pic",
    indices = [Index(value = ["whatsapp"], unique = true)]
)
data class PicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val whatsapp: String
)

@Entity(
    tableName = "batch",
    indices = [
        Index(value = ["code"], unique = true),
        Index(value = ["processing_type_id"]),
        Index(value = ["pic_id"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = ProcessingTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["processing_type_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = PicEntity::class,
            parentColumns = ["id"],
            childColumns = ["pic_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class BatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    @ColumnInfo(name = "processing_type_id") val processingTypeId: Long,
    @ColumnInfo(name = "pic_id") val picId: Long,
    val status: BatchStatus,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "finished_at") val finishedAt: Long? = null,
    @ColumnInfo(name = "result_state") val resultState: ResultState = ResultState.BELUM_DICATAT,
    @ColumnInfo(name = "result_weight_kg") val resultWeightKg: Double? = null,
    @ColumnInfo(name = "result_value") val resultValue: Long? = null,
    @ColumnInfo(name = "result_recorded_at") val resultRecordedAt: Long? = null,
    @ColumnInfo(name = "published_at") val publishedAt: Long? = null
)

@Entity(
    tableName = "batch_material",
    indices = [Index(value = ["batch_id"]), Index(value = ["waste_type_id"])],
    foreignKeys = [
        ForeignKey(
            entity = BatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["batch_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WasteTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["waste_type_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class BatchMaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "batch_id") val batchId: Long,
    @ColumnInfo(name = "waste_type_id") val wasteTypeId: Long,
    @ColumnInfo(name = "weight_kg") val weightKg: Double
)
