package com.example.sipolahmobile.ui.feature.kumpul

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipolahmobile.data.local.model.DepositListItem
import com.example.sipolahmobile.data.repository.DepositRepository
import com.example.sipolahmobile.domain.model.DepositStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class KumpulViewModel(
    private val depositRepository: DepositRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Tab terpilih (disimpan di SavedStateHandle agar selamat dari rotasi)
    val selectedStatus = savedStateHandle.getStateFlow(KEY_SELECTED_STATUS, DepositStatus.MENUNGGU_PILAH.name)

    private val _limit = MutableStateFlow(10) // pagination limit

    // Return current pagination limit
    fun currentLimit(): Int = _limit.value

    fun loadMore() {
        _limit.value += 10
    }

    // Reset limit when switching tabs or refreshing
    fun resetLimit() {
        _limit.value = 10
    }

    val deposits: StateFlow<List<DepositListItem>> = selectedStatus.flatMapLatest { statusName ->
        val status = if (statusName == STATUS_ALL) null else DepositStatus.valueOf(statusName)
        depositRepository.getDepositListFlow(status, _limit.value)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val badgeCounts: StateFlow<Map<DepositStatus, Int>> = depositRepository.getBadgeCountsFlow()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            mapOf(
                DepositStatus.MENUNGGU_PILAH to 0,
                DepositStatus.MENUNGGU_BAYAR to 0,
                DepositStatus.SELESAI to 0
            )
        )

    fun selectTab(status: DepositStatus?) {
        val name = status?.name ?: STATUS_ALL
        savedStateHandle[KEY_SELECTED_STATUS] = name
        resetLimit()
    }

    // Helper to cancel a waiting deposit (status MENUNGGU_PILAH)
    fun cancelDeposit(id: Long) = viewModelScope.launch {
        depositRepository.cancelWaitingDeposit(id)
    }

    // Helper to mark a deposit as paid (status MENUNGGU_BAYAR)
    fun markPaid(id: Long) = viewModelScope.launch {
        depositRepository.markPaid(id)
    }

    companion object {
        const val KEY_SELECTED_STATUS = "key_selected_status"
        const val STATUS_ALL = "STATUS_ALL"
    }
}
