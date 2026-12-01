package com.example.sipolahmobile.ui.feature.kumpul

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sipolahmobile.R
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.databinding.ActivityKumpulBinding
import com.example.sipolahmobile.databinding.ViewTabBadgeBinding
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.ui.base.BaseTabActivity
import com.example.sipolahmobile.ui.feature.antrian.AntrianBaruActivity
import com.example.sipolahmobile.ui.feature.pengaturan.PengaturanActivity
import com.example.sipolahmobile.ui.feature.pilah.PilahActivity
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class KumpulActivity : BaseTabActivity<ActivityKumpulBinding>() {

    override val currentTabId: Int = R.id.nav_kumpul

    private lateinit var depositAdapter: DepositAdapter

    private val viewModel: KumpulViewModel by viewModels {
        val repo = (application as SipOlahApp).container.depositRepository
        object : AbstractSavedStateViewModelFactory(this, null) {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(key: String, modelClass: Class<T>, handle: SavedStateHandle): T {
                return KumpulViewModel(repo, handle) as T
            }
        }
    }

    override fun inflateBinding(inflater: LayoutInflater, container: ViewGroup): ActivityKumpulBinding {
        return ActivityKumpulBinding.inflate(inflater, container, false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Header
        binding.header.tvHeaderCaption.text = "Kelola setoran warga"
        binding.header.tvHeaderTitle.text = "Kumpul Sampah"
        binding.header.tvAvatarInitials.text = "AD"
        binding.header.layoutAvatar.setOnClickListener {
            val intent = Intent(this, PengaturanActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            }
            startActivity(intent)
        }

        // 2. Adapter & RecyclerView
        depositAdapter = DepositAdapter(
            onPrimaryClick = { item ->
                when (item.status) {
                    DepositStatus.MENUNGGU_PILAH -> {
                        // Lanjut Pilah
                        val intent = Intent(this, PilahActivity::class.java).apply {
                            putExtra(PilahActivity.EXTRA_DEPOSIT_ID, item.id)
                        }
                        startActivity(intent)
                    }
                    DepositStatus.MENUNGGU_BAYAR -> {
                        // Buka Dialog Tandai Lunas
                        val dialog = TandaiLunasDialogFragment.newInstance(
                            depositId = item.id,
                            code = item.code,
                            residentName = item.residentName,
                            totalCost = item.totalCost
                        )
                        dialog.show(supportFragmentManager, TandaiLunasDialogFragment.TAG)
                    }
                    DepositStatus.SELESAI -> {
                        // No primary action for selesai
                    }
                }
            },
            onViewClick = { item ->
                // Show nota detail dialog for BAYAR & SELESAI
                val dialog = LihatNotaDialogFragment.newInstance(item.id)
                dialog.show(supportFragmentManager, LihatNotaDialogFragment.TAG)
            },
            onCancelClick = { item ->
                // Show confirmation before cancelling
                val message = "Antrian ${item.code} atas nama ${item.residentName} akan dihapus. Lanjutkan?"
                val confirm = ConfirmDialogFragment(message) {
                    viewModel.cancelDeposit(item.id)
                    Snackbar.make(binding.root, "Antrian dibatalkan", Snackbar.LENGTH_SHORT).show()
                }
                confirm.show(supportFragmentManager, ConfirmDialogFragment.TAG)
            }
        )

        // LoadMoreAdapter will be appended after DepositAdapter
        val loadMoreAdapter = LoadMoreAdapter { viewModel.loadMore() }
        val concatAdapter = androidx.recyclerview.widget.ConcatAdapter(depositAdapter, loadMoreAdapter)
        binding.rvDeposits.layoutManager = LinearLayoutManager(this)
        binding.rvDeposits.adapter = concatAdapter

        // 3. Setup Custom TabLayout
        setupTabs()

        // 4. Observasi Data List & Badge
        observeViewModel()

        // 5. FAB Tambah Setoran
        binding.fabAdd.setOnClickListener {
            val intent = Intent(this, AntrianBaruActivity::class.java)
            startActivity(intent)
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
            val status = DepositStatus.valueOf(targetTabName)
            val tabIndex = when (status) {
                DepositStatus.MENUNGGU_PILAH -> 0
                DepositStatus.MENUNGGU_BAYAR -> 1
                DepositStatus.SELESAI -> 2
            }
            binding.tabLayout.getTabAt(tabIndex)?.select()
            viewModel.selectTab(status)
        }
        val message = intent?.getStringExtra(EXTRA_SNACKBAR_MESSAGE)
        if (!message.isNullOrEmpty()) {
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun setupTabs() {
        val tabTitles = listOf("Menunggu Pilah", "Menunggu Bayar", "Selesai", "Semua")

        for (i in tabTitles.indices) {
            val tab = binding.tabLayout.newTab()
            val customView = ViewTabBadgeBinding.inflate(layoutInflater)
            customView.tvTabLabel.text = tabTitles[i]
            if (i == 3) {
                // Tab Semua tanpa badge bulat
                customView.tvTabBadge.visibility = View.GONE
            }
            tab.customView = customView.root
            binding.tabLayout.addTab(tab)
        }

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.let { updateTabAppearance(it, isSelected = true) }
                val targetStatus = when (tab?.position) {
                    0 -> DepositStatus.MENUNGGU_PILAH
                    1 -> DepositStatus.MENUNGGU_BAYAR
                    2 -> DepositStatus.SELESAI
                    else -> null
                }
                viewModel.selectTab(targetStatus)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
                tab?.let { updateTabAppearance(it, isSelected = false) }
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // Sinkronisasi tab awal dari state ViewModel
        val currentSelected = viewModel.selectedStatus.value
        val initialIndex = when (currentSelected) {
            DepositStatus.MENUNGGU_PILAH.name -> 0
            DepositStatus.MENUNGGU_BAYAR.name -> 1
            DepositStatus.SELESAI.name -> 2
            else -> 3
        }
        binding.tabLayout.getTabAt(initialIndex)?.let { tab ->
            tab.select()
            updateTabAppearance(tab, isSelected = true)
        }
    }

    private fun updateTabAppearance(tab: TabLayout.Tab, isSelected: Boolean) {
        val view = tab.customView ?: return
        val tvLabel = view.findViewById<TextView>(R.id.tvTabLabel)
        val tvBadge = view.findViewById<TextView>(R.id.tvTabBadge)

        if (isSelected) {
            tvLabel.setTextColor(ContextCompat.getColor(this, R.color.sip_primary))
            tvLabel.setTypeface(null, Typeface.BOLD)
            tvBadge?.setTextColor(ContextCompat.getColor(this, R.color.sip_primary))
        } else {
            tvLabel.setTextColor(ContextCompat.getColor(this, R.color.sip_text_primary))
            tvLabel.setTypeface(null, Typeface.NORMAL)
            tvBadge?.setTextColor(ContextCompat.getColor(this, R.color.sip_text_secondary))
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.deposits.collectLatest { list ->
                depositAdapter.submitList(list)
                // Show empty state when list is empty
                binding.emptyState.root.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        lifecycleScope.launch {
            viewModel.badgeCounts.collectLatest { counts ->
                updateBadgeCount(0, counts[DepositStatus.MENUNGGU_PILAH] ?: 0)
                updateBadgeCount(1, counts[DepositStatus.MENUNGGU_BAYAR] ?: 0)
                updateBadgeCount(2, counts[DepositStatus.SELESAI] ?: 0)
            }
        }
    }

    private fun updateBadgeCount(tabIndex: Int, count: Int) {
        val tab = binding.tabLayout.getTabAt(tabIndex) ?: return
        val view = tab.customView ?: return
        val tvBadge = view.findViewById<TextView>(R.id.tvTabBadge)
        tvBadge?.text = count.toString()
    }

    fun onConfirmMarkPaid(depositId: Long, code: String) {
        viewModel.markPaid(depositId)
        Snackbar.make(binding.root, "Nota $code ditandai lunas", Snackbar.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_TARGET_TAB = "extra_target_tab"
        const val EXTRA_SNACKBAR_MESSAGE = "extra_snackbar_message"
    }
}
