package com.example.sipolahmobile.ui.feature.antrian

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipolahmobile.data.local.entity.ResidentEntity
import com.example.sipolahmobile.data.repository.DepositRepository
import com.example.sipolahmobile.data.repository.QueueResult
import com.example.sipolahmobile.util.AntrianFormValidator
import com.example.sipolahmobile.util.WhatsappValidator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class PhoneCheckResult {
    object None : PhoneCheckResult()
    data class SameName(val resident: ResidentEntity) : PhoneCheckResult()
    data class DifferentName(val resident: ResidentEntity) : PhoneCheckResult()
}

class AntrianBaruViewModel(
    private val depositRepository: DepositRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _whatsapp = MutableStateFlow("")
    val whatsapp: StateFlow<String> = _whatsapp.asStateFlow()

    private val _nameError = MutableStateFlow<String?>(null)
    val nameError: StateFlow<String?> = _nameError.asStateFlow()

    private val _whatsappError = MutableStateFlow<String?>(null)
    val whatsappError: StateFlow<String?> = _whatsappError.asStateFlow()

    private val _phoneCheckResult = MutableStateFlow<PhoneCheckResult>(PhoneCheckResult.None)
    val phoneCheckResult: StateFlow<PhoneCheckResult> = _phoneCheckResult.asStateFlow()

    private val _suggestions = MutableStateFlow<List<ResidentEntity>>(emptyList())
    val suggestions: StateFlow<List<ResidentEntity>> = _suggestions.asStateFlow()

    private val _isRegisteredResident = MutableStateFlow(false)
    val isRegisteredResident: StateFlow<Boolean> = _isRegisteredResident.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _isSavedSuccessfully = MutableStateFlow(false)
    val isSavedSuccessfully: StateFlow<Boolean> = _isSavedSuccessfully.asStateFlow()

    private val _queueResultEvent = MutableSharedFlow<QueueResult>(replay = 0)
    val queueResultEvent: SharedFlow<QueueResult> = _queueResultEvent.asSharedFlow()

    private var searchJob: Job? = null
    private var phoneCheckJob: Job? = null

    val isDirty: Boolean
        get() {
            if (_isSavedSuccessfully.value) return false
            return _name.value.isNotBlank() || _whatsapp.value.isNotBlank()
        }

    val isSubmitEnabled: Boolean
        get() {
            val nameOk = _name.value.trim().length >= 2
            val waOk = WhatsappValidator.isValid(_whatsapp.value)
            val noConflict = _phoneCheckResult.value !is PhoneCheckResult.DifferentName
            return nameOk && waOk && noConflict && !_isSaving.value
        }

    fun onNameChanged(newName: String, isManualInput: Boolean = true) {
        _name.value = newName
        _nameError.value = null
        if (isManualInput) {
            _isRegisteredResident.value = false
        }

        // Debounce pencarian saran warga
        searchJob?.cancel()
        if (newName.trim().isNotEmpty()) {
            searchJob = viewModelScope.launch {
                delay(150)
                val results = depositRepository.searchResidents(newName.trim())
                _suggestions.value = results
            }
        } else {
            _suggestions.value = emptyList()
        }

        checkPhoneConflict()
    }

    fun onWhatsappChanged(newWa: String, isManualInput: Boolean = true) {
        _whatsapp.value = newWa
        _whatsappError.value = null
        if (isManualInput) {
            _isRegisteredResident.value = false
        }
        checkPhoneConflict()
    }

    fun onSuggestionSelected(resident: ResidentEntity) {
        _name.value = resident.name
        _whatsapp.value = WhatsappValidator.formatDisplay(resident.whatsapp)
        _nameError.value = null
        _whatsappError.value = null
        _isRegisteredResident.value = true
        _phoneCheckResult.value = PhoneCheckResult.SameName(resident)
        _suggestions.value = emptyList()
    }

    fun useExistingConflictData() {
        val conflict = _phoneCheckResult.value as? PhoneCheckResult.DifferentName ?: return
        _name.value = conflict.resident.name
        _whatsapp.value = WhatsappValidator.formatDisplay(conflict.resident.whatsapp)
        _nameError.value = null
        _whatsappError.value = null
        _isRegisteredResident.value = true
        _phoneCheckResult.value = PhoneCheckResult.SameName(conflict.resident)
    }

    fun validateNameField() {
        if (_name.value.trim().isEmpty()) {
            _nameError.value = "Nama warga wajib diisi"
        } else if (!AntrianFormValidator.validateName(_name.value)) {
            _nameError.value = "Nama warga wajib diisi"
        }
    }

    fun validateWhatsappField() {
        if (_whatsapp.value.trim().isEmpty()) {
            _whatsappError.value = "Nomor WhatsApp wajib diisi"
        } else if (!WhatsappValidator.isValid(_whatsapp.value)) {
            _whatsappError.value = "Format nomor WhatsApp tidak valid"
        }
    }

    private fun checkPhoneConflict() {
        phoneCheckJob?.cancel()
        val wa = _whatsapp.value.trim()
        val currentName = _name.value.trim()

        if (!WhatsappValidator.isValid(wa)) {
            _phoneCheckResult.value = PhoneCheckResult.None
            return
        }

        phoneCheckJob = viewModelScope.launch {
            delay(300)
            val existing = depositRepository.findResidentByWhatsapp(wa)
            if (existing == null) {
                _phoneCheckResult.value = PhoneCheckResult.None
                _isRegisteredResident.value = false
            } else {
                if (currentName.isNotEmpty() && !existing.name.trim().equals(currentName, ignoreCase = true)) {
                    _phoneCheckResult.value = PhoneCheckResult.DifferentName(existing)
                    _isRegisteredResident.value = false
                } else {
                    _phoneCheckResult.value = PhoneCheckResult.SameName(existing)
                    _isRegisteredResident.value = true
                }
            }
        }
    }

    fun submit() {
        validateNameField()
        validateWhatsappField()

        if (!isSubmitEnabled) return

        _isSaving.value = true
        viewModelScope.launch {
            val result = depositRepository.createQueue(_name.value, _whatsapp.value)
            _isSaving.value = false
            if (result is QueueResult.Success) {
                _isSavedSuccessfully.value = true
            }
            _queueResultEvent.emit(result)
        }
    }
}
