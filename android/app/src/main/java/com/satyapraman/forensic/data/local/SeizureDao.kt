package com.satyapraman.forensic.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for seizure records stored in the
 * SQLCipher-encrypted Room database.
 *
 * All queries are suspend functions for coroutine integration,
 * or return Flow for reactive UI updates.
 */
@Dao
interface SeizureDao {

    // ── Insert Operations ────────────────────────────────────

    /**
     * Inserts a new seizure record into the encrypted database.
     * Replaces on conflict (e.g., duplicate seizureId).
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeizure(seizure: SeizureEntity)

    /**
     * Inserts multiple seizure records in a single transaction.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(seizures: List<SeizureEntity>)

    // ── Query Operations ────────────────────────────────────

    /**
     * Retrieves all seizure records, ordered by creation date (newest first).
     * Returns a Flow for reactive Compose UI updates.
     */
    @Query("SELECT * FROM seizure_records ORDER BY createdAtUtc DESC")
    fun getAllSeizuresFlow(): Flow<List<SeizureEntity>>

    /**
     * Retrieves all seizure records as a one-shot suspend query.
     */
    @Query("SELECT * FROM seizure_records ORDER BY createdAtUtc DESC")
    suspend fun getAllSeizures(): List<SeizureEntity>

    /**
     * Retrieves a single seizure record by its UUID.
     */
    @Query("SELECT * FROM seizure_records WHERE seizureId = :seizureId LIMIT 1")
    suspend fun getSeizureById(seizureId: String): SeizureEntity?

    /**
     * Retrieves all seizure records for a specific officer.
     */
    @Query("SELECT * FROM seizure_records WHERE officerBadgeId = :badgeId ORDER BY createdAtUtc DESC")
    fun getSeizuresByOfficer(badgeId: String): Flow<List<SeizureEntity>>

    /**
     * Retrieves all seizure records for a specific case diary reference.
     */
    @Query("SELECT * FROM seizure_records WHERE caseDiaryRef = :caseRef ORDER BY createdAtUtc DESC")
    suspend fun getSeizuresByCase(caseRef: String): List<SeizureEntity>

    /**
     * Searches seizure records by substance name, officer name, or case reference.
     */
    @Query("""
        SELECT * FROM seizure_records 
        WHERE presumptiveResult LIKE '%' || :query || '%'
           OR officerFullName LIKE '%' || :query || '%'
           OR caseDiaryRef LIKE '%' || :query || '%'
           OR reagentType LIKE '%' || :query || '%'
        ORDER BY createdAtUtc DESC
    """)
    fun searchSeizures(query: String): Flow<List<SeizureEntity>>

    /**
     * Retrieves seizure records within a date range (epoch millis).
     */
    @Query("""
        SELECT * FROM seizure_records 
        WHERE createdAtUtc BETWEEN :startUtc AND :endUtc 
        ORDER BY createdAtUtc DESC
    """)
    suspend fun getSeizuresInDateRange(startUtc: Long, endUtc: Long): List<SeizureEntity>

    /**
     * Returns the total count of seizure records.
     */
    @Query("SELECT COUNT(*) FROM seizure_records")
    suspend fun getSeizureCount(): Int

    /**
     * Returns the count of records pending PDF export.
     */
    @Query("SELECT COUNT(*) FROM seizure_records WHERE isPdfExported = 0")
    suspend fun getPendingExportCount(): Int

    // ── Update Operations ────────────────────────────────────

    /**
     * Updates a seizure record (e.g., after PDF export).
     */
    @Update
    suspend fun updateSeizure(seizure: SeizureEntity)

    /**
     * Marks a seizure record as having its PDF exported.
     */
    @Query("UPDATE seizure_records SET isPdfExported = 1, pdfExportPath = :pdfPath WHERE seizureId = :seizureId")
    suspend fun markPdfExported(seizureId: String, pdfPath: String)

    // ── Delete Operations ────────────────────────────────────

    /**
     * Deletes a specific seizure record.
     */
    @Delete
    suspend fun deleteSeizure(seizure: SeizureEntity)

    /**
     * Deletes all seizure records. Use with extreme caution.
     */
    @Query("DELETE FROM seizure_records")
    suspend fun deleteAllSeizures()
}
