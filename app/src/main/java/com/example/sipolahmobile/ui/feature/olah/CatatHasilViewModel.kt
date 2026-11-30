package com.example.sipolahmobile.ui.feature.olah

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipolahmobile.R
import com.example.sipolahmobile.data.repository.ProcessBatchResult
import com.example.sipolahmobile.data.repository.ProcessingRepository
import com.example.sipolahmobile.ui.common.Event
import com.example.sipolahmobile.util.RupiahTextWatcher
import com.example.sipolahmobile.util.WeightInput
import kotlinx.coroutines.launch
import java.math.BigDecimal

interface CatatHasilDataSource {
    suspend fun saveResult(id: Long, weightKg: Double, valueRp: Long): ProcessBatchResult
}

class RepositoryCatatHasilDataSource(
    private val repository: ProcessingRepository
) : CatatHasilDataSource {
    override suspend fun saveResult(id: Long, weightKg: Double, valueRp: Long): ProcessBatchResult {
        return repository.saveResult(id, weightKg, valueRp)
    }
}

sealed class CatatHasilUiEvent {
    data class Success(val batchCode: String) : CatatHasilUiEvent()
    data class ShowError(val message: String) : CatatHasilUiEvent()
    object AlreadyProcessed : CatatHasilUiEvent()
}

class CatatHasilViewModel(
    private val dataSource: CatatHasilDataSource,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    constructor(
        repository: ProcessingRepository,
        savedStateHandle: SavedStateHandle
    ) : this(RepositoryCatatHasilDataSource(repository), savedStateHandle)

    companion object {
        private const val KEY_WEIGHT_TEXT = "key_weight_text"
        private const val KEY_VALUE_TEXT = "key_value_text"
        private const val KEY_WEIGHT_ERROR = "key_weight_error"
        private const val KEY_VALUE_ERROR = "key_value_error"
        private const val KEY_WEIGHT_TOUCHED = "key_weight_touched"
        private const val KEY_VALUE_TOUCHED = "key_value_touched"
        private val MAX_WEIGHT = BigDecimal(99999)
    }

    private val _weightText = savedStateHandle.getLiveData(KEY_WEIGHT_TEXT, "")
    val weightText: LiveData<String> = _weightText

    private val _valueText = savedStateHandle.getLiveData(KEY_VALUE_TEXT, "")
    val valueText: LiveData<String> = _valueText

    private val _weightErrorRes = savedStateHandle.getLiveData<Int?>(KEY_WEIGHT_ERROR, null)
    val weightErrorRes: LiveData<Int?> = _weightErrorRes

    private val _valueErrorRes = savedStateHandle.getLiveData<Int?>(KEY_VALUE_ERROR, null)
    val valueErrorRes: LiveData<Int?> = _valueErrorRes

    private var weightTouched: Boolean
        get() = savedStateHandle[KEY_WEIGHT_TOUCHED] ?: false
        set(v) { savedStateHandle[KEY_WEIGHT_TOUCHED] = v }

    private var valueTouched: Boolean
        get() = savedStateHandle[KEY_VALUE_TOUCHED] ?: false
        set(v) { savedStateHandle[KEY_VALUE_TOUCHED] = v }

    private val _uiEvent = MutableLiveData<Event<CatatHasilUiEvent>>()
    val uiEvent: LiveData<Event<CatatHasilUiEvent>> = _uiEvent

    private val _isSaving = MutableLiveData(false)
    val isSaving: LiveData<Boolean> = _isSaving

    fun onWeightChanged(text: String) {
        savedStateHandle[KEY_WEIGHT_TEXT] = text
        if (weightTouched) {
            _weightErrorRes.value = validateWeight(text)
        }
    }

    fun onValueChanged(text: String) {
        savedStateHandle[KEY_VALUE_TEXT] = text
        if (valueTouched) {
            _valueErrorRes.value = validateValue(text)
        }
    }

    fun onWeightFocusLost() {
        val text = savedStateHandle[KEY_WEIGHT_TEXT] ?: ""
        if (text.isNotEmpty()) {
            weightTouched = true
            _weightErrorRes.value = validateWeight(text)
        }
    }

    fun onValueFocusLost() {
        val text = savedStateHandle[KEY_VALUE_TEXT] ?: ""
        if (text.isNotEmpty()) {
            valueTouched = true
            _valueErrorRes.value = validateValue(text)
        }
    }

    @StringRes
    private fun validateWeight(text: String): Int? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return R.string.olah_err_weight_required
        }
        val bd = WeightInput.parseBigDecimal(trimmed)
            ?: return R.string.olah_err_weight_invalid

        if (bd <= BigDecimal.ZERO) {
            return R.string.olah_err_weight_required
        }
        if (bd > MAX_WEIGHT) {
            return R.string.olah_err_weight_max
        }
        if (bd.scale() > 3) {
            return R.string.olah_err_weight_invalid
        }
        return null
    }

    @StringRes
    private fun validateValue(text: String): Int? {
        val amount = RupiahTextWatcher.parse(text)
        return if (amount == null || amount <= 0L) {
            R.string.olah_err_value_required
        } else {
            null
        }
    }

    fun submit(batchId: Long, batchCode: String) {
        if (_isSaving.value == true) return

        weightTouched = true
        valueTouched = true

        val weightStr = savedStateHandle[KEY_WEIGHT_TEXT] ?: ""
        val valueStr = savedStateHandle[KEY_VALUE_TEXT] ?: ""

        val weightErr = validateWeight(weightStr)
        val valueErr = validateValue(valueStr)

        _weightErrorRes.value = weightErr
        _valueErrorRes.value = valueErr

        if (weightErr != null || valueErr != null) return

        val weightKg = WeightInput.parse(weightStr) ?: return
        val valueRp = RupiahTextWatcher.parse(valueStr) ?: return

        _isSaving.value = true
        viewModelScope.launch {
            val result = dataSource.saveResult(batchId, weightKg, valueRp)
            _isSaving.value = false
            when (result) {
                is ProcessBatchResult.Success -> {
                    _uiEvent.value = Event(CatatHasilUiEvent.Success(batchCode))
                }
                is ProcessBatchResult.AlreadyProcessed -> {
                    _uiEvent.value = Event(CatatHasilUiEvent.AlreadyProcessed)
                }
                is ProcessBatchResult.Error -> {
                    _uiEvent.value = Event(CatatHasilUiEvent.ShowError(result.message))
                }
            }
        }
    }
}
