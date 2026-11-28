package com.example.sipolahmobile.data.repository

import com.example.sipolahmobile.data.local.dao.AdminUserDao
import com.example.sipolahmobile.data.local.dao.AppSettingDao
import com.example.sipolahmobile.data.local.dao.PicDao
import com.example.sipolahmobile.data.local.dao.ProcessingTypeDao
import com.example.sipolahmobile.data.local.dao.WasteTypeDao
import com.example.sipolahmobile.data.local.entity.AppSettingEntity
import com.example.sipolahmobile.data.local.entity.PicEntity
import com.example.sipolahmobile.data.local.entity.ProcessingCompositionEntity
import com.example.sipolahmobile.data.local.entity.ProcessingTypeEntity
import com.example.sipolahmobile.data.local.entity.WasteTypeEntity
import com.example.sipolahmobile.data.local.prefs.SessionManager
import com.example.sipolahmobile.util.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AuthRepository(
    private val adminDao: AdminUserDao,
    private val sessionManager: SessionManager
) {
    suspend fun login(username: String, password: String): Boolean = withContext(Dispatchers.IO) {
        val user = adminDao.getByUsername(username.trim()) ?: return@withContext false
        val valid = PasswordHasher.verify(password, user.passwordSalt, user.passwordHash)
        if (valid) {
            sessionManager.setLoggedIn(true, user.username)
        }
        valid
    }

    suspend fun changePassword(oldPass: String, newPass: String): Result<Unit> = withContext(Dispatchers.IO) {
        val username = sessionManager.loggedInUsername() ?: "admin"
        val user = adminDao.getByUsername(username)
            ?: return@withContext Result.failure(Exception("Pengguna tidak ditemukan"))

        if (!PasswordHasher.verify(oldPass, user.passwordSalt, user.passwordHash)) {
            return@withContext Result.failure(Exception("Password lama salah"))
        }

        val newSalt = PasswordHasher.generateSalt()
        val newHash = PasswordHasher.hash(newPass, newSalt)
        adminDao.updatePassword(user.id, newHash, newSalt)
        Result.success(Unit)
    }

    fun logout() {
        sessionManager.clear()
    }

    fun getProfileFlow() = adminDao.getProfileFlow()
}

class SettingRepository(private val settingDao: AppSettingDao) {
    fun isOpenFlow(): Flow<Boolean> = settingDao.observeValue("is_open").map { it == "true" }

    suspend fun setOpen(isOpen: Boolean) = withContext(Dispatchers.IO) {
        settingDao.setValue(AppSettingEntity("is_open", isOpen.toString()))
    }
}

class MasterRepository(
    private val wasteDao: WasteTypeDao,
    private val procDao: ProcessingTypeDao,
    private val picDao: PicDao
) {
    fun getActiveWasteTypes() = wasteDao.getActiveFlow()
    fun countWasteTypes() = wasteDao.countActiveFlow()

    suspend fun addWasteType(name: String, unit: String, tariff: Long): Result<Unit> = withContext(Dispatchers.IO) {
        val existing = wasteDao.getByName(name.trim())
        if (existing != null) {
            return@withContext Result.failure(Exception("Jenis sampah sudah ada"))
        }
        wasteDao.insert(
            WasteTypeEntity(
                name = name.trim(),
                unit = unit,
                tariffPerUnit = tariff,
                createdAt = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    }

    suspend fun updateTariff(id: Long, newTariff: Long) = withContext(Dispatchers.IO) {
        wasteDao.updateTariff(id, newTariff)
    }

    fun getAllProcessingTypes() = procDao.getAllFlow()
    fun countProcessingTypes() = procDao.countFlow()

    suspend fun addProcessingType(
        name: String,
        unit: String,
        value: Long,
        desc: String,
        ingredientIds: List<Long>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val existing = procDao.getByName(name.trim())
        if (existing != null) {
            return@withContext Result.failure(Exception("Jenis olahan sudah ada"))
        }
        val typeId = procDao.insert(
            ProcessingTypeEntity(name = name.trim(), unit = unit, valuePerUnit = value, description = desc)
        )
        val comps = ingredientIds.map { ProcessingCompositionEntity(processingTypeId = typeId, wasteTypeId = it) }
        procDao.insertCompositions(comps)
        Result.success(Unit)
    }

    suspend fun updateProcessingType(
        id: Long,
        unit: String,
        value: Long,
        desc: String,
        ingredientIds: List<Long>
    ) = withContext(Dispatchers.IO) {
        procDao.update(id, value, unit, desc)
        procDao.deleteCompositions(id)
        val comps = ingredientIds.map { ProcessingCompositionEntity(processingTypeId = id, wasteTypeId = it) }
        procDao.insertCompositions(comps)
    }

    suspend fun getCompositionIds(typeId: Long) = withContext(Dispatchers.IO) {
        procDao.getCompositionWasteTypeIds(typeId)
    }

    fun getAllPic() = picDao.getAllFlow()
    fun countPic() = picDao.countFlow()

    suspend fun addPic(name: String, whatsappNormalized: String): Result<Unit> = withContext(Dispatchers.IO) {
        val existing = picDao.getByWhatsapp(whatsappNormalized)
        if (existing != null) {
            return@withContext Result.failure(Exception("Nomor sudah terdaftar"))
        }
        picDao.insert(PicEntity(name = name.trim(), whatsapp = whatsappNormalized))
        Result.success(Unit)
    }
}
