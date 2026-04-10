package com.smile.beggary.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * 🏛️ Survey Data Access Object
 * Secure methods for managing and syncing local SMILE records.
 */
@Dao
interface SurveyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSurvey(survey: SurveyEntity): Long

    @Update
    suspend fun updateSurvey(survey: SurveyEntity)

    @Delete
    suspend fun deleteSurvey(survey: SurveyEntity)

    @Query("SELECT * FROM surveys ORDER BY createdAt DESC")
    fun getAllSurveys(): Flow<List<SurveyEntity>>

    @Query("SELECT * FROM surveys WHERE id = :id")
    suspend fun getSurveyById(id: Long): SurveyEntity?

    @Query("SELECT * FROM surveys WHERE isSynced = 0 ORDER BY createdAt ASC")
    suspend fun getPendingSyncSurveys(): List<SurveyEntity>

    @Query("UPDATE surveys SET isSynced = 1, status = 'SYNCED' WHERE isSynced = 0 AND status = 'PENDING'")
    suspend fun markAllAsSynced()

    @Query("UPDATE surveys SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}
