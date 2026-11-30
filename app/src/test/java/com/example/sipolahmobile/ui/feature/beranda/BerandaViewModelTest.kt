package com.example.sipolahmobile.ui.feature.beranda

import android.annotation.SuppressLint
import androidx.arch.core.executor.ArchTaskExecutor
import androidx.arch.core.executor.TaskExecutor
import androidx.lifecycle.Observer
import androidx.lifecycle.SavedStateHandle
import com.example.sipolahmobile.data.local.entity.AdminUserEntity
import com.example.sipolahmobile.domain.model.Period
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BerandaViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeDataSource : BerandaDataSource {
        val profileFlow = MutableStateFlow<AdminUserEntity?>(
            AdminUserEntity(
                id = 1L,
                username = "admin",
                passwordHash = "hash",
                passwordSalt = "salt",
                displayName = "Admin Sumberarum",
                roleLabel = "Administrator",
                email = "admin@sumberarum.id"
            )
        )
        val openFlow = MutableStateFlow(true)

        override fun getProfileFlow(): Flow<AdminUserEntity?> = profileFlow
        override fun isOpenFlow(): Flow<Boolean> = openFlow
    }

    private lateinit var dataSource: FakeDataSource
    private lateinit var viewModel: BerandaViewModel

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
        viewModel = BerandaViewModel(dataSource, SavedStateHandle())
    }

    @SuppressLint("RestrictedApi")
    @After
    fun tearDown() {
        ArchTaskExecutor.getInstance().setDelegate(null)
        Dispatchers.resetMain()
    }

    @Test
    fun selectedPeriod_defaultsToHari_andUpdatesOnSelect() {
        assertEquals(Period.HARI, viewModel.selectedPeriod.value)

        viewModel.selectPeriod(Period.MINGGU)
        assertEquals(Period.MINGGU, viewModel.selectedPeriod.value)

        viewModel.selectPeriod(Period.BULAN)
        assertEquals(Period.BULAN, viewModel.selectedPeriod.value)
    }

    @Test
    fun isOpen_andAdminProfile_observeRepositoryFlows() {
        var latestOpen: Boolean? = null
        val openObserver = Observer<Boolean> { latestOpen = it }
        viewModel.isOpen.observeForever(openObserver)

        var latestProfile: AdminUserEntity? = null
        val profileObserver = Observer<AdminUserEntity?> { latestProfile = it }
        viewModel.adminProfile.observeForever(profileObserver)

        assertTrue(latestOpen == true)
        assertEquals("Admin Sumberarum", latestProfile?.displayName)

        dataSource.openFlow.value = false
        assertFalse(latestOpen == true)

        viewModel.isOpen.removeObserver(openObserver)
        viewModel.adminProfile.removeObserver(profileObserver)
    }
}
