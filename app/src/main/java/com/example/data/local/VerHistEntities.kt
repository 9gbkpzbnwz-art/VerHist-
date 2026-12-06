package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
  @PrimaryKey val id: Int = 1,
  val points: Int = 0,
  val streak: Int = 0,
  val lastActiveDateKey: String = "",
  val selectedAvatar: String = "Княгиня Ольга",
  val completedTopicsCsv: String = "",
  val completedOverviewsCsv: String = "",
)

@Entity(tableName = "topic_attempts")
data class TopicAttemptEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val topicNumber: Int,
  val isCorrect: Boolean,
  val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "test_results")
data class TestResultEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val testType: String, // "DIAGNOSTIC" or "MOCK_NMT"
  val score: Int,
  val total: Int,
  val durationMinutes: Int = 0,
  val categorySummary: String = "",
  val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "mood_entries")
data class MoodEntryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val mood: String,
  val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "career_favorites")
data class CareerFavoriteEntity(
  @PrimaryKey val fieldIndex: Int,
  val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "career_results")
data class CareerResultEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val scoresCsv: String,
  val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "study_events")
data class StudyEventEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val subtitle: String,
  val pointsDelta: Int,
  val timestampMillis: Long = System.currentTimeMillis(),
)
