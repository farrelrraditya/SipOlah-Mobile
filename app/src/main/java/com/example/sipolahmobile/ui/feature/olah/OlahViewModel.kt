package com.example.sipolahmobile.ui.feature.olah

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.sipolahmobile.data.local.model.BatchListItem
import com.example.sipolahmobile.data.local.model.StockItem
import com.example.sipolahmobile.data.repository.ProcessBatchResult
import com.example.sipolahmobile.data.repository.ProcessingRepository
import com.example.sipolahmobile.domain.model.BatchStatus
import com.example.sipolahmobile.domain.model.OlahTab
import com.example.sipolahmobile.ui.common.Event
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class OlahViewModel(
    private val repository: ProcessingRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val KEY_SELECTED_TAB = "key_selected_tab"
    }

    private val _selectedTab = savedStateHandle.getLiveData(KEY_SELECTED_TAB, OlahTab.SEDANG_DIOLAH)
    val selectedTab: LiveData<OlahTab> = _selectedTab

    val stockItems: LiveData<List<StockItem>> = repository.getStockFlow().asLiveData()

    val activeBatches: LiveData<List<BatchListItem>> =
        repository.getBatchListFlow(BatchStatus.DIOLAH).asLiveData()

    val finishedBatches: LiveData<List<BatchListItem>> =
        repository.getBatchListFlow(BatchStatus.SELESAI).asLiveData()

    private val _snackbarEvent = MutableLiveData<Event<String>>()
    val snackbarEvent: LiveData<Event<String>> = _snackbarEvent

    fun setSelectedTab(tab: OlahTab) {
        savedStateHandle[KEY_SELECTED_TAB] = tab
    }

    fun showSnackbar(message: String) {
        _snackbarEvent.value = Event(message)
    }

    fun markFinished(batchId: Long, batchCode: String) {
        viewModelScope.launch {
            when (repository.markFinished(batchId)) {
                is ProcessBatchResult.Success -> {
                    _snackbarEvent.value = Event("Batch $batchCode ditandai selesai")
                }
                is ProcessBatchResult.AlreadyProcessed -> {
                    _snackbarEvent.value = Event("Batch sudah diproses")
                }
                is ProcessBatchResult.Error -> {
                    _snackbarEvent.value = Event("Gagal memproses batch")
                }
            }
        }
    }

    fun publish(batchId: Long, batchCode: String) {
        viewModelScope.launch {
            when (repository.publish(batchId)) {
                is ProcessBatchResult.Success -> {
                    _snackbarEvent.value = Event("Hasil $batchCode dipublikasikan")
                }
                is ProcessBatchResult.AlreadyProcessed -> {
                    _snackbarEvent.value = Event("Batch sudah diproses")
                }
                is ProcessBatchResult.Error -> {
                    _snackbarEvent.value = Event("Gagal mempublikasikan hasil")
                }
            }
        }
    }
}
