package com.example.sipolahmobile.ui.feature.olah

import android.annotation.SuppressLint
import androidx.arch.core.executor.ArchTaskExecutor
import androidx.arch.core.executor.TaskExecutor
import androidx.lifecycle.SavedStateHandle
import com.example.sipolahmobile.R
import com.example.sipolahmobile.data.repository.ProcessBatchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatatHasilViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeDataSource : CatatHasilDataSource {
        var nextResult: ProcessBatchResult = ProcessBatchResult.Success
        var lastId: Long? = null
        var lastWeight: Double? = null
        var lastValue: Long? = null

        override suspend fun saveResult(id: Long, weightKg: Double, valueRp: Long): ProcessBatchResult {
            lastId = id
            lastWeight = weightKg
            lastValue = valueRp
            return nextResult
        }
    }

    private lateinit var dataSource: FakeDataSource
    private lateinit var viewModel: CatatHasilViewModel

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
        viewModel = CatatHasilViewModel(dataSource, SavedStateHandle())
    }

    @SuppressLint("RestrictedApi")
    @After
    fun tearDown() {
        ArchTaskExecutor.getInstance().setDelegate(null)
        Dispatchers.resetMain()
    }

    @Test
    fun submit_withEmptyFields_showsRequiredErrors() {
        viewModel.submit(batchId = 7L, batchCode = "BTH-007")

        assertEquals(R.string.olah_err_weight_required, viewModel.weightErrorRes.value)
        assertEquals(R.string.olah_err_value_required, viewModel.valueErrorRes.value)
        assertNull(dataSource.lastId)
    }

    @Test
    fun submit_withZeroOrNegativeWeight_showsWeightRequiredError() {
        viewModel.onWeightChanged("0")
        viewModel.onValueChanged("Rp50.000")
        viewModel.submit(7L, "BTH-007")
        assertEquals(R.string.olah_err_weight_required, viewModel.weightErrorRes.value)

        viewModel.onWeightChanged("-5")
        viewModel.submit(7L, "BTH-007")
        assertEquals(R.string.olah_err_weight_required, viewModel.weightErrorRes.value)
    }

    @Test
    fun submit_withInvalidWeightFormat_showsWeightInvalidError() {
        viewModel.onWeightChanged("12.3456")
        viewModel.onValueChanged("Rp50.000")
        viewModel.submit(7L, "BTH-007")
        assertEquals(R.string.olah_err_weight_invalid, viewModel.weightErrorRes.value)

        viewModel.onWeightChanged("1.2.3")
        viewModel.submit(7L, "BTH-007")
        assertEquals(R.string.olah_err_weight_invalid, viewModel.weightErrorRes.value)
    }

    @Test
    fun submit_withWeightAboveMax_showsWeightMaxError() {
        viewModel.onWeightChanged("100000")
        viewModel.onValueChanged("Rp50.000")
        viewModel.submit(7L, "BTH-007")
        assertEquals(R.string.olah_err_weight_max, viewModel.weightErrorRes.value)
    }

    @Test
    fun submit_withZeroValue_showsValueRequiredError() {
        viewModel.onWeightChanged("15")
        viewModel.onValueChanged("Rp0")
        viewModel.submit(7L, "BTH-007")
        assertNull(viewModel.weightErrorRes.value)
        assertEquals(R.string.olah_err_value_required, viewModel.valueErrorRes.value)
    }

    @Test
    fun focusLost_whenEmpty_doesNotShowError_butWhenFilledInvalid_showsError() {
        viewModel.onWeightFocusLost()
        assertNull(viewModel.weightErrorRes.value)

        viewModel.onWeightChanged("0")
        viewModel.onWeightFocusLost()
        assertEquals(R.string.olah_err_weight_required, viewModel.weightErrorRes.value)
    }

    @Test
    fun submit_withValidInput_savesResultAndEmitsSuccess() {
        viewModel.onWeightChanged("15,5")
        viewModel.onValueChanged("Rp67.500")
        viewModel.submit(7L, "BTH-007")

        assertNull(viewModel.weightErrorRes.value)
        assertNull(viewModel.valueErrorRes.value)
        assertEquals(7L, dataSource.lastId)
        assertEquals(15.5, dataSource.lastWeight!!, 0.0001)
        assertEquals(67500L, dataSource.lastValue)

        val event = viewModel.uiEvent.value?.getContentIfNotHandled()
        assertEquals(CatatHasilUiEvent.Success("BTH-007"), event)
    }

    @Test
    fun submit_whenAlreadyProcessed_emitsAlreadyProcessedEvent() {
        dataSource.nextResult = ProcessBatchResult.AlreadyProcessed
        viewModel.onWeightChanged("15")
        viewModel.onValueChanged("Rp67.500")
        viewModel.submit(7L, "BTH-007")

        val event = viewModel.uiEvent.value?.getContentIfNotHandled()
        assertTrue(event is CatatHasilUiEvent.AlreadyProcessed)
    }
}
