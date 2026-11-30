package com.example.sipolahmobile.ui.feature.beranda

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.sipolahmobile.data.local.entity.AdminUserEntity
import com.example.sipolahmobile.data.repository.AuthRepository
import com.example.sipolahmobile.data.repository.DashboardRepository
import com.example.sipolahmobile.data.repository.DashboardStats
import com.example.sipolahmobile.data.repository.PendingCounts
import com.example.sipolahmobile.data.repository.SettingRepository
import com.example.sipolahmobile.domain.model.Period
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest

interface BerandaDataSource {
    fun getProfileFlow(): Flow<AdminUserEntity?>
    fun isOpenFlow(): Flow<Boolean>
    fun observeStats(period: Period): Flow<DashboardStats>
    fun observePending(): Flow<PendingCounts>
}

class RepositoryBerandaDataSource(
    private val authRepository: AuthRepository,
    private val settingRepository: SettingRepository,
    private val dashboardRepository: DashboardRepository
) : BerandaDataSource {
    override fun getProfileFlow(): Flow<AdminUserEntity?> = authRepository.getProfileFlow()
    override fun isOpenFlow(): Flow<Boolean> = settingRepository.isOpenFlow()
    override fun observeStats(period: Period): Flow<DashboardStats> =
        dashboardRepository.observeStats(period)
    override fun observePending(): Flow<PendingCounts> =
        dashboardRepository.observePending()
}

@OptIn(ExperimentalCoroutinesApi::class)
class BerandaViewModel(
    private val dataSource: BerandaDataSource,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    constructor(
        authRepository: AuthRepository,
        settingRepository: SettingRepository,
        dashboardRepository: DashboardRepository,
        savedStateHandle: SavedStateHandle
    ) : this(
        RepositoryBerandaDataSource(authRepository, settingRepository, dashboardRepository),
        savedStateHandle
    )

    companion object {
        private const val KEY_SELECTED_PERIOD = "key_selected_period"
    }

    val adminProfile: LiveData<AdminUserEntity?> = dataSource.getProfileFlow().asLiveData()

    val isOpen: LiveData<Boolean> = dataSource.isOpenFlow().asLiveData()

    private val _selectedPeriod = savedStateHandle.getLiveData(KEY_SELECTED_PERIOD, Period.HARI)
    val selectedPeriod: LiveData<Period> = _selectedPeriod

    private val periodFlow = savedStateHandle.getStateFlow(KEY_SELECTED_PERIOD, Period.HARI)
    private val refreshTrigger = MutableStateFlow(0)

    val stats: LiveData<DashboardStats?> = combine(periodFlow, refreshTrigger) { period, _ ->
        period
    }.flatMapLatest { period ->
        dataSource.observeStats(period)
    }.asLiveData()

    val pending: LiveData<PendingCounts?> = dataSource.observePending().asLiveData()

    // Keadaan simulasi luring hanya disimpan di memori (tidak persisten)
    private val _offlineSimulated = MutableLiveData(false)
    val offlineSimulated: LiveData<Boolean> = _offlineSimulated

    fun selectPeriod(period: Period) {
        if (savedStateHandle.get<Period>(KEY_SELECTED_PERIOD) != period) {
            savedStateHandle[KEY_SELECTED_PERIOD] = period
        }
    }

    fun setOfflineSimulated(enabled: Boolean) {
        if (_offlineSimulated.value != enabled) {
            _offlineSimulated.value = enabled
        }
    }

    fun onResume() {
        refreshTrigger.value += 1
    }
}
