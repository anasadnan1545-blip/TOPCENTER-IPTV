package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import kotlinx.coroutines.flow.Flow

/**
 * Single-use Activation Code Entity.
 * Each code can ONLY be used once. Once activated, it is marked as used and deleted/locked,
 * preventing any reseller or client from reusing the same key.
 */
@Entity(tableName = "activation_codes")
data class ActivationCodeEntity(
    @PrimaryKey
    val code: String,
    val planName: String,
    val durationDays: Int,
    val isUsed: Boolean = false,
    val activatedAt: Long? = null,
    val activatedMac: String? = null
)

@Dao
interface ActivationCodeDao {
    @Query("SELECT * FROM activation_codes WHERE isUsed = 0")
    fun getAvailableCodes(): Flow<List<ActivationCodeEntity>>

    @Query("SELECT COUNT(*) FROM activation_codes WHERE isUsed = 0")
    suspend fun getAvailableCodesCount(): Int

    @Query("SELECT COUNT(*) FROM activation_codes WHERE isUsed = 1")
    suspend fun getUsedCodesCount(): Int

    @Query("SELECT * FROM activation_codes WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun findCode(code: String): ActivationCodeEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCodes(codes: List<ActivationCodeEntity>)

    @Query("UPDATE activation_codes SET isUsed = 1, activatedAt = :timestamp, activatedMac = :mac WHERE UPPER(code) = UPPER(:code)")
    suspend fun markCodeAsUsed(code: String, timestamp: Long, mac: String)

    @Query("DELETE FROM activation_codes WHERE UPPER(code) = UPPER(:code)")
    suspend fun deleteCode(code: String)
}

@Database(entities = [ActivationCodeEntity::class], version = 1, exportSchema = false)
abstract class AppRoomDatabase : RoomDatabase() {
    abstract fun activationCodeDao(): ActivationCodeDao

    companion object {
        @Volatile
        private var INSTANCE: AppRoomDatabase? = null

        fun getDatabase(context: Context): AppRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppRoomDatabase::class.java,
                    "top_center_iptv_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
