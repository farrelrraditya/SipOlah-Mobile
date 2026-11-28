package com.example.sipolahmobile.ui.feature

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.sipolahmobile.databinding.ActivityComponentCatalogBinding
/**
 * Layar katalog komponen khusus debug (sesuai Fokus 0.3 PRD Tahap 1)
 * Menampilkan seluruh button, card, header, status card, input, dan empty state.
 */
class ComponentCatalogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComponentCatalogBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComponentCatalogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.viewHeader.tvHeaderCaption.text = "Katalog Komponen Debug"
        binding.viewHeader.tvHeaderTitle.text = "Design System"
        binding.viewHeader.tvAvatarInitials.text = "AD"
    }
}
