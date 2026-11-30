package com.example.sipolahmobile.domain.model

enum class DepositStatus {
    MENUNGGU_PILAH,
    MENUNGGU_BAYAR,
    SELESAI
}

enum class BatchStatus {
    DIOLAH,
    SELESAI
}

enum class ResultState {
    BELUM_DICATAT,
    DICATAT,
    DIPUBLIKASIKAN
}

enum class OlahTab {
    SEDANG_DIOLAH,
    RIWAYAT,
    HASIL
}

enum class Period {
    HARI,
    MINGGU,
    BULAN
}

