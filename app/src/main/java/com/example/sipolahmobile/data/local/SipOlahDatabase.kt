package com.example.sipolahmobile.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.sipolahmobile.data.local.dao.*
import com.example.sipolahmobile.data.local.entity.*

@Database(
    entities = [
        AdminUserEntity::class,
        AppSettingEntity::class,
        ResidentEntity::class,
        WasteTypeEntity::class,
        DepositEntity::class,
        DepositItemEntity::class,
        StockAdjustmentEntity::class,
        ProcessingTypeEntity::class,
        ProcessingCompositionEntity::class,
        PicEntity::class,
        BatchEntity::class,
        BatchMaterialEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class SipOlahDatabase : RoomDatabase() {

    abstract fun adminUserDao(): AdminUserDao
    abstract fun appSettingDao(): AppSettingDao
    abstract fun wasteTypeDao(): WasteTypeDao
    abstract fun processingTypeDao(): ProcessingTypeDao
    abstract fun picDao(): PicDao
    abstract fun residentDao(): ResidentDao
    abstract fun depositDao(): DepositDao
    abstract fun stockDao(): StockDao
    abstract fun batchDao(): BatchDao
    abstract fun dashboardDao(): DashboardDao

    companion object {
        @Volatile
        private var INSTANCE: SipOlahDatabase? = null

        fun getInstance(context: Context): SipOlahDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SipOlahDatabase::class.java,
                    "sipolah.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
