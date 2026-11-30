package com.example.sipolahmobile.ui.feature.olah

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipolahmobile.data.local.entity.PicEntity
import com.example.sipolahmobile.data.local.entity.ProcessingTypeEntity
import com.example.sipolahmobile.data.local.model.IngredientOption
import com.example.sipolahmobile.data.local.model.StockItem
import com.example.sipolahmobile.data.repository.CreateBatchResult
import com.example.sipolahmobile.data.repository.ProcessingRepository
import com.example.sipolahmobile.ui.common.Event
import com.example.sipolahmobile.util.StockMath
import com.example.sipolahmobile.util.WeightInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.math.BigDecimal

interface BuatBatchDataSource {
    fun getProcessingTypesFlow(): Flow<List<ProcessingTypeEntity>>
    fun getPicsFlow(): Flow<List<PicEntity>>
    fun getStockFlow(): Flow<List<StockItem>>
    suspend fun getIngredientOptions(typeId: Long): List<IngredientOption>
    suspend fun createBatch(typeId: Long, picId: Long, materials: Map<Long, Double>): CreateBatchResult
}

class RepositoryBuatBatchDataSource(
    private val repository: ProcessingRepository
) : BuatBatchDataSource {
    override fun getProcessingTypesFlow(): Flow<List<ProcessingTypeEntity>> = repository.getProcessingTypesFlow()
    override fun getPicsFlow(): Flow<List<PicEntity>> = repository.getPicsFlow()
    override fun getStockFlow(): Flow<List<StockItem>> = repository.getStockFlow()
    override suspend fun getIngredientOptions(typeId: Long): List<IngredientOption> =
        repository.getIngredientOptions(typeId)
    override suspend fun createBatch(
        typeId: Long,
        picId: Long,
        materials: Map<Long, Double>
    ): CreateBatchResult = repository.createBatch(typeId, picId, materials)
}

data class MaterialRowState(
    val wasteTypeId: Long,
    val name: String,
    val stockKg: Double,
    val weightText: String,
    val error: String?
)

data class CreateBatchUiState(
    val processingTypes: List<ProcessingTypeEntity> = emptyList(),
    val pics: List<PicEntity> = emptyList(),
    val selectedTypeId: Long? = null,
    val selectedPicId: Long? = null,
    val materialRows: List<MaterialRowState> = emptyList(),
    val totalWeightKg: Double = 0.0,
    val typeError: String? = null,
    val picError: String? = null,
    val formError: String? = null,
    val isSaving: Boolean = false,
    val isSubmitEnabled: Boolean = true
)

sealed class CreateBatchUiEvent {
    data class Success(val batchCode: String) : CreateBatchUiEvent()
    data class ShowError(val message: String) : CreateBatchUiEvent()
}

class BuatBatchViewModel(
    private val dataSource: BuatBatchDataSource,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    constructor(
        repository: ProcessingRepository,
        savedStateHandle: SavedStateHandle
    ) : this(RepositoryBuatBatchDataSource(repository), savedStateHandle)

    companion object {
        private const val KEY_TYPE_ID = "key_type_id"
        private const val KEY_PIC_ID = "key_pic_id"
        private const val KEY_WEIGHTS = "key_weights"
        private const val KEY_TYPE_ERROR = "key_type_error"
        private const val KEY_PIC_ERROR = "key_pic_error"
        private const val KEY_FORM_ERROR = "key_form_error"

        const val ERR_TYPE_REQUIRED = "Jenis olahan wajib dipilih"
        const val ERR_PIC_REQUIRED = "PIC wajib dipilih"
        const val ERR_EXCEEDS_STOCK = "Bahan baku melebihi stok"
        const val ERR_INVALID_WEIGHT = "Format berat tidak valid"
        const val ERR_NO_WEIGHT = "Masukkan berat minimal satu bahan"
        const val ERR_NO_COMPOSITION = "Komposisi belum diatur, atur di Pengaturan"
        const val ERR_CREATE_FAILED = "Gagal membuat batch"
    }

    private val _uiState = MutableLiveData(
        CreateBatchUiState(
            selectedTypeId = savedStateHandle.get<Long?>(KEY_TYPE_ID),
            selectedPicId = savedStateHandle.get<Long?>(KEY_PIC_ID),
            typeError = savedStateHandle.get<String?>(KEY_TYPE_ERROR),
            picError = savedStateHandle.get<String?>(KEY_PIC_ERROR),
            formError = savedStateHandle.get<String?>(KEY_FORM_ERROR)
        )
    )
    val uiState: LiveData<CreateBatchUiState> = _uiState

    private val _uiEvent = MutableLiveData<Event<CreateBatchUiEvent>>()
    val uiEvent: LiveData<Event<CreateBatchUiEvent>> = _uiEvent

    private var latestStocks: Map<Long, Double> = emptyMap()
    private var loadedIngredients: List<IngredientOption> = emptyList()

    init {
        viewModelScope.launch {
            dataSource.getProcessingTypesFlow().collectLatest { types ->
                updateState { it.copy(processingTypes = types) }
            }
        }
        viewModelScope.launch {
            dataSource.getPicsFlow().collectLatest { pics ->
                updateState { it.copy(pics = pics) }
            }
        }
        viewModelScope.launch {
            dataSource.getStockFlow().collectLatest { stocks ->
                latestStocks = stocks.associate { it.wasteTypeId to maxOf(0.0, it.stockKg) }
                if (loadedIngredients.isNotEmpty()) {
                    loadedIngredients = loadedIngredients.map { ing ->
                        ing.copy(stockKg = latestStocks[ing.wasteTypeId] ?: ing.stockKg)
                    }
                    rebuildMaterialRows()
                }
            }
        }

        val initialTypeId = savedStateHandle.get<Long?>(KEY_TYPE_ID)
        if (initialTypeId != null) {
            loadIngredientsForType(initialTypeId)
        }
    }

    fun selectProcessingType(typeId: Long) {
        val currentTypeId = _uiState.value?.selectedTypeId
        if (currentTypeId == typeId && loadedIngredients.isNotEmpty()) {
            return
        }
        savedStateHandle[KEY_TYPE_ID] = typeId
        savedStateHandle[KEY_WEIGHTS] = HashMap<Long, String>()
        savedStateHandle[KEY_TYPE_ERROR] = null
        savedStateHandle[KEY_FORM_ERROR] = null

        updateState {
            it.copy(
                selectedTypeId = typeId,
                typeError = null,
                formError = null,
                totalWeightKg = 0.0
            )
        }
        loadIngredientsForType(typeId)
    }

    fun selectPic(picId: Long) {
        savedStateHandle[KEY_PIC_ID] = picId
        savedStateHandle[KEY_PIC_ERROR] = null
        updateState {
            it.copy(
                selectedPicId = picId,
                picError = null
            )
        }
    }

    fun onWeightChanged(wasteTypeId: Long, text: String) {
        val weights = getSavedWeightsMap()
        if (weights[wasteTypeId] == text) return
        weights[wasteTypeId] = text
        savedStateHandle[KEY_WEIGHTS] = weights

        if (loadedIngredients.isNotEmpty()) {
            savedStateHandle[KEY_FORM_ERROR] = null
            updateState { it.copy(formError = null) }
        }
        rebuildMaterialRows()
    }

    fun submit() {
        val current = _uiState.value ?: return
        if (current.isSaving) return

        val typeId = current.selectedTypeId
        if (typeId == null) {
            savedStateHandle[KEY_TYPE_ERROR] = ERR_TYPE_REQUIRED
            updateState { it.copy(typeError = ERR_TYPE_REQUIRED) }
            return
        }

        val picId = current.selectedPicId
        if (picId == null) {
            savedStateHandle[KEY_PIC_ERROR] = ERR_PIC_REQUIRED
            updateState { it.copy(picError = ERR_PIC_REQUIRED) }
            return
        }

        if (current.materialRows.any { it.error != null }) {
            return
        }

        if (loadedIngredients.isEmpty()) {
            savedStateHandle[KEY_FORM_ERROR] = ERR_NO_COMPOSITION
            updateState { it.copy(formError = ERR_NO_COMPOSITION, isSubmitEnabled = false) }
            return
        }

        val positiveMaterials = mutableMapOf<Long, Double>()
        for (row in current.materialRows) {
            val parsed = WeightInput.parseBigDecimal(row.weightText)
            if (parsed != null && parsed > BigDecimal.ZERO) {
                positiveMaterials[row.wasteTypeId] = parsed.toDouble()
            }
        }

        if (positiveMaterials.isEmpty()) {
            savedStateHandle[KEY_FORM_ERROR] = ERR_NO_WEIGHT
            updateState { it.copy(formError = ERR_NO_WEIGHT) }
            return
        }

        updateState { it.copy(isSaving = true, formError = null) }
        savedStateHandle[KEY_FORM_ERROR] = null

        viewModelScope.launch {
            when (val result = dataSource.createBatch(typeId, picId, positiveMaterials)) {
                is CreateBatchResult.Success -> {
                    updateState { it.copy(isSaving = false) }
                    _uiEvent.value = Event(CreateBatchUiEvent.Success(result.code))
                }
                is CreateBatchResult.StockExceeded -> {
                    val refreshed = dataSource.getIngredientOptions(typeId)
                    loadedIngredients = refreshed
                    val exceededSet = result.exceededWasteTypeNames.toSet()
                    val weights = getSavedWeightsMap()
                    val rows = refreshed.map { ing ->
                        val text = weights[ing.wasteTypeId].orEmpty()
                        val err = if (ing.name in exceededSet) {
                            ERR_EXCEEDS_STOCK
                        } else {
                            validateRowWeight(text, ing.stockKg).second
                        }
                        MaterialRowState(
                            wasteTypeId = ing.wasteTypeId,
                            name = ing.name,
                            stockKg = ing.stockKg,
                            weightText = text,
                            error = err
                        )
                    }
                    updateState {
                        it.copy(
                            isSaving = false,
                            materialRows = rows
                        )
                    }
                }
                is CreateBatchResult.Error -> {
                    updateState { it.copy(isSaving = false) }
                    _uiEvent.value = Event(CreateBatchUiEvent.ShowError(ERR_CREATE_FAILED))
                }
            }
        }
    }

    private fun loadIngredientsForType(typeId: Long) {
        viewModelScope.launch {
            val options = dataSource.getIngredientOptions(typeId)
            if (_uiState.value?.selectedTypeId != typeId) return@launch
            loadedIngredients = options.map { ing ->
                val liveStock = latestStocks[ing.wasteTypeId] ?: ing.stockKg
                ing.copy(stockKg = maxOf(0.0, liveStock))
            }
            rebuildMaterialRows()
        }
    }

    private fun rebuildMaterialRows() {
        val weights = getSavedWeightsMap()
        var total = 0.0
        val rows = loadedIngredients.map { ing ->
            val text = weights[ing.wasteTypeId].orEmpty()
            val (parsed, error) = validateRowWeight(text, ing.stockKg)
            if (error == null && parsed > 0.0) {
                total += parsed
            }
            MaterialRowState(
                wasteTypeId = ing.wasteTypeId,
                name = ing.name,
                stockKg = ing.stockKg,
                weightText = text,
                error = error
            )
        }

        val noComposition = _uiState.value?.selectedTypeId != null && loadedIngredients.isEmpty()
        val formErr = if (noComposition) {
            ERR_NO_COMPOSITION
        } else {
            savedStateHandle.get<String?>(KEY_FORM_ERROR)
        }
        if (noComposition) {
            savedStateHandle[KEY_FORM_ERROR] = ERR_NO_COMPOSITION
        }

        updateState {
            it.copy(
                materialRows = rows,
                totalWeightKg = StockMath.round(total),
                formError = formErr,
                isSubmitEnabled = !noComposition
            )
        }
    }

    private fun validateRowWeight(text: String, stockKg: Double): Pair<Double, String?> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0.0 to null

        val bd = WeightInput.parseBigDecimal(trimmed) ?: return 0.0 to ERR_INVALID_WEIGHT
        if (bd < BigDecimal.ZERO || bd.scale() > 3) {
            return 0.0 to ERR_INVALID_WEIGHT
        }
        if (bd == BigDecimal.ZERO) {
            return 0.0 to null
        }
        val value = bd.toDouble()
        if (StockMath.exceeds(value, stockKg)) {
            return value to ERR_EXCEEDS_STOCK
        }
        return value to null
    }

    private fun getSavedWeightsMap(): HashMap<Long, String> {
        val existing = savedStateHandle.get<HashMap<Long, String>>(KEY_WEIGHTS)
        return if (existing != null) HashMap(existing) else HashMap()
    }

    private inline fun updateState(transform: (CreateBatchUiState) -> CreateBatchUiState) {
        val current = _uiState.value ?: CreateBatchUiState()
        _uiState.value = transform(current)
    }
}
