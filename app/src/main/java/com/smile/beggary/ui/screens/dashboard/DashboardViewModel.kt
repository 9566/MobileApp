package com.smile.beggary.ui.screens.dashboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smile.beggary.data.local.SurveyDao
import com.smile.beggary.data.local.SurveyEntity
import com.smile.beggary.utils.SyncManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val surveyDao: SurveyDao,
    private val syncManager: SyncManager
) : ViewModel() {

    val allSurveys: StateFlow<List<SurveyEntity>> = surveyDao.getAllSurveys()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _syncStatus = MutableStateFlow("")
    val syncStatus: StateFlow<String> = _syncStatus.asStateFlow()

    /**
     * Sync all pending surveys.
     * If online → uploads to server (or marks as SYNCED locally for now).
     * If offline → shows offline message.
     */
    fun syncAll() {
        viewModelScope.launch {
            _syncStatus.value = "SYNCING"
            val result = syncManager.syncNow()
            _syncStatus.value = when {
                result.offline -> "OFFLINE"
                result.isSuccess -> "SUCCESS:${result.synced}"
                else -> "FAILED:${result.failed}"
            }
            Log.d("DashboardVM", "Sync result: synced=${result.synced}, failed=${result.failed}, offline=${result.offline}")
        }
    }

    fun deleteSurvey(survey: SurveyEntity) {
        viewModelScope.launch {
            surveyDao.deleteSurvey(survey)
        }
    }
}
