package com.example.sipolahmobile.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DashboardDao {

    @Query("""
        SELECT COALESCE(SUM(i.weight_kg), 0.0)
        FROM deposit_item i
        JOIN deposit d ON d.id = i.deposit_id
        WHERE d.sorted_at IS NOT NULL AND d.sorted_at >= :start
    """)
    fun observeCollectedKg(start: Long): Flow<Double>

    @Query("""
        SELECT COALESCE(SUM(total_cost), 0)
        FROM deposit
        WHERE sorted_at IS NOT NULL AND sorted_at >= :start
    """)
    fun observeValueRp(start: Long): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(result_weight_kg), 0.0)
        FROM batch
        WHERE result_recorded_at IS NOT NULL AND result_recorded_at >= :start
    """)
    fun observeResultKg(start: Long): Flow<Double>

    @Query("SELECT COUNT(*) FROM batch WHERE status = 'DIOLAH'")
    fun observeActiveBatches(): Flow<Int>

    @Query("SELECT COUNT(*) FROM deposit WHERE status = 'MENUNGGU_PILAH'")
    fun observePendingSort(): Flow<Int>

    @Query("SELECT COUNT(*) FROM deposit WHERE status = 'MENUNGGU_BAYAR'")
    fun observePendingPay(): Flow<Int>

    @Query("SELECT COUNT(*) FROM batch WHERE status = 'SELESAI' AND result_state = 'BELUM_DICATAT'")
    fun observePendingRecord(): Flow<Int>
}
