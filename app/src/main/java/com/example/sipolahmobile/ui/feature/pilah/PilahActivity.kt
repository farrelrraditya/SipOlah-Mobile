package com.example.sipolahmobile.ui.feature.pilah

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import com.example.sipolahmobile.R
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.data.local.entity.WasteTypeEntity
import com.example.sipolahmobile.databinding.ActivityPilahBinding
import com.example.sipolahmobile.databinding.ItemPilahRowBinding
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.ui.feature.kumpul.ConfirmDialogFragment
import com.example.sipolahmobile.ui.feature.kumpul.KumpulActivity
import com.example.sipolahmobile.util.Initials
import com.example.sipolahmobile.util.RupiahFormat
import com.example.sipolahmobile.util.WhatsappValidator
import com.example.sipolahmobile.util.applyTopSystemBarInset
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PilahActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPilahBinding
    private var depositId: Long = -1L

    private val viewModel: PilahViewModel by viewModels {
        val repo = (application as SipOlahApp).container.depositRepository
        object : AbstractSavedStateViewModelFactory(this, null) {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(key: String, modelClass: Class<T>, handle: SavedStateHandle): T {
                return PilahViewModel(depositId, repo, handle) as T
            }
        }
    }

    // Cache item bindings by rowId
    private val rowBindings = mutableMapOf<Long, ItemPilahRowBinding>()
    private var renderedRowIds: List<Long> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPilahBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.root.applyTopSystemBarInset()

        depositId = intent.getLongExtra(EXTRA_DEPOSIT_ID, -1L)
        if (depositId == -1L) {
            finish()
            return
        }

        setupHeader()
        setupBackPress()
        setupActions()
        observeViewModel()
    }

    private fun setupHeader() {
        binding.header.btnBack.visibility = View.VISIBLE
        binding.header.layoutAvatar.visibility = View.GONE
        binding.header.tvHeaderTitle.text = getString(R.string.pilah_header_title)
        binding.header.btnBack.setOnClickListener {
            handleBackPress()
        }
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                handleBackPress()
            }
        })
    }

    private fun handleBackPress() {
        if (viewModel.isDirty.value) {
            val dialog = ConfirmDialogFragment(
                title = getString(R.string.pilah_dialog_discard_title),
                message = getString(R.string.pilah_dialog_discard_message),
                positiveText = getString(R.string.pilah_dialog_discard_positive),
                negativeText = getString(R.string.pilah_dialog_discard_negative)
            ) {
                finish()
            }
            dialog.show(supportFragmentManager, ConfirmDialogFragment.TAG)
        } else {
            finish()
        }
    }

    private fun setupActions() {
        binding.btnAddRow.setOnClickListener {
            viewModel.addRow()
        }

        binding.btnFinish.setOnClickListener {
            viewModel.submit()
        }
    }

    private fun observeViewModel() {
        // Observasi header deposit
        lifecycleScope.launch {
            viewModel.depositHeader.collectLatest { header ->
                if (header != null) {
                    binding.header.tvHeaderCaption.text = header.code
                    binding.residentCard.tvResidentName.text = header.residentName
                    binding.residentCard.tvResidentPhone.text = WhatsappValidator.formatDisplay(header.whatsapp)
                    binding.residentCard.tvAvatarInitials.text = Initials.of(header.residentName)
                }
            }
        }

        // Observasi status tidak ditemukan atau sudah diproses
        lifecycleScope.launch {
            viewModel.isNotFoundOrProcessed.collectLatest {
                Snackbar.make(binding.root, getString(R.string.pilah_msg_already_processed), Snackbar.LENGTH_SHORT).show()
                binding.root.postDelayed({ finish() }, 500)
            }
        }

        // Observasi baris-baris sampah
        lifecycleScope.launch {
            viewModel.rows.collectLatest { rowList ->
                renderRows(rowList)
                binding.tvRowCount.text = getString(R.string.pilah_format_n_baris, rowList.size)
                binding.totalBiayaCard.tvWasteTypeCount.text = getString(R.string.pilah_format_n_jenis_sampah, rowList.size)
            }
        }

        // Observasi tombol tambah baris
        lifecycleScope.launch {
            viewModel.canAddRow.collectLatest { canAdd ->
                binding.btnAddRow.isEnabled = canAdd
                binding.btnAddRow.alpha = if (canAdd) 1.0f else 0.4f
            }
        }

        // Observasi total biaya
        lifecycleScope.launch {
            viewModel.totalCost.collectLatest { cost ->
                binding.totalBiayaCard.tvTotalCost.text = RupiahFormat.format(cost)
            }
        }

        // Observasi kondisi aktif tombol simpan
        lifecycleScope.launch {
            viewModel.isSubmitEnabled.collectLatest { isEnabled ->
                binding.btnFinish.isEnabled = isEnabled
                binding.btnFinish.alpha = if (isEnabled) 1.0f else 0.4f
            }
        }

        // Observasi status simpan / loading
        lifecycleScope.launch {
            viewModel.isSaving.collectLatest { saving ->
                binding.progressBar.visibility = if (saving) View.VISIBLE else View.GONE
                binding.btnFinish.text = if (saving) "" else getString(R.string.pilah_btn_tandai_selesai)
                binding.btnFinish.isEnabled = !saving && viewModel.isSubmitEnabled.value
            }
        }

        // Observasi hasil sukses simpan
        lifecycleScope.launch {
            viewModel.finishSuccessEvent.collectLatest {
                val intent = Intent(this@PilahActivity, KumpulActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    putExtra(KumpulActivity.EXTRA_TARGET_TAB, DepositStatus.MENUNGGU_BAYAR.name)
                    putExtra(KumpulActivity.EXTRA_SNACKBAR_MESSAGE, getString(R.string.pilah_msg_success))
                }
                startActivity(intent)
                finish()
            }
        }

        // Observasi pesan error toast
        lifecycleScope.launch {
            viewModel.errorToastEvent.collectLatest { msg ->
                Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun renderRows(rowList: List<PilahRowUiState>) {
        val newRowIds = rowList.map { it.rowId }
        val structureChanged = newRowIds != renderedRowIds

        if (structureChanged) {
            binding.containerRows.removeAllViews()
            rowBindings.clear()

            rowList.forEachIndexed { index, row ->
                val rowBinding = ItemPilahRowBinding.inflate(
                    LayoutInflater.from(this),
                    binding.containerRows,
                    false
                )
                setupRowView(rowBinding, row, index, rowList.size)
                binding.containerRows.addView(rowBinding.root)
                rowBindings[row.rowId] = rowBinding
            }
            renderedRowIds = newRowIds
        } else {
            // Struktur sama, cukup perbarui nilai baris, error, dan badge
            rowList.forEachIndexed { index, row ->
                val rowBinding = rowBindings[row.rowId] ?: return@forEachIndexed
                rowBinding.tvRowIndex.text = (index + 1).toString()
                rowBinding.tvLineValue.text = RupiahFormat.format(row.lineValue)
                rowBinding.tilWeight.error = row.weightError
                rowBinding.btnDeleteRow.visibility = if (rowList.size > 1) View.VISIBLE else View.GONE

                // Perbarui opsi dropdown agar tidak bentrok dengan baris lain
                updateDropdownAdapter(rowBinding, row)
            }
        }
    }

    private fun setupRowView(
        rowBinding: ItemPilahRowBinding,
        row: PilahRowUiState,
        index: Int,
        totalRows: Int
    ) {
        // Nomor badge
        rowBinding.tvRowIndex.text = (index + 1).toString()

        // Dropdown jenis sampah
        updateDropdownAdapter(rowBinding, row)

        // Nilai baris
        rowBinding.tvLineValue.text = RupiahFormat.format(row.lineValue)

        // Berat text & text watcher
        if (rowBinding.etWeight.text.toString() != row.weightText) {
            rowBinding.etWeight.setText(row.weightText)
        }

        rowBinding.etWeight.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val newText = s?.toString().orEmpty()
                viewModel.updateWeightText(row.rowId, newText)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Validasi saat kehilangan fokus
        rowBinding.etWeight.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.validateWeightField(row.rowId)
            }
        }

        rowBinding.tilWeight.error = row.weightError

        // Tombol hapus baris
        rowBinding.btnDeleteRow.visibility = if (totalRows > 1) View.VISIBLE else View.GONE
        rowBinding.btnDeleteRow.setOnClickListener {
            viewModel.removeRow(row.rowId)
        }
    }

    private fun updateDropdownAdapter(rowBinding: ItemPilahRowBinding, row: PilahRowUiState) {
        val availableTypes = viewModel.getAvailableTypesForRow(row.rowId)
        val typeNames = availableTypes.map { it.name }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            typeNames
        )
        rowBinding.actWasteType.setAdapter(adapter)

        val selectedName = availableTypes.firstOrNull { it.id == row.wasteTypeId }?.name.orEmpty()
        if (rowBinding.actWasteType.text.toString() != selectedName) {
            rowBinding.actWasteType.setText(selectedName, false)
        }

        rowBinding.actWasteType.setOnItemClickListener { _, _, position, _ ->
            if (position in availableTypes.indices) {
                val selectedType = availableTypes[position]
                viewModel.updateWasteType(row.rowId, selectedType.id)
            }
        }
    }

    companion object {
        const val EXTRA_DEPOSIT_ID = "EXTRA_DEPOSIT_ID"
    }
}
