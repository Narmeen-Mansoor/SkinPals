package com.example.database

import kotlinx.coroutines.flow.Flow

class DermisRepository(private val dao: DermisDao) {
    val allAnalyses: Flow<List<SkinAnalysisResult>> = dao.getAllSkinAnalyses()

    suspend fun saveAnalysis(analysis: SkinAnalysisResult) {
        dao.insertSkinAnalysis(analysis)
    }

    suspend fun deleteAnalysisById(id: Int) {
        dao.deleteSkinAnalysisById(id)
    }

    suspend fun clearHistory() {
        dao.clearAllAnalyses()
    }

    fun getTrackerForDate(dateString: String): Flow<DailyTracker?> {
        return dao.getTrackerForDate(dateString)
    }

    suspend fun saveTracker(tracker: DailyTracker) {
        dao.insertOrUpdateTracker(tracker)
    }
}
