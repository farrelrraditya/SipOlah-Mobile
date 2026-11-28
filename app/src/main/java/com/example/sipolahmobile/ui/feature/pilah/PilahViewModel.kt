package com.example.sipolahmobile.ui.feature.pilah

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipolahmobile.data.local.entity.WasteTypeEntity
import com.example.sipolahmobile.data.local.model.DepositHeader
import com.example.sipolahmobile.data.repository.DepositRepository
import com.example.sipolahmobile.data.repository.PilahLineInput
import com.example.sipolahmobile.data.repository.SortingResult
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.util.MoneyCalculator
import com.example.sipolahmobile.util.WeightInput
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PilahRowUiState(
    val rowId: Long,
    val wasteTypeId: Long,
    val weightText: String = "",
    val weightError: String? = null,
    val lineValue: Long = 0L
)

class PilahViewModel(
    val depositId: Long,
    private val depositRepository: DepositRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _depositHeader = MutableStateFlow<DepositHeader?>(null)
    val depositHeader: StateFlow<DepositHeader?> = _depositHeader.asStateFlow()

    private val _isNotFoundOrProcessed = MutableSharedFlow<Unit>(replay = 0)
    val isNotFoundOrProcessed: SharedFlow<Unit> = _isNotFoundOrProcessed.asSharedFlow()

    private val _activeWasteTypes = MutableStateFlow<List<WasteTypeEntity>>(emptyList())
    val activeWasteTypes: StateFlow<List<WasteTypeEntity>> = _activeWasteTypes.asStateFlow()

    private val _rows = MutableStateFlow<List<PilahRowUiState>>(emptyList())
    val rows: StateFlow<List<PilahRowUiState>> = _rows.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _isSavedSuccessfully = MutableStateFlow(false)
    val isSavedSuccessfully: StateFlow<Boolean> = _isSavedSuccessfully.asStateFlow()

    private val _finishSuccessEvent = MutableSharedFlow<Pair<String, Long>>(replay = 0)
    val finishSuccessEvent: SharedFlow<Pair<String, Long>> = _finishSuccessEvent.asSharedFlow()

    private val _errorToastEvent = MutableSharedFlow<String>(replay = 0)
    val errorToastEvent: SharedFlow<String> = _errorToastEvent.asSharedFlow()

    private var nextRowId = 1L

    val isDirty: StateFlow<Boolean> = _rows.map { rowList ->
        if (_isSavedSuccessfully.value) return@map false
        rowList.size > 1 || rowList.any { it.weightText.isNotBlank() }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val canAddRow: StateFlow<Boolean> = combine(_rows, _activeWasteTypes) { rowList, wasteTypes ->
        rowList.size < wasteTypes.size
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val totalCost: StateFlow<Long> = _rows.map { rowList ->
        rowList.sumOf { it.lineValue }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    val isSubmitEnabled: StateFlow<Boolean> = combine(_rows, _isSaving) { rowList, saving ->
        if (saving || rowList.isEmpty()) return@combine false
        // Semua baris harus memiliki berat valid
        rowList.all { row ->
            val validation = WeightInput.validate(row.weightText)
            validation is WeightInput.ValidationResult.Valid
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    init {
        loadDepositAndWasteTypes()
    }

    private fun loadDepositAndWasteTypes() {
        viewModelScope.launch {
            val header = depositRepository.getDepositHeader(depositId)
            if (header == null || header.status != DepositStatus.MENUNGGU_PILAH) {
                _isNotFoundOrProcessed.emit(Unit)
                return@launch
            }
            _depositHeader.value = header

            // Amati jenis sampah aktif secara reaktif
            depositRepository.getActiveWasteTypesFlow().collectLatest { types ->
                _activeWasteTypes.value = types
                if (_rows.value.isEmpty() && types.isNotEmpty()) {
                    // Inisialisasi baris pertama dengan jenis aktif pertama
                    val firstType = types.first()
                    _rows.value = listOf(
                        PilahRowUiState(
                            rowId = nextRowId++,
                            wasteTypeId = firstType.id,
                            weightText = "",
                            lineValue = 0L
                        )
                    )
                } else {
                    // Hitung ulang nilai baris bila tarif berubah di database
                    recalculateRows(types)
                }
            }
        }
    }

    private fun recalculateRows(types: List<WasteTypeEntity>) {
        val typeMap = types.associateBy { it.id }
        _rows.update { currentRows ->
            currentRows.map { row ->
                val tariff = typeMap[row.wasteTypeId]?.tariffPerUnit ?: 0L
                val parsedWeight = WeightInput.parse(row.weightText) ?: 0.0
                val lineVal = MoneyCalculator.lineValue(parsedWeight, tariff)
                row.copy(lineValue = lineVal)
            }
        }
    }

    fun addRow() {
        val types = _activeWasteTypes.value
        val current = _rows.value
        if (current.size >= types.size) return

        val usedTypeIds = current.map { it.wasteTypeId }.toSet()
        val nextType = types.firstOrNull { it.id !in usedTypeIds } ?: return

        _rows.value = current + PilahRowUiState(
            rowId = nextRowId++,
            wasteTypeId = nextType.id,
            weightText = "",
            lineValue = 0L
        )
    }

    fun removeRow(rowId: Long) {
        val current = _rows.value
        if (current.size <= 1) return
        _rows.value = current.filterNot { it.rowId == rowId }
    }

    fun updateWasteType(rowId: Long, newWasteTypeId: Long) {
        val types = _activeWasteTypes.value.associateBy { it.id }
        val tariff = types[newWasteTypeId]?.tariffPerUnit ?: 0L
        _rows.update { current ->
            current.map { row ->
                if (row.rowId == rowId) {
                    val parsedWeight = WeightInput.parse(row.weightText) ?: 0.0
                    val lineVal = MoneyCalculator.lineValue(parsedWeight, tariff)
                    row.copy(wasteTypeId = newWasteTypeId, lineValue = lineVal)
                } else {
                    row
                }
            }
        }
    }

    fun updateWeightText(rowId: Long, newText: String) {
        val types = _activeWasteTypes.value.associateBy { it.id }
        _rows.update { current ->
            current.map { row ->
                if (row.rowId == rowId) {
                    val tariff = types[row.wasteTypeId]?.tariffPerUnit ?: 0L
                    val parsed = WeightInput.parse(newText) ?: 0.0
                    val lineVal = MoneyCalculator.lineValue(parsed, tariff)
                    row.copy(
                        weightText = newText,
                        lineValue = lineVal
                    )
                } else {
                    row
                }
            }
        }
    }

    fun validateWeightField(rowId: Long) {
        _rows.update { current ->
            current.map { row ->
                if (row.rowId == rowId) {
                    val validation = WeightInput.validate(row.weightText)
                    val errorMsg = when (validation) {
                        is WeightInput.ValidationResult.Valid -> null
                        is WeightInput.ValidationResult.Error -> validation.message
                    }
                    row.copy(weightError = errorMsg)
                } else {
                    row
                }
            }
        }
    }

    fun getAvailableTypesForRow(rowId: Long): List<WasteTypeEntity> {
        val types = _activeWasteTypes.value
        val currentRow = _rows.value.firstOrNull { it.rowId == rowId } ?: return types
        val otherSelectedIds = _rows.value
            .filter { it.rowId != rowId }
            .map { it.wasteTypeId }
            .toSet()
        return types.filter { it.id !in otherSelectedIds || it.id == currentRow.wasteTypeId }
    }

    fun submit() {
        if (_isSaving.value) return
        val currentRows = _rows.value
        if (currentRows.isEmpty()) return

        // Validasi semua baris terlebih dahulu
        var hasError = false
        _rows.update { rows ->
            rows.map { row ->
                val validation = WeightInput.validate(row.weightText)
                if (validation is WeightInput.ValidationResult.Error) {
                    hasError = true
                    row.copy(weightError = validation.message)
                } else {
                    row.copy(weightError = null)
                }
            }
        }
        if (hasError) return

        val lines = currentRows.map { row ->
            val weight = WeightInput.parse(row.weightText) ?: 0.0
            PilahLineInput(
                wasteTypeId = row.wasteTypeId,
                weightKg = weight
            )
        }

        _isSaving.value = true
        viewModelScope.launch {
            val result = depositRepository.finishSorting(depositId, lines)
            _isSaving.value = false
            when (result) {
                is SortingResult.Success -> {
                    _isSavedSuccessfully.value = true
                    _finishSuccessEvent.emit(Pair(result.code, result.totalCost))
                }
                is SortingResult.AlreadyProcessed, is SortingResult.NotFound -> {
                    _isNotFoundOrProcessed.emit(Unit)
                }
                is SortingResult.Error -> {
                    _errorToastEvent.emit(result.message)
                }
            }
        }
    }
}
