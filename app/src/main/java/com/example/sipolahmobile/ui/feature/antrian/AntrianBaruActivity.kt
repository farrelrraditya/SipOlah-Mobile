package com.example.sipolahmobile.ui.feature.antrian

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import com.example.sipolahmobile.R
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.data.repository.QueueResult
import com.example.sipolahmobile.databinding.ActivityAntrianBaruBinding
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.ui.feature.kumpul.ConfirmDialogFragment
import com.example.sipolahmobile.ui.feature.kumpul.KumpulActivity
import com.example.sipolahmobile.ui.feature.pilah.PilahActivity
import com.example.sipolahmobile.util.applyTopSystemBarInset
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AntrianBaruActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAntrianBaruBinding
    private lateinit var suggestionAdapter: ResidentSuggestionAdapter
    private var isUpdatingTextInternally = false

    private val viewModel: AntrianBaruViewModel by viewModels {
        val repo = (application as SipOlahApp).container.depositRepository
        object : AbstractSavedStateViewModelFactory(this, null) {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(key: String, modelClass: Class<T>, handle: SavedStateHandle): T {
                return AntrianBaruViewModel(repo, handle) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAntrianBaruBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.root.applyTopSystemBarInset()

        setupHeader()
        setupInputs()
        setupBackPress()
        observeViewModel()
    }

    private fun setupHeader() {
        binding.header.tvHeaderCaption.text = getString(R.string.antrian_header_caption)
        binding.header.tvHeaderTitle.text = getString(R.string.antrian_header_title)
        binding.header.layoutAvatar.visibility = View.GONE
        binding.header.btnBack.visibility = View.VISIBLE
        binding.header.btnBack.setOnClickListener { handleBackPress() }
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                handleBackPress()
            }
        })
    }

    private fun handleBackPress() {
        if (viewModel.isDirty) {
            val dialog = ConfirmDialogFragment(
                title = getString(R.string.antrian_dialog_discard_title),
                message = getString(R.string.antrian_dialog_discard_message),
                positiveText = getString(R.string.antrian_dialog_discard_positive),
                negativeText = getString(R.string.no)
            ) {
                finish()
            }
            dialog.show(supportFragmentManager, ConfirmDialogFragment.TAG)
        } else {
            finish()
        }
    }

    private fun setupInputs() {
        suggestionAdapter = ResidentSuggestionAdapter(this)
        binding.actName.setAdapter(suggestionAdapter)

        binding.actName.setOnItemClickListener { _, _, position, _ ->
            val selected = suggestionAdapter.getItem(position)
            if (selected != null) {
                isUpdatingTextInternally = true
                viewModel.onSuggestionSelected(selected)
                binding.actName.setText(selected.name)
                binding.actName.setSelection(selected.name.length)
                binding.etWhatsapp.setText(selected.whatsapp)
                isUpdatingTextInternally = false
            }
        }

        binding.actName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isUpdatingTextInternally) {
                    viewModel.onNameChanged(s?.toString() ?: "", isManualInput = true)
                }
                updateSubmitButtonState()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.actName.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.validateNameField()
            }
        }

        binding.etWhatsapp.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isUpdatingTextInternally) {
                    viewModel.onWhatsappChanged(s?.toString() ?: "", isManualInput = true)
                }
                updateSubmitButtonState()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.etWhatsapp.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.validateWhatsappField()
            }
        }

        binding.btnUseExisting.setOnClickListener {
            viewModel.useExistingConflictData()
            isUpdatingTextInternally = true
            binding.actName.setText(viewModel.name.value)
            binding.etWhatsapp.setText(viewModel.whatsapp.value)
            isUpdatingTextInternally = false
            updateSubmitButtonState()
        }

        binding.btnSubmit.setOnClickListener {
            viewModel.submit()
        }
    }

    private fun updateSubmitButtonState() {
        val enabled = viewModel.isSubmitEnabled
        binding.btnSubmit.isEnabled = enabled
        binding.btnSubmit.alpha = if (enabled) 1.0f else 0.4f
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.nameError.collectLatest { error ->
                binding.tilName.error = error
            }
        }

        lifecycleScope.launch {
            viewModel.whatsappError.collectLatest { error ->
                binding.tilWhatsapp.error = error
            }
        }

        lifecycleScope.launch {
            viewModel.suggestions.collectLatest { list ->
                suggestionAdapter.updateItems(list)
                if (list.isNotEmpty() && binding.actName.hasFocus()) {
                    binding.actName.showDropDown()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.isRegisteredResident.collectLatest { registered ->
                binding.tilName.helperText = if (registered) getString(R.string.antrian_helper_warga_terdaftar) else null
            }
        }

        lifecycleScope.launch {
            viewModel.phoneCheckResult.collectLatest { result ->
                when (result) {
                    is PhoneCheckResult.DifferentName -> {
                        binding.tilWhatsapp.error = getString(R.string.antrian_error_wa_conflict, result.resident.name)
                        binding.btnUseExisting.visibility = View.VISIBLE
                    }
                    is PhoneCheckResult.SameName -> {
                        binding.tilWhatsapp.helperText = getString(R.string.antrian_helper_warga_terdaftar)
                        binding.btnUseExisting.visibility = View.GONE
                    }
                    is PhoneCheckResult.None -> {
                        binding.btnUseExisting.visibility = View.GONE
                        if (binding.tilWhatsapp.error?.toString()?.startsWith("Nomor sudah terdaftar") == true) {
                            binding.tilWhatsapp.error = null
                        }
                    }
                }
                updateSubmitButtonState()
            }
        }

        lifecycleScope.launch {
            viewModel.isSaving.collectLatest { saving ->
                binding.progressBar.visibility = if (saving) View.VISIBLE else View.GONE
                binding.btnSubmit.text = if (saving) "" else getString(R.string.antrian_btn_simpan)
                binding.btnSubmit.isEnabled = !saving && viewModel.isSubmitEnabled
            }
        }

        lifecycleScope.launch {
            viewModel.queueResultEvent.collectLatest { result ->
                when (result) {
                    is QueueResult.Success -> {
                        val dialog = QueueSavedDialogFragment.newInstance(
                            name = result.residentName,
                            code = result.code,
                            depositId = result.depositId
                        )
                        dialog.show(supportFragmentManager, QueueSavedDialogFragment.TAG)
                    }
                    is QueueResult.Conflict -> {
                        binding.tilWhatsapp.error = getString(R.string.antrian_error_wa_conflict, result.registeredName)
                        binding.btnUseExisting.visibility = View.VISIBLE
                        updateSubmitButtonState()
                    }
                    is QueueResult.InvalidInput -> {
                        Snackbar.make(binding.root, "Data input tidak valid", Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    fun onQueueDialogChoice(continueToPilah: Boolean, depositId: Long, code: String) {
        if (continueToPilah) {
            val intent = Intent(this, PilahActivity::class.java).apply {
                putExtra(PilahActivity.EXTRA_DEPOSIT_ID, depositId)
            }
            startActivity(intent)
            finish()
        } else {
            val intent = Intent(this, KumpulActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                putExtra(KumpulActivity.EXTRA_TARGET_TAB, DepositStatus.MENUNGGU_PILAH.name)
                putExtra(KumpulActivity.EXTRA_SNACKBAR_MESSAGE, getString(R.string.antrian_msg_saved_success, code))
            }
            startActivity(intent)
            finish()
        }
    }
}
