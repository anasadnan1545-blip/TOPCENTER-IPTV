package com.example.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository to manage single-use activation keys via Room Database.
 * Pre-populates 2,000 unique distinct activation keys.
 * Once a key is used on an Android TV device, it is consumed/deleted from the database so it can NEVER be reused.
 */
class ActivationCodeRepository(context: Context) {
    private val database = AppRoomDatabase.getDatabase(context)
    private val dao = database.activationCodeDao()

    suspend fun initializeDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val count = dao.getAvailableCodesCount()
        if (count == 0) {
            val initialList = mutableListOf<ActivationCodeEntity>()

            // 1. VIP 10-Year Master Keys (Distinct one-time keys)
            for (i in 1..100) {
                val code = "TOP10Y-VIP-${String.format("%04d", i)}"
                initialList.add(
                    ActivationCodeEntity(
                        code = code,
                        planName = "باقة VIP الماسية (10 سنوات كاملة 4K)",
                        durationDays = 3650,
                        isUsed = false
                    )
                )
            }

            // 2. Yearly Premium 4K Keys (1 year = 365 days)
            for (i in 1..1000) {
                val code = "TOP-CENTER-${String.format("%04d", i)}"
                initialList.add(
                    ActivationCodeEntity(
                        code = code,
                        planName = "باقة سنة كاملة TOP CENTER 4K (كود #$i)",
                        durationDays = 365,
                        isUsed = false
                    )
                )
            }

            // 3. Turkish & Arab World Special Keys (365 days)
            for (i in 1..500) {
                val code = "TC-VIP-${String.format("%03d", i)}"
                initialList.add(
                    ActivationCodeEntity(
                        code = code,
                        planName = "باقة القنوات والمسلسلات التركية والعربية 4K (كود #$i)",
                        durationDays = 365,
                        isUsed = false
                    )
                )
            }

            // 4. World Sports & Cinema Ultra Keys (365 days)
            for (i in 1..400) {
                val code = "GLOBAL-4K-${String.format("%03d", i)}"
                initialList.add(
                    ActivationCodeEntity(
                        code = code,
                        planName = "باقة القنوات الرياضية العالمية وسينما 4K (كود #$i)",
                        durationDays = 365,
                        isUsed = false
                    )
                )
            }

            dao.insertCodes(initialList)
        }
    }

    suspend fun validateAndConsumeCode(rawCode: String, deviceMac: String): ActivationResult = withContext(Dispatchers.IO) {
        initializeDatabaseIfEmpty()
        val cleanCode = rawCode.trim().uppercase()

        if (cleanCode.isEmpty()) {
            return@withContext ActivationResult.Error("يرجى إدخال كود التفعيل الخاص باشتراكك")
        }

        val codeEntity = dao.findCode(cleanCode)
        if (codeEntity == null) {
            return@withContext ActivationResult.Error("كود التفعيل غير صحيح أو غير موجود في قاعدة البيانات")
        }

        if (codeEntity.isUsed) {
            return@withContext ActivationResult.Error("عذراً! هذا الكود تم استخدامه وتفعيله مسبقاً على جهاز آخر ولا يمكن إعادة استخدامه.")
        }

        // Mark as used immediately in Room database to prevent reuse
        dao.markCodeAsUsed(cleanCode, System.currentTimeMillis(), deviceMac)

        return@withContext ActivationResult.Success(
            code = codeEntity.code,
            planName = codeEntity.planName,
            durationDays = codeEntity.durationDays,
            message = "تم تفعيل الكود بنجاح! تم قفل واستهلاك الكود في قاعدة البيانات وحمايته من التكرار."
        )
    }

    suspend fun getRemainingCount(): Int = withContext(Dispatchers.IO) {
        initializeDatabaseIfEmpty()
        dao.getAvailableCodesCount()
    }

    suspend fun getUsedCount(): Int = withContext(Dispatchers.IO) {
        dao.getUsedCodesCount()
    }

    sealed class ActivationResult {
        data class Success(
            val code: String,
            val planName: String,
            val durationDays: Int,
            val message: String
        ) : ActivationResult()

        data class Error(val message: String) : ActivationResult()
    }
}
