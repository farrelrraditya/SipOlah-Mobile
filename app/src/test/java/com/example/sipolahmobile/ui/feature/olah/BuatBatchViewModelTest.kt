package com.example.sipolahmobile.ui.feature.olah

import android.annotation.SuppressLint
import androidx.arch.core.executor.ArchTaskExecutor
import androidx.arch.core.executor.TaskExecutor
import androidx.lifecycle.SavedStateHandle
import com.example.sipolahmobile.data.local.entity.PicEntity
import com.example.sipolahmobile.data.local.entity.ProcessingTypeEntity
import com.example.sipolahmobile.data.local.model.IngredientOption
import com.example.sipolahmobile.data.local.model.StockItem
import com.example.sipolahmobile.data.repository.CreateBatchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BuatBatchViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeDataSource : BuatBatchDataSource {
        val typesFlow = MutableStateFlow(
            listOf(
                ProcessingTypeEntity(id = 1L, name = "Kompos", unit = "kg", valuePerUnit = 5000L, description = ""),
                ProcessingTypeEntity(id = 2L, name = "Paving Plastik", unit = "buah", valuePerUnit = 2500L, description = "")
            )
        )
        val picsFlow = MutableStateFlow(
            listOf(
                PicEntity(id = 1L, name = "Pak Hadi", whatsapp = "628111111111"),
                PicEntity(id = 2L, name = "Ibu Rina", whatsapp = "628222222222")
            )
        )
        val stockFlow = MutableStateFlow(
            listOf(
                StockItem(wasteTypeId = 1L, name = "Botol Plastik", stockKg = 42.5),
                StockItem(wasteTypeId = 3L, name = "Organik", stockKg = 67.5)
            )
        )

        var ingredientsByType: Map<Long, List<IngredientOption>> = mapOf(
            1L to listOf(IngredientOption(wasteTypeId = 3L, name = "Organik", stockKg = 67.5)),
            2L to listOf(IngredientOption(wasteTypeId = 1L, name = "Botol Plastik", stockKg = 42.5)),
            99L to emptyList()
        )

        var nextResult: CreateBatchResult = CreateBatchResult.Success("BTH-009")
        var lastSubmittedMaterials: Map<Long, Double>? = null

        override fun getProcessingTypesFlow(): Flow<List<ProcessingTypeEntity>> = typesFlow
        override fun getPicsFlow(): Flow<List<PicEntity>> = picsFlow
        override fun getStockFlow(): Flow<List<StockItem>> = stockFlow
        override suspend fun getIngredientOptions(typeId: Long): List<IngredientOption> {
            return ingredientsByType[typeId].orEmpty()
        }

        override suspend fun createBatch(
            typeId: Long,
            picId: Long,
            materials: Map<Long, Double>
        ): CreateBatchResult {
            lastSubmittedMaterials = materials
            return nextResult
        }
    }

    private lateinit var dataSource: FakeDataSource
    private lateinit var viewModel: BuatBatchViewModel

    @SuppressLint("RestrictedApi")
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        ArchTaskExecutor.getInstance().setDelegate(object : TaskExecutor() {
            override fun executeOnDiskIO(runnable: Runnable) = runnable.run()
            override fun postToMainThread(runnable: Runnable) = runnable.run()
            override fun isMainThread(): Boolean = true
        })
        dataSource = FakeDataSource()
        viewModel = BuatBatchViewModel(dataSource, SavedStateHandle())
    }

    @SuppressLint("RestrictedApi")
    @After
    fun tearDown() {
        ArchTaskExecutor.getInstance().setDelegate(null)
        Dispatchers.resetMain()
    }

    @Test
    fun `submit validation order checks type first then pic then row error then weight`() {
        // 1. Belum pilih jenis olahan
        viewModel.submit()
        assertEquals(BuatBatchViewModel.ERR_TYPE_REQUIRED, viewModel.uiState.value?.typeError)
        assertNull(viewModel.uiState.value?.picError)

        // 2. Pilih jenis olahan, belum pilih PIC
        viewModel.selectProcessingType(1L)
        viewModel.submit()
        assertNull(viewModel.uiState.value?.typeError)
        assertEquals(BuatBatchViewModel.ERR_PIC_REQUIRED, viewModel.uiState.value?.picError)

        // 3. Pilih PIC, berat melebihi stok -> baris error bertahan, formError tidak muncul
        viewModel.selectPic(2L)
        viewModel.onWeightChanged(3L, "100")
        viewModel.submit()
        assertNull(viewModel.uiState.value?.picError)
        assertEquals(
            BuatBatchViewModel.ERR_EXCEEDS_STOCK,
            viewModel.uiState.value?.materialRows?.first()?.error
        )
        assertNull(viewModel.uiState.value?.formError)

        // 4. Kosongkan berat -> formError wajib minimal satu bahan
        viewModel.onWeightChanged(3L, "")
        viewModel.submit()
        assertEquals(BuatBatchViewModel.ERR_NO_WEIGHT, viewModel.uiState.value?.formError)
    }

    @Test
    fun `typing weight updates total and validates exceeds and invalid format immediately`() {
        viewModel.selectProcessingType(1L)

        viewModel.onWeightChanged(3L, "30")
        assertEquals(30.0, viewModel.uiState.value?.totalWeightKg ?: 0.0, 0.001)
        assertNull(viewModel.uiState.value?.materialRows?.first()?.error)

        viewModel.onWeightChanged(3L, "67.6")
        assertEquals(
            BuatBatchViewModel.ERR_EXCEEDS_STOCK,
            viewModel.uiState.value?.materialRows?.first()?.error
        )

        viewModel.onWeightChanged(3L, "12.3456")
        assertEquals(
            BuatBatchViewModel.ERR_INVALID_WEIGHT,
            viewModel.uiState.value?.materialRows?.first()?.error
        )

        viewModel.onWeightChanged(3L, "0")
        assertEquals(0.0, viewModel.uiState.value?.totalWeightKg ?: -1.0, 0.001)
        assertNull(viewModel.uiState.value?.materialRows?.first()?.error)
    }

    @Test
    fun `switching processing type resets previous weights and loads new ingredients`() {
        viewModel.selectProcessingType(1L)
        viewModel.onWeightChanged(3L, "25")
        assertEquals(25.0, viewModel.uiState.value?.totalWeightKg ?: 0.0, 0.001)

        viewModel.selectProcessingType(2L)
        assertEquals(0.0, viewModel.uiState.value?.totalWeightKg ?: -1.0, 0.001)
        assertEquals(1, viewModel.uiState.value?.materialRows?.size)
        assertEquals("Botol Plastik", viewModel.uiState.value?.materialRows?.first()?.name)
        assertEquals("", viewModel.uiState.value?.materialRows?.first()?.weightText)
    }

    @Test
    fun `processing type without composition disables submit and shows error`() {
        viewModel.selectProcessingType(99L)
        val state = viewModel.uiState.value!!
        assertEquals(BuatBatchViewModel.ERR_NO_COMPOSITION, state.formError)
        assertFalse(state.isSubmitEnabled)
    }

    @Test
    fun `valid submit emits Success event with batch code`() {
        viewModel.selectProcessingType(1L)
        viewModel.selectPic(2L)
        viewModel.onWeightChanged(3L, "30")
        viewModel.submit()

        val event = viewModel.uiEvent.value?.getContentIfNotHandled()
        assertTrue(event is CreateBatchUiEvent.Success)
        assertEquals("BTH-009", (event as CreateBatchUiEvent.Success).batchCode)
        assertEquals(mapOf(3L to 30.0), dataSource.lastSubmittedMaterials)
    }
}
