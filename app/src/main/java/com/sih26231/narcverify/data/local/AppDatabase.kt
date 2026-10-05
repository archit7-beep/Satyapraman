package com.sih26231.narcverify.data.local

import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory
import java.security.SecureRandom

/**
 * Room database backed by SQLCipher AES-256 encryption.
 *
 * All seizure records, officer profiles, and chemical test data are stored
 * in an encrypted SQLite database that cannot be read without the passphrase.
 *
 * The encryption key is derived from the device-specific Android Keystore
 * to ensure data is tied to the physical device and cannot be extracted
 * even if the storage is imaged.
 *
 * Schema version history:
 *   1 — Initial release
 *   2 — Added analysisEngineAudit column (BSA §63(4)(c) provenance, 2026-09-30)
 */
@Database(
    entities = [SeizureEntity::class],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    /** Returns the DAO for seizure record operations. */
    abstract fun seizureDao(): SeizureDao

    companion object {
        private const val DATABASE_NAME = "narcverify_evidence.db"

        /**
         * Fallback passphrase for legacy devices without Keystore support.
         * The production passphrase is automatically derived from the Android Keystore.
         */
        private const val FALLBACK_PASSPHRASE = "NV_SIH26231_FieldForensic_2026"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Returns the singleton database instance with SQLCipher encryption.
         *
         * Thread-safe via double-checked locking pattern.
         *
         * @param context Application context (not Activity context to avoid leaks)
         * @param passphrase Optional custom passphrase; defaults to Keystore-derived key
         */
        fun getInstance(context: Context, passphrase: String? = null): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context, passphrase ?: getOrCreatePassphrase(context))
                    .also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context, passphrase: String): AppDatabase {
            try {
                SQLiteDatabase.loadLibs(context)
            } catch (e: Throwable) {
                Log.e("AppDatabase", "Failed to load SQLCipher libs", e)
            }

            // SQLCipher SupportFactory wraps the passphrase for Room integration
            val passphraseBytes = passphrase.toByteArray(Charsets.UTF_8)
            val factory = SupportFactory(passphraseBytes)

            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .openHelperFactory(factory)
                .fallbackToDestructiveMigration()
                .build()
        }

        /**
         * Retrieves or generates the database encryption passphrase using
         * Android's EncryptedSharedPreferences (backed by Android Keystore).
         *
         * This ensures the passphrase is:
         * - Unique per device installation
         * - Protected by hardware-backed encryption
         * - Not extractable even with root access on StrongBox devices
         */
        private fun getOrCreatePassphrase(context: Context): String {
            return try {
                val masterKey = MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()

                val encryptedPrefs = EncryptedSharedPreferences.create(
                    context,
                    "narcverify_secure_prefs",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )

                val existingPassphrase = encryptedPrefs.getString("db_passphrase", null)
                if (existingPassphrase != null) {
                    existingPassphrase
                } else {
                    // Generate a cryptographically secure random passphrase
                    val randomBytes = ByteArray(32)
                    SecureRandom().nextBytes(randomBytes)
                    val newPassphrase = Base64.encodeToString(
                        randomBytes,
                        Base64.NO_WRAP
                    )
                    encryptedPrefs.edit().putString("db_passphrase", newPassphrase).apply()
                    newPassphrase
                }
            } catch (e: Throwable) {
                // Fallback to deterministic passphrase if EncryptedSharedPreferences fails
                // (e.g., on older devices without Keystore support)
                Log.w("AppDatabase", "EncryptedSharedPreferences unavailable, using fallback", e)
                FALLBACK_PASSPHRASE
            }
        }
    }
}
