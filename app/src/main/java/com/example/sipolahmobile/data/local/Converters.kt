package com.example.sipolahmobile.data.local

import androidx.room.TypeConverter
import com.example.sipolahmobile.domain.model.BatchStatus
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.domain.model.ResultState

class Converters {
    @TypeConverter
    fun fromDepositStatus(value: DepositStatus?): String? = value?.name

    @TypeConverter
    fun toDepositStatus(value: String?): DepositStatus? =
        value?.let { DepositStatus.valueOf(it) }

    @TypeConverter
    fun fromBatchStatus(value: BatchStatus?): String? = value?.name

    @TypeConverter
    fun toBatchStatus(value: String?): BatchStatus? =
        value?.let { BatchStatus.valueOf(it) }

    @TypeConverter
    fun fromResultState(value: ResultState?): String? = value?.name

    @TypeConverter
    fun toResultState(value: String?): ResultState? =
        value?.let { ResultState.valueOf(it) }
}
