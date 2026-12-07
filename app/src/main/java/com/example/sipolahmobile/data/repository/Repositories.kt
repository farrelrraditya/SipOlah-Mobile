package com.example.sipolahmobile.data.repository

import android.content.Context
import com.example.sipolahmobile.data.local.dao.AdminUserDao
import com.example.sipolahmobile.data.local.dao.AppSettingDao
import com.example.sipolahmobile.data.local.dao.PicDao
import com.example.sipolahmobile.data.local.dao.ProcessingTypeDao
import com.example.sipolahmobile.data.local.dao.ResidentDao
import com.example.sipolahmobile.data.local.dao.WasteTypeDao
import com.example.sipolahmobile.data.local.entity.AdminUserEntity
import com.example.sipolahmobile.data.local.entity.AppSettingEntity
import com.example.sipolahmobile.data.local.entity.PicEntity
import com.example.sipolahmobile.data.local.entity.ProcessingCompositionEntity
import com.example.sipolahmobile.data.local.entity.ProcessingTypeEntity
import com.example.sipolahmobile.data.local.entity.ResidentEntity
import com.example.sipolahmobile.data.local.entity.WasteTypeEntity
import com.example.sipolahmobile.data.local.prefs.SessionManager
import com.example.sipolahmobile.data.remote.SipOlahApiService
import com.example.sipolahmobile.data.remote.dto.AdminDto
import com.example.sipolahmobile.data.remote.dto.ApiErrorParser
import com.example.sipolahmobile.data.remote.dto.ChangePasswordRequest
import com.example.sipolahmobile.data.remote.dto.JenisOlahanRequest
import com.example.sipolahmobile.data.remote.dto.JenisSampahRequest
import com.example.sipolahmobile.data.remote.dto.LoginRequest
import com.example.sipolahmobile.data.remote.dto.PicPengolahRequest
import com.example.sipolahmobile.data.remote.dto.StoreKomposisiRequest
import com.example.sipolahmobile.data.remote.dto.UpdateStatusOperasionalRequest
import com.example.sipolahmobile.util.NetworkUtils
import com.example.sipolahmobile.util.WhatsappValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AuthRepository(
    private val adminDao: AdminUserDao,
    private val sessionManager: SessionManager,
    private val apiService: SipOlahApiService,
    private val appContext: Context
) {
    suspend fun login(username: String, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.login(
                LoginRequest(
                    username = username.trim(),
                    password = password,
                    deviceName = "android"
                )
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                sessionManager.setLoggedIn(
                    loggedIn = true,
                    username = data.admin.username,
                    token = data.token
                )
                adminDao.replaceProfile(data.admin.toEntity())
                Result.success(Unit)
            } else {
                val msg = ApiErrorParser.parseMessage(response, "Username atau password salah")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi & alamat server."))
        }
    }

    suspend fun refreshProfile() = withContext(Dispatchers.IO) {
        if (!sessionManager.isLoggedIn() || sessionManager.getAuthToken().isNullOrBlank()) {
            return@withContext
        }
        try {
            val response = apiService.getMe()
            val admin = response.body()?.data
            if (response.isSuccessful && admin != null) {
                adminDao.replaceProfile(admin.toEntity())
            } else if (response.code() == 401) {
                sessionManager.clear()
            }
        } catch (_: Exception) {
            // Abaikan saat offline sementara; data lokal di Room tetap dipakai
        }
    }

    suspend fun changePassword(oldPass: String, newPass: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!NetworkUtils.isOnline(appContext)) {
            return@withContext Result.failure(Exception("Tidak ada koneksi internet. Gagal terhubung ke server."))
        }
        try {
            val response = apiService.changePassword(
                ChangePasswordRequest(
                    passwordLama = oldPass,
                    passwordBaru = newPass,
                    konfirmasiPasswordBaru = newPass
                )
            )
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val msg = ApiErrorParser.parseMessage(response, "Gagal mengubah password")
                Result.failure(Exception(msg))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server database. Pastikan server aktif dan coba lagi."))
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        runCatching { apiService.logout() }
        sessionManager.clear()
    }

    fun getProfileFlow() = adminDao.getProfileFlow()

    private fun AdminDto.toEntity(): AdminUserEntity {
        val roleText = when (role.lowercase()) {
            "super_admin" -> "Super Admin"
            "admin" -> "Petugas Bank Sampah"
            else -> role
        }
        return AdminUserEntity(
            id = idAdmin,
            username = username,
            passwordHash = "",
            passwordSalt = "",
            displayName = nama,
            roleLabel = roleText,
            email = "$username@sumberarum.desa.id"
        )
    }
}

class SettingRepository(
    private val settingDao: AppSettingDao,
    private val apiService: SipOlahApiService,
    private val appContext: Context
) {
    fun isOpenFlow(): Flow<Boolean> = settingDao.observeValue("is_open").map { it == "true" }

    suspend fun syncStatus(): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getStatusOperasional()
            val statusStr = response.body()?.data?.status
            if (response.isSuccessful && statusStr != null) {
                val isOpen = statusStr.equals("buka", ignoreCase = true)
                settingDao.setValue(AppSettingEntity("is_open", isOpen.toString()))
                true
            } else {
                false
            }
        } catch (_: Exception) {
            // Tetap pakai cache Room saat offline
            false
        }
    }

    suspend fun setOpen(isOpen: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        if (!NetworkUtils.isOnline(appContext)) {
            return@withContext Result.failure(Exception("Tidak ada koneksi internet. Gagal terhubung ke server."))
        }
        try {
            val statusStr = if (isOpen) "buka" else "tutup"
            val response = apiService.updateStatusOperasional(UpdateStatusOperasionalRequest(statusStr))
            if (response.isSuccessful) {
                settingDao.setValue(AppSettingEntity("is_open", isOpen.toString()))
                Result.success(Unit)
            } else {
                Result.failure(Exception(ApiErrorParser.parseMessage(response, "Gagal memperbarui status")))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server database. Pastikan server aktif."))
        }
    }
}

class MasterRepository(
    private val wasteDao: WasteTypeDao,
    private val procDao: ProcessingTypeDao,
    private val picDao: PicDao,
    private val residentDao: ResidentDao,
    private val apiService: SipOlahApiService,
    private val appContext: Context
) {
    fun getActiveWasteTypes() = wasteDao.getActiveFlow()
    fun countWasteTypes() = wasteDao.countActiveFlow()

    suspend fun syncAllMaster() {
        syncWasteTypes()
        syncProcessingTypes()
        syncPic()
        syncResidents()
    }

    suspend fun syncWasteTypes() = withContext(Dispatchers.IO) {
        try {
            val collected = mutableListOf<WasteTypeEntity>()
            var page = 1
            var lastPage = 1
            val now = System.currentTimeMillis()
            do {
                val response = apiService.getJenisSampah(page = page, limit = 10)
                val pageData = response.body()?.data
                if (!response.isSuccessful || pageData == null) break
                lastPage = pageData.lastPage
                collected += pageData.data.map {
                    WasteTypeEntity(
                        id = it.idJenisSampah,
                        name = it.namaSampah,
                        unit = it.satuanMassa,
                        tariffPerUnit = it.tarifJasaPengelolaan.toLong(),
                        isActive = true,
                        createdAt = now
                    )
                }
                page++
            } while (page <= lastPage)

            if (collected.isNotEmpty()) {
                wasteDao.upsertAll(collected)
                wasteDao.deactivateMissing(collected.map { it.id })
            } else {
                wasteDao.deactivateAll()
            }
        } catch (_: Exception) {
            // Offline fallback: tetap pakai cache Room
        }
    }

    suspend fun addWasteType(name: String, unit: String, tariff: Long): Result<Unit> = withContext(Dispatchers.IO) {
        val trimmedName = name.trim()
        val existing = wasteDao.getByName(trimmedName)
        if (existing != null && existing.isActive) {
            return@withContext Result.failure(Exception("Nama jenis sampah sudah ada"))
        }
        if (!NetworkUtils.isOnline(appContext)) {
            return@withContext Result.failure(Exception("Tidak ada koneksi internet. Tidak dapat menambah jenis sampah."))
        }
        try {
            val response = apiService.createJenisSampah(
                JenisSampahRequest(
                    namaSampah = trimmedName,
                    satuanMassa = unit,
                    tarifJasaPengelolaan = tariff
                )
            )
            val created = response.body()?.data
            if (response.isSuccessful && created != null) {
                wasteDao.upsert(
                    WasteTypeEntity(
                        id = created.idJenisSampah,
                        name = created.namaSampah,
                        unit = created.satuanMassa,
                        tariffPerUnit = created.tarifJasaPengelolaan.toLong(),
                        isActive = true,
                        createdAt = System.currentTimeMillis()
                    )
                )
                Result.success(Unit)
            } else {
                Result.failure(Exception(ApiErrorParser.parseMessage(response, "Gagal menambah jenis sampah")))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Gagal terhubung ke server"))
        }
    }

    suspend fun updateTariff(id: Long, newTariff: Long): Result<Unit> = withContext(Dispatchers.IO) {
        if (!NetworkUtils.isOnline(appContext)) {
            return@withContext Result.failure(Exception("Tidak ada koneksi internet. Tidak dapat memperbarui tarif."))
        }
        try {
            val existing = wasteDao.getById(id)
                ?: return@withContext Result.failure(Exception("Jenis sampah tidak ditemukan"))
            val response = apiService.updateJenisSampah(
                id = id,
                body = JenisSampahRequest(
                    namaSampah = existing.name,
                    satuanMassa = existing.unit,
                    tarifJasaPengelolaan = newTariff
                )
            )
            if (response.isSuccessful) {
                wasteDao.updateTariff(id, newTariff)
                Result.success(Unit)
            } else {
                Result.failure(Exception(ApiErrorParser.parseMessage(response, "Gagal memperbarui tarif")))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Gagal terhubung ke server"))
        }
    }

    fun getAllProcessingTypes() = procDao.getAllFlow()
    fun countProcessingTypes() = procDao.countFlow()

    suspend fun syncProcessingTypes() = withContext(Dispatchers.IO) {
        try {
            val collected = mutableListOf<ProcessingTypeEntity>()
            var page = 1
            var lastPage = 1
            do {
                val response = apiService.getJenisOlahan(page = page, limit = 10)
                val pageData = response.body()?.data
                if (!response.isSuccessful || pageData == null) break
                lastPage = pageData.lastPage
                collected += pageData.data.map {
                    ProcessingTypeEntity(
                        id = it.idJenisOlahan,
                        name = it.namaOlahan,
                        unit = it.satuanMassa,
                        valuePerUnit = it.tarifNilaiOlahan.toLong(),
                        description = it.deskripsi.orEmpty()
                    )
                }
                page++
            } while (page <= lastPage)

            if (collected.isNotEmpty()) {
                val activeIds = collected.map { it.id }
                procDao.upsertAll(collected)
                runCatching {
                    procDao.deleteMissingCompositions(activeIds)
                    procDao.deleteMissing(activeIds)
                }
                collected.forEach { proc ->
                    val compRes = apiService.getKomposisi(proc.id)
                    val compList = compRes.body()?.data
                    if (compRes.isSuccessful && compList != null) {
                        procDao.deleteCompositions(proc.id)
                        procDao.insertCompositions(
                            compList.map {
                                ProcessingCompositionEntity(
                                    processingTypeId = proc.id,
                                    wasteTypeId = it.idJenisSampah
                                )
                            }
                        )
                    }
                }
            } else {
                runCatching {
                    procDao.deleteAllCompositions()
                    procDao.deleteAll()
                }
            }
        } catch (_: Exception) {
            // Offline fallback: tetap pakai cache Room
        }
    }

    suspend fun addProcessingType(
        name: String,
        unit: String,
        value: Long,
        desc: String,
        ingredientIds: List<Long>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val trimmedName = name.trim()
        if (procDao.getByName(trimmedName) != null) {
            return@withContext Result.failure(Exception("Nama jenis olahan sudah ada"))
        }
        if (!NetworkUtils.isOnline(appContext)) {
            return@withContext Result.failure(Exception("Tidak ada koneksi internet. Tidak dapat menambah jenis olahan."))
        }
        try {
            val response = apiService.createJenisOlahan(
                JenisOlahanRequest(
                    namaOlahan = trimmedName,
                    tarifNilaiOlahan = value,
                    deskripsi = desc.ifBlank { null },
                    satuanMassa = unit
                )
            )
            val created = response.body()?.data
            if (response.isSuccessful && created != null) {
                val typeId = created.idJenisOlahan
                ingredientIds.forEach { wasteId ->
                    apiService.addKomposisi(typeId, StoreKomposisiRequest(wasteId))
                }
                procDao.upsert(
                    ProcessingTypeEntity(
                        id = typeId,
                        name = created.namaOlahan,
                        unit = created.satuanMassa,
                        valuePerUnit = created.tarifNilaiOlahan.toLong(),
                        description = created.deskripsi.orEmpty()
                    )
                )
                procDao.deleteCompositions(typeId)
                procDao.insertCompositions(
                    ingredientIds.map { ProcessingCompositionEntity(processingTypeId = typeId, wasteTypeId = it) }
                )
                Result.success(Unit)
            } else {
                Result.failure(Exception(ApiErrorParser.parseMessage(response, "Gagal menambah jenis olahan")))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Gagal terhubung ke server"))
        }
    }

    suspend fun updateProcessingType(
        id: Long,
        unit: String,
        value: Long,
        desc: String,
        ingredientIds: List<Long>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!NetworkUtils.isOnline(appContext)) {
            return@withContext Result.failure(Exception("Tidak ada koneksi internet. Tidak dapat memperbarui jenis olahan."))
        }
        try {
            val existing = procDao.getById(id)
                ?: return@withContext Result.failure(Exception("Jenis olahan tidak ditemukan"))
            val response = apiService.updateJenisOlahan(
                id = id,
                body = JenisOlahanRequest(
                    namaOlahan = existing.name,
                    tarifNilaiOlahan = value,
                    deskripsi = desc.ifBlank { null },
                    satuanMassa = unit
                )
            )
            if (!response.isSuccessful) {
                return@withContext Result.failure(
                    Exception(ApiErrorParser.parseMessage(response, "Gagal memperbarui jenis olahan"))
                )
            }

            // Sinkronkan komposisi di server
            val currentCompRes = apiService.getKomposisi(id)
            val currentComps = currentCompRes.body()?.data.orEmpty()
            val targetSet = ingredientIds.toSet()
            val currentWasteIds = currentComps.map { it.idJenisSampah }.toSet()

            currentComps.filter { it.idJenisSampah !in targetSet }.forEach { comp ->
                apiService.deleteKomposisi(id, comp.idKomposisi)
            }
            ingredientIds.filter { it !in currentWasteIds }.forEach { wasteId ->
                apiService.addKomposisi(id, StoreKomposisiRequest(wasteId))
            }

            procDao.update(id, value, unit, desc)
            procDao.deleteCompositions(id)
            procDao.insertCompositions(
                ingredientIds.map { ProcessingCompositionEntity(processingTypeId = id, wasteTypeId = it) }
            )
            Result.success(Unit)
        } catch (_: Exception) {
            Result.failure(Exception("Gagal terhubung ke server"))
        }
    }

    suspend fun getCompositionIds(typeId: Long) = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getKomposisi(typeId)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                procDao.deleteCompositions(typeId)
                procDao.insertCompositions(
                    data.map { ProcessingCompositionEntity(processingTypeId = typeId, wasteTypeId = it.idJenisSampah) }
                )
                return@withContext data.map { it.idJenisSampah }
            }
        } catch (_: Exception) {
            // Fallback ke Room lokal
        }
        procDao.getCompositionWasteTypeIds(typeId)
    }

    fun getAllPic() = picDao.getAllFlow()
    fun countPic() = picDao.countFlow()

    suspend fun syncPic() = withContext(Dispatchers.IO) {
        try {
            val collected = mutableListOf<PicEntity>()
            var page = 1
            var totalPage = 1
            do {
                val response = apiService.getPicPengolah(page = page, limit = 10)
                val body = response.body()
                if (!response.isSuccessful || body?.data == null) break
                totalPage = body.meta?.totalPage ?: 1
                collected += body.data.map {
                    PicEntity(
                        id = it.idPic,
                        name = it.nama,
                        whatsapp = it.nomorWa
                    )
                }
                page++
            } while (page <= totalPage)

            if (collected.isNotEmpty()) {
                picDao.upsertAll(collected)
                runCatching { picDao.deleteMissing(collected.map { it.id }) }
            } else {
                runCatching { picDao.deleteAll() }
            }
        } catch (_: Exception) {
            // Offline fallback: tetap pakai cache Room
        }
    }

    suspend fun addPic(name: String, whatsappNormalized: String): Result<Unit> = withContext(Dispatchers.IO) {
        val duplicatePhone = picDao.getAllList().any {
            WhatsappValidator.normalize(it.whatsapp) == whatsappNormalized
        }
        if (duplicatePhone) {
            return@withContext Result.failure(Exception("Nomor WhatsApp sudah terdaftar"))
        }
        if (!NetworkUtils.isOnline(appContext)) {
            return@withContext Result.failure(Exception("Tidak ada koneksi internet. Tidak dapat menambah PIC."))
        }
        try {
            val response = apiService.createPicPengolah(
                PicPengolahRequest(
                    nama = name.trim(),
                    nomorWa = whatsappNormalized
                )
            )
            val created = response.body()?.data
            if (response.isSuccessful && created != null) {
                picDao.upsert(
                    PicEntity(
                        id = created.idPic,
                        name = created.nama,
                        whatsapp = created.nomorWa
                    )
                )
                Result.success(Unit)
            } else {
                Result.failure(Exception(ApiErrorParser.parseMessage(response, "Gagal menambah PIC")))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Gagal terhubung ke server"))
        }
    }

    suspend fun syncResidents() = withContext(Dispatchers.IO) {
        try {
            val collected = mutableListOf<ResidentEntity>()
            var page = 1
            var totalPage = 1
            val now = System.currentTimeMillis()
            do {
                val response = apiService.getWarga(page = page, limit = 10)
                val body = response.body()
                if (!response.isSuccessful || body?.data == null) break
                totalPage = body.meta?.totalPage ?: 1
                collected += body.data.map {
                    ResidentEntity(
                        id = it.idWarga,
                        name = it.nama,
                        whatsapp = it.nomorWa,
                        createdAt = now
                    )
                }
                page++
            } while (page <= totalPage)

            if (collected.isNotEmpty()) {
                residentDao.upsertAll(collected)
                runCatching { residentDao.deleteMissing(collected.map { it.id }) }
            } else {
                runCatching { residentDao.deleteAll() }
            }
        } catch (_: Exception) {
            // Offline fallback
        }
    }
}
