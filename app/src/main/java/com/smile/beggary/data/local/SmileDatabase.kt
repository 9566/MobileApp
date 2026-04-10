package com.smile.beggary.data.local

import androidx.room.*

/**
 * 🏛️ official SMILE SQLite Database
 * Central, secure storage for all field surveys.
 */
@Database(entities = [SurveyEntity::class], version = 1, exportSchema = false)
@TypeConverters(SurveyConverters::class)
abstract class SmileDatabase : RoomDatabase() {
    abstract val surveyDao: SurveyDao
    
    companion object {
        const val DATABASE_NAME = "smile_beggary_db"
    }
}
