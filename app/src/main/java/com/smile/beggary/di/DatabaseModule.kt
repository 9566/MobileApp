package com.smile.beggary.di

import android.app.Application
import androidx.room.Room
import com.smile.beggary.data.local.SmileDatabase
import com.smile.beggary.data.local.SurveyDao
import com.smile.beggary.utils.SyncManager
import net.sqlcipher.database.SupportFactory
import net.sqlcipher.database.SQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideDatabase(app: Application): SmileDatabase {
        // 🔐 Security Key (In production, pull from Android Keystore)
        val passPhrase = SQLiteDatabase.getBytes("SMILE_GOV_SECURE_2026".toCharArray())
        val factory = SupportFactory(passPhrase)
        
        return Room.databaseBuilder(
            app,
            SmileDatabase::class.java,
            SmileDatabase.DATABASE_NAME
        )
        .openHelperFactory(factory) // 🛡️ AES-256 Transparent Encryption
        .build()
    }

    @Provides
    fun provideSurveyDao(db: SmileDatabase): SurveyDao {
        return db.surveyDao
    }

    @Provides
    @Singleton
    fun provideSyncManager(app: Application, surveyDao: SurveyDao): SyncManager {
        return SyncManager(app.applicationContext, surveyDao)
    }
}
