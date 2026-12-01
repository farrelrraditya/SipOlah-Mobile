package com.example.sipolahmobile.ui.feature.olah

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sipolahmobile.R
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.data.local.model.BatchListItem
import com.example.sipolahmobile.databinding.ActivityOlahBinding
import com.example.sipolahmobile.databinding.ViewEmptyStateBinding
import com.example.sipolahmobile.domain.model.OlahTab
import com.example.sipolahmobile.ui.base.BaseTabActivity
import com.example.sipolahmobile.ui.feature.pengaturan.PengaturanActivity
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout

class OlahActivity : BaseTabActivity<ActivityOlahBinding>() {

    override val currentTabId: Int = R.id.nav_olah

    private val viewModel: OlahViewModel by viewModels {
        val repo = (application as SipOlahApp).container.processingRepository
        object : AbstractSavedStateViewModelFactory(this, null) {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(key: String, modelClass: Class<T>, handle: SavedStateHandle): T {
                return OlahViewModel(repo, handle) as T
            }
        }
    }

    private lateinit var stockHeaderAdapter: StockHeaderAdapter
    private lateinit var batchAdapter: BatchAdapter
    private lateinit var emptyBatchAdapter: EmptyBatchAdapter
    private lateinit var activeConcatAdapter: ConcatAdapter

    override fun inflateBinding(inflater: LayoutInflater, container: ViewGroup): ActivityOlahBinding {
        return ActivityOlahBinding.inflate(inflater, container, false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Header
        binding.header.tvHeaderCaption.text = getString(R.string.olah_header_caption)
        binding.header.tvHeaderTitle.text = getString(R.string.olah_header_title)
        binding.header.tvAvatarInitials.text = "AD"
        binding.header.layoutAvatar.setOnClickListener {
            val intent = Intent(this, PengaturanActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            }
            startActivity(intent)
        }

        // 2. Adapters & RecyclerView
        stockHeaderAdapter = StockHeaderAdapter()
        batchAdapter = BatchAdapter(
            mode = BatchAdapterMode.ACTIVE,
            onFinishClick = { item ->
                // Untuk O.3: tandai selesai
                onFinishBatchClicked(item)
            },
            onRecordResultClick = { item ->
                // Untuk O.5: catat hasil
                onRecordResultClicked(item)
            },
            onPublishClick = { item ->
                // Untuk O.5: publikasikan
                onPublishBatchClicked(item)
            }
        )
        emptyBatchAdapter = EmptyBatchAdapter(
            title = getString(R.string.olah_empty_title_active),
            subtitle = getString(R.string.olah_empty_desc_active)
        )
        activeConcatAdapter = ConcatAdapter(stockHeaderAdapter, batchAdapter, emptyBatchAdapter)

        binding.rvOlah.layoutManager = LinearLayoutManager(this)
        binding.rvOlah.adapter = activeConcatAdapter

        // 3. Setup TabLayout (3 Tab Fixed Fill)
        setupTabs()

        // 4. FAB Click (Nanti di O.2 membuka Sheet Buat Batch)
        binding.fabCreate.setOnClickListener {
            onFabCreateClicked()
        }

        // 5. Observe ViewModel
        observeData()

        // 6. Fragment result dari BuatBatchSheetFragment & OlahConfirmDialogFragment
        supportFragmentManager.setFragmentResultListener(
            BuatBatchSheetFragment.REQUEST_KEY,
            this
        ) { _, bundle ->
            val code = bundle.getString(BuatBatchSheetFragment.RESULT_BATCH_CODE)
            if (!code.isNullOrBlank()) {
                viewModel.showSnackbar(getString(R.string.olah_create_batch_snackbar_started, code))
            }
        }

        supportFragmentManager.setFragmentResultListener(
            OlahConfirmDialogFragment.REQUEST_KEY_FINISH,
            this
        ) { _, bundle ->
            val batchId = bundle.getLong(OlahConfirmDialogFragment.RESULT_BATCH_ID, -1L)
            val batchCode = bundle.getString(OlahConfirmDialogFragment.RESULT_BATCH_CODE).orEmpty()
            if (batchId > 0L) {
                viewModel.markFinished(batchId, batchCode)
            }
        }

        supportFragmentManager.setFragmentResultListener(
            CatatHasilSheetFragment.REQUEST_KEY,
            this
        ) { _, bundle ->
            val alreadyProcessed = bundle.getBoolean(CatatHasilSheetFragment.RESULT_ALREADY_PROCESSED, false)
            val batchCode = bundle.getString(CatatHasilSheetFragment.RESULT_BATCH_CODE).orEmpty()
            if (alreadyProcessed) {
                viewModel.showSnackbar(getString(R.string.olah_snackbar_already_processed))
            } else if (batchCode.isNotBlank()) {
                viewModel.showSnackbar(getString(R.string.olah_snackbar_result_saved, batchCode))
            }
        }

        supportFragmentManager.setFragmentResultListener(
            OlahConfirmDialogFragment.REQUEST_KEY_PUBLISH,
            this
        ) { _, bundle ->
            val batchId = bundle.getLong(OlahConfirmDialogFragment.RESULT_BATCH_ID, -1L)
            val batchCode = bundle.getString(OlahConfirmDialogFragment.RESULT_BATCH_CODE).orEmpty()
            if (batchId > 0L) {
                viewModel.publish(batchId, batchCode)
            }
        }

        if (savedInstanceState == null) {
            handleIntentExtras(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntentExtras(intent)
    }

    private fun handleIntentExtras(intent: Intent?) {
        val targetTabName = intent?.getStringExtra(EXTRA_TARGET_TAB)
        if (targetTabName != null) {
            val tab = runCatching { OlahTab.valueOf(targetTabName) }.getOrNull() ?: return
            viewModel.setSelectedTab(tab)
        }
    }

    private fun setupTabs() {
        val tabLayout = binding.tabLayout
        tabLayout.removeAllTabs()

        val tabSedangDiolah = tabLayout.newTab().setText(R.string.olah_tab_sedang_diolah)
        val tabRiwayat = tabLayout.newTab().setText(R.string.olah_tab_riwayat)
        val tabHasil = tabLayout.newTab().setText(R.string.olah_tab_hasil)

        tabLayout.addTab(tabSedangDiolah)
        tabLayout.addTab(tabRiwayat)
        tabLayout.addTab(tabHasil)

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> viewModel.setSelectedTab(OlahTab.SEDANG_DIOLAH)
                    1 -> viewModel.setSelectedTab(OlahTab.RIWAYAT)
                    2 -> viewModel.setSelectedTab(OlahTab.HASIL)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun observeData() {
        viewModel.selectedTab.observe(this) { tab ->
            applyTabState(tab)
        }

        viewModel.stockItems.observe(this) { stockList ->
            stockHeaderAdapter.submitList(stockList)
        }

        viewModel.activeBatches.observe(this) { activeBatches ->
            if (viewModel.selectedTab.value == OlahTab.SEDANG_DIOLAH) {
                batchAdapter.submitList(activeBatches)
                emptyBatchAdapter.setVisible(activeBatches.isEmpty())
            }
        }

        viewModel.finishedBatches.observe(this) { finishedBatches ->
            val currentTab = viewModel.selectedTab.value
            if (currentTab == OlahTab.RIWAYAT || currentTab == OlahTab.HASIL) {
                batchAdapter.submitList(finishedBatches)
                updateEmptyStateForFinished(currentTab, finishedBatches.isEmpty())
            }
        }

        viewModel.snackbarEvent.observe(this) { event ->
            event.getContentIfNotHandled()?.let { message ->
                Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun applyTabState(tab: OlahTab) {
        val targetIndex = when (tab) {
            OlahTab.SEDANG_DIOLAH -> 0
            OlahTab.RIWAYAT -> 1
            OlahTab.HASIL -> 2
        }

        if (binding.tabLayout.selectedTabPosition != targetIndex) {
            binding.tabLayout.getTabAt(targetIndex)?.select()
        }

        when (tab) {
            OlahTab.SEDANG_DIOLAH -> {
                binding.fabCreate.show()
                binding.emptyState.root.visibility = View.GONE
                binding.rvOlah.visibility = View.VISIBLE

                batchAdapter.setDisplayMode(BatchAdapterMode.ACTIVE)
                binding.rvOlah.adapter = activeConcatAdapter

                val currentActive = viewModel.activeBatches.value.orEmpty()
                batchAdapter.submitList(currentActive)
                emptyBatchAdapter.setVisible(currentActive.isEmpty())
            }
            OlahTab.RIWAYAT -> {
                binding.fabCreate.hide()
                batchAdapter.setDisplayMode(BatchAdapterMode.HISTORY)
                binding.rvOlah.adapter = batchAdapter

                val currentFinished = viewModel.finishedBatches.value.orEmpty()
                batchAdapter.submitList(currentFinished)
                updateEmptyStateForFinished(tab, currentFinished.isEmpty())
            }
            OlahTab.HASIL -> {
                binding.fabCreate.hide()
                batchAdapter.setDisplayMode(BatchAdapterMode.RESULT)
                binding.rvOlah.adapter = batchAdapter

                val currentFinished = viewModel.finishedBatches.value.orEmpty()
                batchAdapter.submitList(currentFinished)
                updateEmptyStateForFinished(tab, currentFinished.isEmpty())
            }
        }
    }

    private fun updateEmptyStateForFinished(tab: OlahTab, isEmpty: Boolean) {
        if (isEmpty) {
            binding.rvOlah.visibility = View.GONE
            binding.emptyState.root.visibility = View.VISIBLE
            if (tab == OlahTab.RIWAYAT) {
                binding.emptyState.tvEmptyTitle.text = getString(R.string.olah_empty_title_history)
                binding.emptyState.tvEmptySubtitle.text = getString(R.string.olah_empty_desc_history)
            } else {
                binding.emptyState.tvEmptyTitle.text = getString(R.string.olah_empty_title_result)
                binding.emptyState.tvEmptySubtitle.text = getString(R.string.olah_empty_desc_result)
            }
        } else {
            binding.rvOlah.visibility = View.VISIBLE
            binding.emptyState.root.visibility = View.GONE
        }
    }

    private fun onFabCreateClicked() {
        if (supportFragmentManager.findFragmentByTag(BuatBatchSheetFragment.TAG) == null) {
            BuatBatchSheetFragment().show(supportFragmentManager, BuatBatchSheetFragment.TAG)
        }
    }

    private fun onFinishBatchClicked(item: BatchListItem) {
        if (supportFragmentManager.findFragmentByTag(OlahConfirmDialogFragment.TAG) == null) {
            OlahConfirmDialogFragment.newInstance(
                requestKey = OlahConfirmDialogFragment.REQUEST_KEY_FINISH,
                batchId = item.id,
                batchCode = item.code,
                title = getString(R.string.olah_confirm_finish_title),
                message = getString(R.string.olah_confirm_finish_message, item.code),
                positiveText = getString(R.string.olah_confirm_finish_positive),
                negativeText = getString(R.string.olah_confirm_finish_negative)
            ).show(supportFragmentManager, OlahConfirmDialogFragment.TAG)
        }
    }

    private fun onRecordResultClicked(item: BatchListItem) {
        if (supportFragmentManager.findFragmentByTag(CatatHasilSheetFragment.TAG) == null) {
            CatatHasilSheetFragment.newInstance(item.id, item.code)
                .show(supportFragmentManager, CatatHasilSheetFragment.TAG)
        }
    }

    private fun onPublishBatchClicked(item: BatchListItem) {
        if (supportFragmentManager.findFragmentByTag(OlahConfirmDialogFragment.TAG) == null) {
            OlahConfirmDialogFragment.newInstance(
                requestKey = OlahConfirmDialogFragment.REQUEST_KEY_PUBLISH,
                batchId = item.id,
                batchCode = item.code,
                title = getString(R.string.olah_confirm_publish_title, item.code),
                message = getString(R.string.olah_confirm_publish_message),
                positiveText = getString(R.string.olah_confirm_publish_positive),
                negativeText = getString(R.string.olah_confirm_publish_negative)
            ).show(supportFragmentManager, OlahConfirmDialogFragment.TAG)
        }
    }

    class EmptyBatchAdapter(
        private val title: String,
        private val subtitle: String
    ) : RecyclerView.Adapter<EmptyBatchAdapter.ViewHolder>() {

        private var isVisible: Boolean = false

        fun setVisible(visible: Boolean) {
            if (isVisible != visible) {
                isVisible = visible
                notifyDataSetChanged()
            }
        }

        override fun getItemCount(): Int = if (isVisible) 1 else 0

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ViewEmptyStateBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(title, subtitle)
        }

        class ViewHolder(private val binding: ViewEmptyStateBinding) : RecyclerView.ViewHolder(binding.root) {
            fun bind(title: String, subtitle: String) {
                binding.tvEmptyTitle.text = title
                binding.tvEmptySubtitle.text = subtitle
            }
        }
    }

    companion object {
        const val EXTRA_TARGET_TAB = "extra_target_tab"
    }
}
