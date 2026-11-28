package com.example.sipolahmobile.ui.feature.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.databinding.ActivityLoginBinding
import com.example.sipolahmobile.ui.feature.beranda.BerandaActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val authRepo = (application as SipOlahApp).container.authRepository

        fun validateInputs() {
            val u = binding.etUsername.text?.toString()?.trim().orEmpty()
            val p = binding.etPassword.text?.toString().orEmpty()
            binding.btnLogin.isEnabled = u.isNotEmpty() && p.isNotEmpty()
            binding.tvError.visibility = View.GONE
        }

        binding.etUsername.doAfterTextChanged { validateInputs() }
        binding.etPassword.doAfterTextChanged { validateInputs() }

        validateInputs()

        binding.btnLogin.setOnClickListener {
            val u = binding.etUsername.text?.toString()?.trim().orEmpty()
            val p = binding.etPassword.text?.toString().orEmpty()

            binding.btnLogin.isEnabled = false
            lifecycleScope.launch {
                val success = authRepo.login(u, p)
                if (success) {
                    val intent = Intent(this@LoginActivity, BerandaActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                } else {
                    binding.tvError.visibility = View.VISIBLE
                    binding.etPassword.text?.clear()
                    binding.btnLogin.isEnabled = true
                }
            }
        }
    }
}
