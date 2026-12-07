package com.example.sipolahmobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StatusOperasionalDto(
    val status: String,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class UpdateStatusOperasionalRequest(
    val status: String
)

data class LaravelPageDto<T>(
    @SerializedName("current_page") val currentPage: Int = 1,
    @SerializedName("last_page") val lastPage: Int = 1,
    val data: List<T> = emptyList()
)

data class MetaDto(
    val page: Int = 1,
    val limit: Int = 10,
    @SerializedName("total_data") val totalData: Int = 0,
    @SerializedName("total_page") val totalPage: Int = 1
)

data class ApiListResponse<T>(
    val status: Any? = null,
    val message: String? = null,
    val data: List<T>? = null,
    val meta: MetaDto? = null
)

data class JenisSampahDto(
    @SerializedName("id_jenis_sampah") val idJenisSampah: Long,
    @SerializedName("nama_sampah") val namaSampah: String,
    @SerializedName("satuan_massa") val satuanMassa: String,
    @SerializedName("tarif_jasa_pengelolaan") val tarifJasaPengelolaan: Double
)

data class JenisSampahRequest(
    @SerializedName("nama_sampah") val namaSampah: String,
    @SerializedName("satuan_massa") val satuanMassa: String,
    @SerializedName("tarif_jasa_pengelolaan") val tarifJasaPengelolaan: Long
)

data class JenisOlahanDto(
    @SerializedName("id_jenis_olahan") val idJenisOlahan: Long,
    @SerializedName("nama_olahan") val namaOlahan: String,
    @SerializedName("tarif_nilai_olahan") val tarifNilaiOlahan: Double,
    val deskripsi: String? = null,
    @SerializedName("satuan_massa") val satuanMassa: String
)

data class JenisOlahanRequest(
    @SerializedName("nama_olahan") val namaOlahan: String,
    @SerializedName("tarif_nilai_olahan") val tarifNilaiOlahan: Long,
    val deskripsi: String? = null,
    @SerializedName("satuan_massa") val satuanMassa: String
)

data class KomposisiDto(
    @SerializedName("id_komposisi") val idKomposisi: Long,
    @SerializedName("id_jenis_olahan") val idJenisOlahan: Long,
    @SerializedName("id_jenis_sampah") val idJenisSampah: Long
)

data class StoreKomposisiRequest(
    @SerializedName("id_jenis_sampah") val idJenisSampah: Long
)

data class PicPengolahDto(
    @SerializedName("id_pic") val idPic: Long,
    val nama: String,
    @SerializedName("nomor_wa") val nomorWa: String,
    val status: String? = null
)

data class PicPengolahRequest(
    val nama: String,
    @SerializedName("nomor_wa") val nomorWa: String
)

data class WargaDto(
    @SerializedName("id_warga") val idWarga: Long,
    val nama: String,
    @SerializedName("nomor_wa") val nomorWa: String,
    val status: String? = null
)

data class WargaRequest(
    val nama: String,
    @SerializedName("nomor_wa") val nomorWa: String
)
