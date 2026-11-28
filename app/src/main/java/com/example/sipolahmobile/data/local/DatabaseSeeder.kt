package com.example.sipolahmobile.data.local

import com.example.sipolahmobile.data.local.entity.*
import com.example.sipolahmobile.domain.model.BatchStatus
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.domain.model.ResultState
import com.example.sipolahmobile.util.PasswordHasher
import java.util.Calendar

object DatabaseSeeder {

    suspend fun seedIfEmpty(database: SipOlahDatabase) {
        val adminDao = database.adminUserDao()
        if (adminDao.getProfile() != null) return

        // 1. Admin
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hash("admin123", salt)
        adminDao.insert(
            AdminUserEntity(
                username = "admin",
                passwordHash = hash,
                passwordSalt = salt,
                displayName = "Admin Sumberarum",
                roleLabel = "Petugas Bank Sampah",
                email = "admin@sumberarum.desa.id"
            )
        )

        // 2. Setting Operasional: is_open = true
        database.appSettingDao().setValue(
            AppSettingEntity(key = "is_open", value = "true")
        )

        // 3. Warga (Resident)
        val residentDao = database.residentDao()
        val cal = Calendar.getInstance()
        val now = cal.timeInMillis

        val umarId = residentDao.insert(ResidentEntity(name = "Umar", whatsapp = "6281234567801", createdAt = now))
        val sariId = residentDao.insert(ResidentEntity(name = "Sari", whatsapp = "6281234567802", createdAt = now))
        val budiId = residentDao.insert(ResidentEntity(name = "Budi", whatsapp = "6281234567803", createdAt = now))
        val sriId = residentDao.insert(ResidentEntity(name = "Sri Wahyuni", whatsapp = "6281234567804", createdAt = now))
        val dartoId = residentDao.insert(ResidentEntity(name = "Darto", whatsapp = "6281234567805", createdAt = now))

        // 4. Jenis Sampah (Waste Type)
        val wasteDao = database.wasteTypeDao()
        val botolId = wasteDao.insert(WasteTypeEntity(name = "Botol Plastik", unit = "kg", tariffPerUnit = 3200, createdAt = now))
        val kertasId = wasteDao.insert(WasteTypeEntity(name = "Kertas", unit = "kg", tariffPerUnit = 2400, createdAt = now))
        val organikId = wasteDao.insert(WasteTypeEntity(name = "Organik", unit = "kg", tariffPerUnit = 1000, createdAt = now))
        val logamId = wasteDao.insert(WasteTypeEntity(name = "Logam", unit = "kg", tariffPerUnit = 6800, createdAt = now))

        // 5. PIC
        val picDao = database.picDao()
        val hadiId = picDao.insert(PicEntity(name = "Pak Hadi", whatsapp = "6281234567811"))
        val rinaId = picDao.insert(PicEntity(name = "Ibu Rina", whatsapp = "6281234567812"))

        // 6. Jenis Olahan
        val procDao = database.processingTypeDao()
        val komposId = procDao.insert(
            ProcessingTypeEntity(
                name = "Kompos",
                unit = "kg",
                valuePerUnit = 5000,
                description = "Pupuk kompos dari sampah organik"
            )
        )
        val pavingId = procDao.insert(
            ProcessingTypeEntity(
                name = "Paving Plastik",
                unit = "buah",
                valuePerUnit = 4500,
                description = "Paving block dari plastik daur ulang"
            )
        )

        procDao.insertCompositions(
            listOf(
                ProcessingCompositionEntity(processingTypeId = komposId, wasteTypeId = organikId),
                ProcessingCompositionEntity(processingTypeId = pavingId, wasteTypeId = botolId)
            )
        )

        // 7. Nota Kumpul (Deposit + Deposit Items)
        val depositDao = database.depositDao()

        // SPL-24012 (Darto, SELESAI, Botol Plastik 7 kg = 22.400)
        val dep12 = depositDao.insert(
            DepositEntity(code = "SPL-24012", residentId = dartoId, status = DepositStatus.SELESAI, queuedAt = now - 500000, sortedAt = now - 400000, paidAt = now - 300000, totalCost = 22400)
        )
        depositDao.insertItems(listOf(DepositItemEntity(depositId = dep12, wasteTypeId = botolId, weightKg = 7.0, tariffSnapshot = 3200, lineValue = 22400)))

        // SPL-24013 (Sri Wahyuni, MENUNGGU_BAYAR, Kertas 8 kg = 19.200)
        val dep13 = depositDao.insert(
            DepositEntity(code = "SPL-24013", residentId = sriId, status = DepositStatus.MENUNGGU_BAYAR, queuedAt = now - 400000, sortedAt = now - 300000, totalCost = 19200)
        )
        depositDao.insertItems(listOf(DepositItemEntity(depositId = dep13, wasteTypeId = kertasId, weightKg = 8.0, tariffSnapshot = 2400, lineValue = 19200)))

        // SPL-24014 (Budi, SELESAI, Organik 12 kg = 12.000)
        val dep14 = depositDao.insert(
            DepositEntity(code = "SPL-24014", residentId = budiId, status = DepositStatus.SELESAI, queuedAt = now - 300000, sortedAt = now - 200000, paidAt = now - 100000, totalCost = 12000)
        )
        depositDao.insertItems(listOf(DepositItemEntity(depositId = dep14, wasteTypeId = organikId, weightKg = 12.0, tariffSnapshot = 1000, lineValue = 12000)))

        // SPL-24015 (Sari, MENUNGGU_BAYAR, Botol 4 kg + Logam 2 kg = 26.400)
        val dep15 = depositDao.insert(
            DepositEntity(code = "SPL-24015", residentId = sariId, status = DepositStatus.MENUNGGU_BAYAR, queuedAt = now - 200000, sortedAt = now - 100000, totalCost = 26400)
        )
        depositDao.insertItems(listOf(
            DepositItemEntity(depositId = dep15, wasteTypeId = botolId, weightKg = 4.0, tariffSnapshot = 3200, lineValue = 12800),
            DepositItemEntity(depositId = dep15, wasteTypeId = logamId, weightKg = 2.0, tariffSnapshot = 6800, lineValue = 13600)
        ))

        // SPL-24016 (Umar, MENUNGGU_PILAH, Belum ada rincian)
        depositDao.insert(
            DepositEntity(code = "SPL-24016", residentId = umarId, status = DepositStatus.MENUNGGU_PILAH, queuedAt = now - 100000, totalCost = 0)
        )

        // 8. Penyesuaian Stok Awal
        database.stockDao().insertAdjustments(
            listOf(
                StockAdjustmentEntity(wasteTypeId = botolId, deltaKg = 49.5, note = "Stok awal", createdAt = now),
                StockAdjustmentEntity(wasteTypeId = kertasId, deltaKg = 20.0, note = "Stok awal", createdAt = now),
                StockAdjustmentEntity(wasteTypeId = organikId, deltaKg = 112.5, note = "Stok awal", createdAt = now),
                StockAdjustmentEntity(wasteTypeId = logamId, deltaKg = 14.0, note = "Stok awal", createdAt = now)
            )
        )

        // 9. Batch Pengolahan
        val batchDao = database.batchDao()
        val b6 = batchDao.insert(
            BatchEntity(
                code = "BTH-006",
                processingTypeId = komposId,
                picId = hadiId,
                status = BatchStatus.SELESAI,
                startedAt = now - 1000000,
                finishedAt = now - 800000,
                resultState = ResultState.DIPUBLIKASIKAN,
                resultWeightKg = 22.0,
                resultValue = 110000,
                resultRecordedAt = now - 700000,
                publishedAt = now - 600000
            )
        )
        batchDao.insertMaterials(listOf(BatchMaterialEntity(batchId = b6, wasteTypeId = organikId, weightKg = 32.0)))

        val b7 = batchDao.insert(
            BatchEntity(
                code = "BTH-007",
                processingTypeId = pavingId,
                picId = rinaId,
                status = BatchStatus.SELESAI,
                startedAt = now - 800000,
                finishedAt = now - 500000,
                resultState = ResultState.BELUM_DICATAT
            )
        )
        batchDao.insertMaterials(listOf(BatchMaterialEntity(batchId = b7, wasteTypeId = botolId, weightKg = 18.0)))

        val b8 = batchDao.insert(
            BatchEntity(
                code = "BTH-008",
                processingTypeId = komposId,
                picId = hadiId,
                status = BatchStatus.DIOLAH,
                startedAt = now - 400000
            )
        )
        batchDao.insertMaterials(listOf(BatchMaterialEntity(batchId = b8, wasteTypeId = organikId, weightKg = 25.0)))
    }
}
