package com.example.ui

import androidx.compose.runtime.Immutable
import com.example.data.QuizQuestionData
import com.example.data.VerHistCourseContent
import com.example.data.local.MoodEntryEntity
import com.example.data.local.StudyEventEntity
import com.example.data.local.TestResultEntity

enum class AppTab(val label: String) {
  HOME("Головна"),
  COURSE("Курс НМТ"),
  PRACTICE("Практика"),
  PROFILE("Кабінет"),
}

enum class CourseSubTab(val label: String) {
  TOPICS("32 теми"),
  ASSOCIATIONS("Асоціації"),
  PLAN("Мій план"),
  VIDEOS("Відеотека"),
  OVERVIEWS("Огляди"),
}

enum class PracticeSubTab(val label: String) {
  DIAGNOSTIC("Діагностика"),
  ANALYTICS("Аналітика"),
}

enum class ProfileSubTab(val label: String) {
  CHRONICLE("Моя історія"),
  SUPPORT("Підтримка"),
  CAREER("Профорієнтація"),
}

sealed interface SubScreen {
  data class TopicLesson(val topicNumber: Int) : SubScreen
  data class OverviewLesson(val lessonId: String) : SubScreen
  data object MockNmtExam : SubScreen
}

@Immutable
data class AiChatMessage(
  val id: Long,
  val isUser: Boolean,
  val text: String,
)

@Immutable
data class AiChatUiState(
  val isOpen: Boolean = false,
  val topicContext: String? = null,
  val messages: List<AiChatMessage> = emptyList(),
  val streamingText: String = "",
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
)

@Immutable
data class TopicStatSummary(
  val topicNumber: Int,
  val topicTitle: String,
  val attempts: Int,
  val correct: Int,
  val accuracyPercent: Int,
)

@Immutable
data class QuizReviewItem(
  val question: String,
  val chosenOption: String,
  val correctOption: String,
  val isCorrect: Boolean,
  val explanation: String,
  val topicNumber: Int = 0,
  val category: String = "",
)

@Immutable
data class TopicQuizSession(
  val topicNumber: Int,
  val questions: List<QuizQuestionData>,
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val score: Int = 0,
  val review: List<QuizReviewItem> = emptyList(),
  val isFinished: Boolean = false,
) {
  val passed: Boolean
    get() = questions.isNotEmpty() && score >= kotlin.math.ceil(questions.size * 0.75).toInt()
}

@Immutable
data class MockExamSession(
  val isStarted: Boolean = false,
  val questions: List<QuizQuestionData> = emptyList(),
  val currentIndex: Int = 0,
  val answers: List<Int> = emptyList(),
  val startTimeMillis: Long = 0L,
  val durationMinutes: Int = 0,
  val isFinished: Boolean = false,
)

@Immutable
data class DiagnosticSession(
  val questions: List<QuizQuestionData> = VerHistCourseContent.buildDiagnosticQuestions(),
  val selectedAnswers: Map<Int, Int> = emptyMap(),
  val isSubmitted: Boolean = false,
  val score: Int = 0,
  val categoryResults: List<Pair<String, Pair<Int, Int>>> = emptyList(),
)

@Immutable
data class CareerTestSession(
  val isStarted: Boolean = false,
  val currentIndex: Int = 0,
  val answers: List<Int> = emptyList(),
  val isFinished: Boolean = false,
  val scores: List<Int> = listOf(0, 0, 0, 0),
)

@Immutable
data class VerHistUiState(
  val currentTab: AppTab = AppTab.HOME,
  val courseSubTab: CourseSubTab = CourseSubTab.TOPICS,
  val practiceSubTab: PracticeSubTab = PracticeSubTab.DIAGNOSTIC,
  val profileSubTab: ProfileSubTab = ProfileSubTab.CHRONICLE,
  val backStack: List<SubScreen> = emptyList(),
  val planSearchQuery: String = "",
  val selectedAssociationEra: String = "Усі періоди",
  val completedTopics: Set<Int> = emptySet(),
  val completedOverviews: Set<String> = emptySet(),
  val nextTopicNumber: Int = 1,
  val points: Int = 0,
  val streak: Int = 0,
  val selectedAvatar: String = "Княгиня Ольга",
  val totalAttempts: Int = 0,
  val overallAccuracyPercent: Int = 0,
  val strongTopics: List<TopicStatSummary> = emptyList(),
  val weakTopics: List<TopicStatSummary> = emptyList(),
  val testHistory: List<TestResultEntity> = emptyList(),
  val moodEntries: List<MoodEntryEntity> = emptyList(),
  val studyEvents: List<StudyEventEntity> = emptyList(),
  val careerFavorites: Set<Int> = emptySet(),
  val selectedSupportKey: String = "motivation",
  val topicQuizSession: TopicQuizSession? = null,
  val overviewQuizSession: TopicQuizSession? = null,
  val mockExamSession: MockExamSession = MockExamSession(),
  val diagnosticSession: DiagnosticSession = DiagnosticSession(),
  val careerTestSession: CareerTestSession = CareerTestSession(),
  val aiChat: AiChatUiState = AiChatUiState(),
  val statusMessage: String? = null,
)
