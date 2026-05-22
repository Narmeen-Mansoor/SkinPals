package com.example.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "skin_analyses")
data class SkinAnalysisResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val skinType: String,
    val skinTone: String,
    val hydrationScore: Int,
    val textureGrade: String,
    val barrierScore: Int,
    val scannedNotes: String,
    val foodsToOptimize: String, // Comma-separated
    val foodsToAvoid: String,    // Comma-separated
    val supplements: String,     // Comma-separated or semi-colon separated
    val imageUri: String? = null // Preset identifier or pick path
)

@Entity(tableName = "daily_trackers")
data class DailyTracker(
    @PrimaryKey val dateString: String, // e.g. "2026-05-22"
    val hydrationTicked: Boolean = false,
    val sunscreenTicked: Boolean = false,
    val supplementsTicked: Boolean = false,
    val sleepTicked: Boolean = false,
    val dietOptimized: Boolean = false,
    val stressManaged: Boolean = false,
    val waterMilliliters: Int = 0
)

@Dao
interface DermisDao {
    @Query("SELECT * FROM skin_analyses ORDER BY timestamp DESC")
    fun getAllSkinAnalyses(): Flow<List<SkinAnalysisResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkinAnalysis(analysis: SkinAnalysisResult)

    @Query("DELETE FROM skin_analyses WHERE id = :id")
    suspend fun deleteSkinAnalysisById(id: Int)

    @Query("DELETE FROM skin_analyses")
    suspend fun clearAllAnalyses()

    // Daily Tracker queries
    @Query("SELECT * FROM daily_trackers WHERE dateString = :dateString")
    fun getTrackerForDate(dateString: String): Flow<DailyTracker?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateTracker(tracker: DailyTracker)
}

@Database(entities = [SkinAnalysisResult::class, DailyTracker::class], version = 1, exportSchema = false)
abstract class DermisDatabase : RoomDatabase() {
    abstract fun dermisDao(): DermisDao
}
