package com.example.sipolahmobile.ui.feature.beranda

import androidx.lifecycle.LiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.sipolahmobile.data.local.entity.AdminUserEntity
import com.example.sipolahmobile.data.repository.AuthRepository
import com.example.sipolahmobile.data.repository.SettingRepository
import com.example.sipolahmobile.domain.model.Period
import kotlinx.coroutines.flow.Flow

interface BerandaDataSource {
    fun getProfileFlow(): Flow<AdminUserEntity?>
    fun isOpenFlow(): Flow<Boolean>
}

class RepositoryBerandaDataSource(
    private val authRepository: AuthRepository,
    private val settingRepository: SettingRepository
) : BerandaDataSource {
    override fun getProfileFlow(): Flow<AdminUserEntity?> = authRepository.getProfileFlow()
    override fun isOpenFlow(): Flow<Boolean> = settingRepository.isOpenFlow()
}

class BerandaViewModel(
    dataSource: BerandaDataSource,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    constructor(
        authRepository: AuthRepository,
        settingRepository: SettingRepository,
        savedStateHandle: SavedStateHandle
    ) : this(RepositoryBerandaDataSource(authRepository, settingRepository), savedStateHandle)

    companion object {
        private const val KEY_SELECTED_PERIOD = "key_selected_period"
    }

    val adminProfile: LiveData<AdminUserEntity?> = dataSource.getProfileFlow().asLiveData()

    val isOpen: LiveData<Boolean> = dataSource.isOpenFlow().asLiveData()

    private val _selectedPeriod = savedStateHandle.getLiveData(KEY_SELECTED_PERIOD, Period.HARI)
    val selectedPeriod: LiveData<Period> = _selectedPeriod

    fun selectPeriod(period: Period) {
        if (savedStateHandle.get<Period>(KEY_SELECTED_PERIOD) != period) {
            savedStateHandle[KEY_SELECTED_PERIOD] = period
        }
    }
}
