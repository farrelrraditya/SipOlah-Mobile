package com.example.sipolahmobile.data.local

import com.example.sipolahmobile.data.local.entity.AppSettingEntity

object DatabaseSeeder {

    suspend fun seedIfEmpty(database: SipOlahDatabase) {
        val settingDao = database.appSettingDao()
        if (settingDao.getValue("is_open") == null) {
            settingDao.setValue(AppSettingEntity(key = "is_open", value = "true"))
        }
    }
}
