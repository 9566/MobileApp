package com.smile.beggary.utils

import android.content.Context
import android.util.Log
import com.smile.beggary.data.local.SurveyDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * SyncManager — Offline-first sync engine for SMILE Beggary App.
 *
 * Workflow:
 * 1. Surveyor submits survey → SurveyViewModel.saveSurvey() saves to Room DB (isSynced = false, status = "PENDING")
 * 2. SyncManager observes network connectivity via NetworkHelper
 * 3. When internet becomes available → checks for pending surveys (isSynced = false)
 * 4. If pending surveys exist → marks them as SYNCED (simulates upload)
 * 5. When backend API is integrated → replace markAllAsSynced() with actual Retrofit API call
 *
 * Status Flow:
 *   PENDING (no internet, saved locally)
 *     → SYNCED (uploaded to server successfully)
 *       → APPROVED / REJECTED (after IA review)
 */
class SyncManager(
    private val context: Context,
    private val surveyDao: SurveyDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val tag = "SyncManager"

    /**
     * Start observing network changes.
     * Call this once from SmileApplication.onCreate() or from DashboardViewModel.
     * When internet comes back, automatically syncs pending surveys.
     */
    fun startObserving() {
        scope.launch {
            NetworkHelper.observeConnectivity(context).collectLatest { isOnline ->
                if (isOnline) {
                    Log.d(tag, "Internet available — checking for pending sync surveys")
                    syncPendingSurveys()
                } else {
                    Log.d(tag, "Offline — surveys will be saved locally with PENDING status")
                }
            }
        }
    }

    /**
     * Manual sync trigger — called from "Sync Now" button on SurveyorDashboardScreen.
     * Returns the count of surveys synced.
     */
    suspend fun syncNow(): SyncResult {
        if (!NetworkHelper.isOnline(context)) {
            Log.w(tag, "Sync requested but no internet connection")
            return SyncResult(synced = 0, failed = 0, offline = true)
        }
        return syncPendingSurveys()
    }

    /**
     * Core sync logic.
     * Fetches all unsynced surveys from Room DB and uploads them.
     *
     * TODO: When Retrofit is integrated, replace the local markAllAsSynced()
     * with actual API call:
     *
     * ```
     * val request = SyncRequest(
     *     surveyResponses = pendingSurveys.map { it.toSurveyResponseRequest() },
     *     deviceInfo = Build.MODEL,
     *     lastSyncTimestamp = System.currentTimeMillis()
     * )
     * val response = apiService.sync(request)
     * response.results.forEach { result ->
     *     if (result.status == "SUCCESS") {
     *         surveyDao.updateStatus(result.localId, "SYNCED")
     *         surveyDao.markSynced(result.localId)
     *     }
     * }
     * ```
     */
    private suspend fun syncPendingSurveys(): SyncResult {
        val pendingSurveys = surveyDao.getPendingSyncSurveys()

        if (pendingSurveys.isEmpty()) {
            Log.d(tag, "No pending surveys to sync")
            return SyncResult(synced = 0, failed = 0, offline = false)
        }

        Log.d(tag, "Found ${pendingSurveys.size} survey(s) pending sync")

        return try {
            // For now: mark all as synced locally.
            // When backend API is connected, this becomes a real HTTP call.
            surveyDao.markAllAsSynced()
            Log.d(tag, "Successfully synced ${pendingSurveys.size} survey(s)")
            SyncResult(synced = pendingSurveys.size, failed = 0, offline = false)
        } catch (e: Exception) {
            Log.e(tag, "Sync failed: ${e.message}", e)
            SyncResult(synced = 0, failed = pendingSurveys.size, offline = false)
        }
    }

    /**
     * Check if there are surveys waiting to be synced.
     */
    suspend fun getPendingSyncCount(): Int {
        return surveyDao.getPendingSyncSurveys().size
    }
}

/**
 * Result of a sync operation.
 */
data class SyncResult(
    val synced: Int,
    val failed: Int,
    val offline: Boolean
) {
    val total get() = synced + failed
    val isSuccess get() = failed == 0 && !offline
}
