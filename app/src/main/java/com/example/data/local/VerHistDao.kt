package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VerHistDao {
  @Query("SELECT * FROM user_progress WHERE id = 1")
  fun observeProgress(): Flow<UserProgressEntity?>

  @Query("SELECT * FROM user_progress WHERE id = 1")
  suspend fun getProgressOnce(): UserProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProgress(progress: UserProgressEntity)

  @Query("SELECT * FROM topic_attempts ORDER BY timestampMillis DESC")
  fun observeTopicAttempts(): Flow<List<TopicAttemptEntity>>

  @Insert
  suspend fun insertTopicAttempt(attempt: TopicAttemptEntity)

  @Query("SELECT * FROM test_results ORDER BY timestampMillis DESC")
  fun observeTestResults(): Flow<List<TestResultEntity>>

  @Insert
  suspend fun insertTestResult(result: TestResultEntity)

  @Query("SELECT * FROM mood_entries ORDER BY timestampMillis DESC LIMIT 90")
  fun observeMoodEntries(): Flow<List<MoodEntryEntity>>

  @Insert
  suspend fun insertMoodEntry(entry: MoodEntryEntity)

  @Query("SELECT * FROM career_favorites")
  fun observeCareerFavorites(): Flow<List<CareerFavoriteEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCareerFavorite(favorite: CareerFavoriteEntity)

  @Query("DELETE FROM career_favorites WHERE fieldIndex = :fieldIndex")
  suspend fun deleteCareerFavorite(fieldIndex: Int)

  @Query("SELECT * FROM career_results ORDER BY timestampMillis DESC LIMIT 10")
  fun observeCareerResults(): Flow<List<CareerResultEntity>>

  @Insert
  suspend fun insertCareerResult(result: CareerResultEntity)

  @Query("SELECT * FROM study_events ORDER BY timestampMillis DESC LIMIT 100")
  fun observeStudyEvents(): Flow<List<StudyEventEntity>>

  @Insert
  suspend fun insertStudyEvent(event: StudyEventEntity)

  @Query("DELETE FROM user_progress")
  suspend fun clearProgress()

  @Query("DELETE FROM topic_attempts")
  suspend fun clearTopicAttempts()

  @Query("DELETE FROM test_results")
  suspend fun clearTestResults()

  @Query("DELETE FROM mood_entries")
  suspend fun clearMoodEntries()

  @Query("DELETE FROM career_favorites")
  suspend fun clearCareerFavorites()

  @Query("DELETE FROM career_results")
  suspend fun clearCareerResults()

  @Query("DELETE FROM study_events")
  suspend fun clearStudyEvents()
}
