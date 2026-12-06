package com.example.data.local

import androidx.room.withTransaction
import com.example.data.VerHistCourseContent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VerHistRepository(
  private val db: VerHistDatabase,
  private val dao: VerHistDao = db.verHistDao(),
) {
  val progress: Flow<UserProgressEntity> =
    dao.observeProgress().map { it ?: UserProgressEntity() }

  val topicAttempts: Flow<List<TopicAttemptEntity>> = dao.observeTopicAttempts()
  val testResults: Flow<List<TestResultEntity>> = dao.observeTestResults()
  val moodEntries: Flow<List<MoodEntryEntity>> = dao.observeMoodEntries()
  val careerFavorites: Flow<Set<Int>> =
    dao.observeCareerFavorites().map { list -> list.map { it.fieldIndex }.toSet() }
  val careerResults: Flow<List<CareerResultEntity>> = dao.observeCareerResults()
  val studyEvents: Flow<List<StudyEventEntity>> = dao.observeStudyEvents()

  suspend fun recordTopicAttempt(topicNumber: Int, isCorrect: Boolean) {
    dao.insertTopicAttempt(TopicAttemptEntity(topicNumber = topicNumber, isCorrect = isCorrect))
  }

  suspend fun completeTopic(topicNumber: Int) {
    db.withTransaction {
      val current = dao.getProgressOnce() ?: UserProgressEntity()
      val completed = parseIntCsv(current.completedTopicsCsv).toMutableSet()
      val isNew = completed.add(topicNumber)
      val today = dateKey(Date())
      val yesterday =
        dateKey(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.time)
      val nextStreak =
        when {
          current.lastActiveDateKey == today -> current.streak.coerceAtLeast(1)
          current.lastActiveDateKey == yesterday -> current.streak + 1
          else -> 1
        }
      val pointsGain = if (isNew) 10 else 0
      dao.upsertProgress(
        current.copy(
          points = current.points + pointsGain,
          streak = nextStreak,
          lastActiveDateKey = today,
          completedTopicsCsv = completed.sorted().joinToString(","),
        )
      )
      if (isNew) {
        val topicTitle =
          VerHistCourseContent.topics.getOrNull(topicNumber - 1)?.title ?: "Тема $topicNumber"
        dao.insertStudyEvent(
          StudyEventEntity(
            title = "Завершено тему $topicNumber",
            subtitle = topicTitle,
            pointsDelta = 10,
          )
        )
      }
    }
  }

  suspend fun completeOverviewLesson(lessonId: String, lessonTitle: String) {
    db.withTransaction {
      val current = dao.getProgressOnce() ?: UserProgressEntity()
      val completed = parseStringCsv(current.completedOverviewsCsv).toMutableSet()
      val isNew = completed.add(lessonId)
      val today = dateKey(Date())
      val yesterday =
        dateKey(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.time)
      val nextStreak =
        when {
          current.lastActiveDateKey == today -> current.streak.coerceAtLeast(1)
          current.lastActiveDateKey == yesterday -> current.streak + 1
          else -> 1
        }
      val pointsGain = if (isNew) 10 else 0
      dao.upsertProgress(
        current.copy(
          points = current.points + pointsGain,
          streak = nextStreak,
          lastActiveDateKey = today,
          completedOverviewsCsv = completed.sorted().joinToString(","),
        )
      )
      if (isNew) {
        dao.insertStudyEvent(
          StudyEventEntity(
            title = "Вивчено огляд епохи",
            subtitle = lessonTitle,
            pointsDelta = 10,
          )
        )
      }
    }
  }

  suspend fun saveDiagnosticResult(score: Int, total: Int, categorySummary: String) {
    db.withTransaction {
      val current = dao.getProgressOnce() ?: UserProgressEntity()
      val pointsGain = score * 5
      dao.upsertProgress(current.copy(points = current.points + pointsGain))
      dao.insertTestResult(
        TestResultEntity(
          testType = "DIAGNOSTIC",
          score = score,
          total = total,
          categorySummary = categorySummary,
        )
      )
      dao.insertStudyEvent(
        StudyEventEntity(
          title = "Діагностика знань: $score/$total",
          subtitle = categorySummary,
          pointsDelta = pointsGain,
        )
      )
    }
  }

  suspend fun saveMockExamResult(score: Int, total: Int, durationMinutes: Int) {
    db.withTransaction {
      val current = dao.getProgressOnce() ?: UserProgressEntity()
      val pointsGain = score * 2
      dao.upsertProgress(current.copy(points = current.points + pointsGain))
      dao.insertTestResult(
        TestResultEntity(
          testType = "MOCK_NMT",
          score = score,
          total = total,
          durationMinutes = durationMinutes,
          categorySummary = "Пробний НМТ · $durationMinutes хв",
        )
      )
      dao.insertStudyEvent(
        StudyEventEntity(
          title = "Пробний НМТ: $score/$total",
          subtitle = "Час виконання: $durationMinutes хв",
          pointsDelta = pointsGain,
        )
      )
    }
  }

  suspend fun selectAvatar(avatarName: String) {
    val current = dao.getProgressOnce() ?: UserProgressEntity()
    dao.upsertProgress(current.copy(selectedAvatar = avatarName))
  }

  suspend fun addMoodEntry(mood: String) {
    dao.insertMoodEntry(MoodEntryEntity(mood = mood))
  }

  suspend fun toggleCareerFavorite(fieldIndex: Int, currentlyFavorite: Boolean) {
    if (currentlyFavorite) {
      dao.deleteCareerFavorite(fieldIndex)
    } else {
      dao.insertCareerFavorite(CareerFavoriteEntity(fieldIndex = fieldIndex))
    }
  }

  suspend fun saveCareerResult(scores: List<Int>) {
    dao.insertCareerResult(CareerResultEntity(scoresCsv = scores.joinToString(",")))
  }

  suspend fun resetAllProgress() {
    db.withTransaction {
      dao.clearProgress()
      dao.clearTopicAttempts()
      dao.clearTestResults()
      dao.clearMoodEntries()
      dao.clearCareerFavorites()
      dao.clearCareerResults()
      dao.clearStudyEvents()
    }
  }

  companion object {
    fun parseIntCsv(csv: String): Set<Int> =
      csv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

    fun parseStringCsv(csv: String): Set<String> =
      csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    private fun dateKey(date: Date): String =
      SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
  }
}
