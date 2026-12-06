package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiTurn
import com.example.ai.VerHistAiAssistant
import com.example.data.VerHistCourseContent
import com.example.data.local.VerHistDatabase
import com.example.data.local.VerHistRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "VerHistViewModel"

class VerHistViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = VerHistRepository(VerHistDatabase.getInstance(application))
  private val aiAssistant = VerHistAiAssistant()
  private var aiJob: Job? = null

  private val localNavState = MutableStateFlow(LocalInteractionState())

  val uiState: StateFlow<VerHistUiState> =
    combine(
        repository.progress,
        repository.topicAttempts,
        repository.testResults,
        repository.moodEntries,
        repository.careerFavorites,
        repository.studyEvents,
        localNavState,
      ) { values ->
        @Suppress("UNCHECKED_CAST")
        val progress = values[0] as com.example.data.local.UserProgressEntity
        @Suppress("UNCHECKED_CAST")
        val attempts = values[1] as List<com.example.data.local.TopicAttemptEntity>
        @Suppress("UNCHECKED_CAST")
        val testResults = values[2] as List<com.example.data.local.TestResultEntity>
        @Suppress("UNCHECKED_CAST")
        val moods = values[3] as List<com.example.data.local.MoodEntryEntity>
        @Suppress("UNCHECKED_CAST")
        val favorites = values[4] as Set<Int>
        @Suppress("UNCHECKED_CAST")
        val events = values[5] as List<com.example.data.local.StudyEventEntity>
        val nav = values[6] as LocalInteractionState

        val completedTopics = VerHistRepository.parseIntCsv(progress.completedTopicsCsv)
        val completedOverviews = VerHistRepository.parseStringCsv(progress.completedOverviewsCsv)
        val nextTopic = (1..32).firstOrNull { it !in completedTopics } ?: 32

        val groupedAttempts = attempts.groupBy { it.topicNumber }
        val topicStats =
          groupedAttempts.map { (topicNum, list) ->
            val correctCount = list.count { it.isCorrect }
            val pct = if (list.isEmpty()) 0 else (correctCount * 100) / list.size
            val title =
              VerHistCourseContent.topics.getOrNull(topicNum - 1)?.title ?: "Тема $topicNum"
            TopicStatSummary(
              topicNumber = topicNum,
              topicTitle = title,
              attempts = list.size,
              correct = correctCount,
              accuracyPercent = pct,
            )
          }

        val totalAttemptsCount = attempts.size
        val totalCorrectCount = attempts.count { it.isCorrect }
        val overallAcc =
          if (totalAttemptsCount == 0) 0 else (totalCorrectCount * 100) / totalAttemptsCount

        VerHistUiState(
          currentTab = nav.currentTab,
          courseSubTab = nav.courseSubTab,
          practiceSubTab = nav.practiceSubTab,
          profileSubTab = nav.profileSubTab,
          backStack = nav.backStack,
          planSearchQuery = nav.planSearchQuery,
          selectedAssociationEra = nav.selectedAssociationEra,
          completedTopics = completedTopics,
          completedOverviews = completedOverviews,
          nextTopicNumber = nextTopic,
          points = progress.points,
          streak = progress.streak,
          selectedAvatar = progress.selectedAvatar,
          totalAttempts = totalAttemptsCount,
          overallAccuracyPercent = overallAcc,
          strongTopics =
            topicStats
              .filter { it.attempts >= 3 && it.accuracyPercent >= 75 }
              .sortedByDescending { it.accuracyPercent },
          weakTopics =
            topicStats
              .filter { it.attempts >= 3 && it.accuracyPercent < 60 }
              .sortedBy { it.accuracyPercent },
          testHistory = testResults,
          moodEntries = moods,
          studyEvents = events,
          careerFavorites = favorites,
          selectedSupportKey = nav.selectedSupportKey,
          topicQuizSession = nav.topicQuizSession,
          overviewQuizSession = nav.overviewQuizSession,
          mockExamSession = nav.mockExamSession,
          diagnosticSession = nav.diagnosticSession,
          careerTestSession = nav.careerTestSession,
          aiChat = nav.aiChat,
          statusMessage = nav.statusMessage,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VerHistUiState(),
      )

  fun selectTab(tab: AppTab) {
    localNavState.update { it.copy(currentTab = tab, backStack = emptyList()) }
  }

  fun selectCourseSubTab(subTab: CourseSubTab) {
    localNavState.update { it.copy(currentTab = AppTab.COURSE, courseSubTab = subTab, backStack = emptyList()) }
  }

  fun selectPracticeSubTab(subTab: PracticeSubTab) {
    localNavState.update { state ->
      val refreshedDiag =
        if (
          subTab == PracticeSubTab.DIAGNOSTIC &&
            (state.diagnosticSession.isSubmitted || state.diagnosticSession.selectedAnswers.isEmpty())
        ) {
          DiagnosticSession(questions = VerHistCourseContent.buildDiagnosticQuestions())
        } else {
          state.diagnosticSession
        }
      state.copy(
        currentTab = AppTab.PRACTICE,
        practiceSubTab = subTab,
        backStack = emptyList(),
        diagnosticSession = refreshedDiag,
      )
    }
  }

  fun selectProfileSubTab(subTab: ProfileSubTab) {
    localNavState.update { it.copy(currentTab = AppTab.PROFILE, profileSubTab = subTab, backStack = emptyList()) }
  }

  fun openTopicLesson(topicNumber: Int) {
    val quizQuestions = VerHistCourseContent.buildTopicQuiz(topicNumber)
    localNavState.update {
      it.copy(
        backStack = it.backStack + SubScreen.TopicLesson(topicNumber),
        topicQuizSession = TopicQuizSession(topicNumber = topicNumber, questions = quizQuestions),
      )
    }
  }

  fun openOverviewLesson(lessonId: String) {
    val mappedTopic = VerHistCourseContent.mappedTopicForOverview(lessonId)
    val quizQuestions = VerHistCourseContent.buildOverviewQuiz(lessonId)
    localNavState.update {
      it.copy(
        backStack = it.backStack + SubScreen.OverviewLesson(lessonId),
        overviewQuizSession = TopicQuizSession(topicNumber = mappedTopic, questions = quizQuestions),
      )
    }
  }

  fun openMockNmt() {
    localNavState.update {
      it.copy(
        backStack = it.backStack + SubScreen.MockNmtExam,
        mockExamSession = MockExamSession(),
      )
    }
  }

  fun navigateBack() {
    localNavState.update {
      if (it.backStack.isNotEmpty()) {
        it.copy(backStack = it.backStack.dropLast(1))
      } else {
        it
      }
    }
  }

  fun updatePlanSearch(query: String) {
    localNavState.update { it.copy(planSearchQuery = query) }
  }

  fun selectAssociationEra(era: String) {
    localNavState.update { it.copy(selectedAssociationEra = era) }
  }

  fun openAiChat(topicContext: String? = null, initialQuestion: String? = null) {
    localNavState.update {
      it.copy(
        aiChat =
          it.aiChat.copy(
            isOpen = true,
            topicContext = topicContext ?: it.aiChat.topicContext,
            errorMessage = null,
          )
      )
    }
    if (!initialQuestion.isNullOrBlank()) {
      askAiQuestion(initialQuestion)
    }
  }

  fun closeAiChat() {
    localNavState.update {
      it.copy(aiChat = it.aiChat.copy(isOpen = false))
    }
  }

  fun clearAiChat() {
    aiJob?.cancel()
    localNavState.update {
      it.copy(
        aiChat =
          AiChatUiState(
            isOpen = it.aiChat.isOpen,
            topicContext = it.aiChat.topicContext,
          )
      )
    }
  }

  fun askAiQuestion(rawQuestion: String) {
    val question = rawQuestion.trim()
    if (question.isEmpty() || localNavState.value.aiChat.isLoading) return

    val currentAi = localNavState.value.aiChat
    val previousTurns =
      currentAi.messages.map { msg -> AiTurn(isUser = msg.isUser, text = msg.text) }
    val userMessage =
      AiChatMessage(
        id = System.nanoTime(),
        isUser = true,
        text = question,
      )
    val updatedMessages = currentAi.messages + userMessage

    localNavState.update {
      it.copy(
        aiChat =
          currentAi.copy(
            messages = updatedMessages,
            streamingText = "",
            isLoading = true,
            errorMessage = null,
          )
      )
    }

    aiJob?.cancel()
    aiJob =
      viewModelScope.launch {
        try {
          var finalReply = ""
          aiAssistant
            .askStream(
              historyTurns = previousTurns,
              userQuestion = question,
              topicContext = currentAi.topicContext,
            )
            .collect { partial ->
              finalReply = partial
              localNavState.update { state ->
                state.copy(
                  aiChat =
                    state.aiChat.copy(
                      streamingText = partial,
                      isLoading = true,
                      errorMessage = null,
                    )
                )
              }
            }

          if (finalReply.isNotBlank()) {
            val aiMsg =
              AiChatMessage(
                id = System.nanoTime(),
                isUser = false,
                text = finalReply.trim(),
              )
            localNavState.update { state ->
              state.copy(
                aiChat =
                  state.aiChat.copy(
                    messages = state.aiChat.messages + aiMsg,
                    streamingText = "",
                    isLoading = false,
                    errorMessage = null,
                  )
              )
            }
          } else {
            localNavState.update { state ->
              state.copy(
                aiChat =
                  state.aiChat.copy(
                    streamingText = "",
                    isLoading = false,
                    errorMessage = "Не вдалося отримати відповідь від ШІ. Спробуй ще раз.",
                  )
              )
            }
          }
        } catch (e: TimeoutCancellationException) {
          Log.e(TAG, "AI chat timed out", e)
          localNavState.update { state ->
            state.copy(
              aiChat =
                state.aiChat.copy(
                  streamingText = "",
                  isLoading = false,
                  errorMessage = "Час очікування відповіді вичерпано. Перевір інтернет і спробуй ще раз.",
                )
            )
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.e(TAG, "AI chat failed", e)
          localNavState.update { state ->
            state.copy(
              aiChat =
                state.aiChat.copy(
                  streamingText = "",
                  isLoading = false,
                  errorMessage = e.localizedMessage ?: "Помилка з’єднання із ШІ.",
                )
            )
          }
        }
      }
  }

  // Topic Quiz actions
  fun selectTopicQuizAnswer(optionIndex: Int) {
    val currentQuiz = localNavState.value.topicQuizSession ?: return
    if (currentQuiz.selectedOptionIndex != null || currentQuiz.isFinished) return
    val q = currentQuiz.questions.getOrNull(currentQuiz.currentIndex) ?: return
    val isCorrect = optionIndex == q.correctIndex

    viewModelScope.launch { repository.recordTopicAttempt(currentQuiz.topicNumber, isCorrect) }

    val reviewItem =
      QuizReviewItem(
        question = q.question,
        chosenOption = q.options.getOrElse(optionIndex) { "" },
        correctOption = q.options.getOrElse(q.correctIndex) { "" },
        isCorrect = isCorrect,
        explanation = q.explanation,
        topicNumber = currentQuiz.topicNumber,
      )
    localNavState.update { state ->
      state.copy(
        topicQuizSession =
          currentQuiz.copy(
            selectedOptionIndex = optionIndex,
            score = currentQuiz.score + if (isCorrect) 1 else 0,
            review = currentQuiz.review + reviewItem,
          )
      )
    }
  }

  fun advanceTopicQuiz() {
    val currentQuiz = localNavState.value.topicQuizSession ?: return
    val nextIdx = currentQuiz.currentIndex + 1
    localNavState.update { state ->
      if (nextIdx < currentQuiz.questions.size) {
        state.copy(
          topicQuizSession =
            currentQuiz.copy(currentIndex = nextIdx, selectedOptionIndex = null)
        )
      } else {
        state.copy(topicQuizSession = currentQuiz.copy(isFinished = true))
      }
    }
  }

  fun restartTopicQuiz() {
    val currentQuiz = localNavState.value.topicQuizSession ?: return
    val refreshed = VerHistCourseContent.buildTopicQuiz(currentQuiz.topicNumber)
    localNavState.update {
      it.copy(topicQuizSession = TopicQuizSession(topicNumber = currentQuiz.topicNumber, questions = refreshed))
    }
  }

  // Overview Lesson 24-question Quiz actions
  fun selectOverviewQuizAnswer(optionIndex: Int) {
    val currentQuiz = localNavState.value.overviewQuizSession ?: return
    if (currentQuiz.selectedOptionIndex != null || currentQuiz.isFinished) return
    val q = currentQuiz.questions.getOrNull(currentQuiz.currentIndex) ?: return
    val isCorrect = optionIndex == q.correctIndex

    viewModelScope.launch { repository.recordTopicAttempt(currentQuiz.topicNumber, isCorrect) }

    val reviewItem =
      QuizReviewItem(
        question = q.question,
        chosenOption = q.options.getOrElse(optionIndex) { "" },
        correctOption = q.options.getOrElse(q.correctIndex) { "" },
        isCorrect = isCorrect,
        explanation = q.explanation,
        topicNumber = currentQuiz.topicNumber,
      )
    localNavState.update { state ->
      state.copy(
        overviewQuizSession =
          currentQuiz.copy(
            selectedOptionIndex = optionIndex,
            score = currentQuiz.score + if (isCorrect) 1 else 0,
            review = currentQuiz.review + reviewItem,
          )
      )
    }
  }

  fun advanceOverviewQuiz() {
    val currentQuiz = localNavState.value.overviewQuizSession ?: return
    val nextIdx = currentQuiz.currentIndex + 1
    localNavState.update { state ->
      if (nextIdx < currentQuiz.questions.size) {
        state.copy(
          overviewQuizSession =
            currentQuiz.copy(currentIndex = nextIdx, selectedOptionIndex = null)
        )
      } else {
        state.copy(overviewQuizSession = currentQuiz.copy(isFinished = true))
      }
    }
  }

  fun restartOverviewQuiz(lessonId: String) {
    val mappedTopic = VerHistCourseContent.mappedTopicForOverview(lessonId)
    val refreshed = VerHistCourseContent.buildOverviewQuiz(lessonId)
    localNavState.update {
      it.copy(overviewQuizSession = TopicQuizSession(topicNumber = mappedTopic, questions = refreshed))
    }
  }

  fun completeTopic(topicNumber: Int) {
    val currentState = uiState.value
    if (topicNumber != currentState.nextTopicNumber && topicNumber !in currentState.completedTopics) {
      localNavState.update {
        it.copy(
          statusMessage =
            "Дотримуйся послідовності курсу: спочатку заверши тему ${currentState.nextTopicNumber}."
        )
      }
      return
    }
    viewModelScope.launch {
      repository.completeTopic(topicNumber)
      localNavState.update {
        it.copy(
          backStack = it.backStack.dropLast(1),
          statusMessage = "Тему $topicNumber зараховано! +10 балів до рейтингу.",
        )
      }
    }
  }

  fun completeOverviewLesson(lessonId: String, title: String) {
    viewModelScope.launch {
      repository.completeOverviewLesson(lessonId, title)
      localNavState.update {
        it.copy(statusMessage = "Урок «$title» позначено як вивчений! +10 балів.")
      }
    }
  }

  // Mock NMT actions
  fun startMockExam() {
    val questions = VerHistCourseContent.buildMockNmtQuestions()
    localNavState.update {
      it.copy(
        mockExamSession =
          MockExamSession(
            isStarted = true,
            questions = questions,
            currentIndex = 0,
            answers = emptyList(),
            startTimeMillis = System.currentTimeMillis(),
          )
      )
    }
  }

  fun answerMockQuestion(optionIndex: Int) {
    val session = localNavState.value.mockExamSession
    if (!session.isStarted || session.isFinished) return
    val currentQ = session.questions.getOrNull(session.currentIndex) ?: return
    val isCorrect = optionIndex == currentQ.correctIndex

    viewModelScope.launch {
      if (currentQ.topicNumber > 0) {
        repository.recordTopicAttempt(currentQ.topicNumber, isCorrect)
      }
    }

    val updatedAnswers = session.answers + optionIndex
    val nextIndex = session.currentIndex + 1
    if (nextIndex < session.questions.size) {
      localNavState.update {
        it.copy(
          mockExamSession = session.copy(currentIndex = nextIndex, answers = updatedAnswers)
        )
      }
    } else {
      val mins =
        ((System.currentTimeMillis() - session.startTimeMillis) / 60000L)
          .toInt()
          .coerceAtLeast(1)
      val correctCount =
        session.questions.indices.count { idx ->
          updatedAnswers.getOrNull(idx) == session.questions[idx].correctIndex
        }
      viewModelScope.launch {
        repository.saveMockExamResult(correctCount, session.questions.size, mins)
      }
      localNavState.update {
        it.copy(
          mockExamSession =
            session.copy(
              answers = updatedAnswers,
              durationMinutes = mins,
              isFinished = true,
            )
        )
      }
    }
  }

  // Diagnostic Quiz actions
  fun selectDiagnosticAnswer(questionIndex: Int, optionIndex: Int) {
    localNavState.update { state ->
      if (state.diagnosticSession.isSubmitted) state
      else {
        state.copy(
          diagnosticSession =
            state.diagnosticSession.copy(
              selectedAnswers = state.diagnosticSession.selectedAnswers + (questionIndex to optionIndex)
            )
        )
      }
    }
  }

  fun submitDiagnostic() {
    val questions = localNavState.value.diagnosticSession.questions
    val selected = localNavState.value.diagnosticSession.selectedAnswers
    if (selected.size < questions.size) {
      val missing = questions.size - selected.size
      localNavState.update {
        it.copy(statusMessage = "Залишилося відповісти на $missing запитань діагностики.")
      }
      return
    }
    var score = 0
    val catMap = linkedMapOf<String, Pair<Int, Int>>()
    questions.forEachIndexed { idx, q ->
      val ok = selected[idx] == q.correctIndex
      if (ok) score++
      val prev = catMap[q.category] ?: (0 to 0)
      catMap[q.category] = (prev.first + if (ok) 1 else 0) to (prev.second + 1)
    }
    val breakdown = catMap.entries.map { it.key to it.value }
    val summary = breakdown.joinToString(" · ") { "${it.first}: ${it.second.first}/${it.second.second}" }
    viewModelScope.launch { repository.saveDiagnosticResult(score, questions.size, summary) }
    localNavState.update {
      it.copy(
        diagnosticSession =
          it.diagnosticSession.copy(
            isSubmitted = true,
            score = score,
            categoryResults = breakdown,
          )
      )
    }
  }

  fun resetDiagnostic() {
    localNavState.update {
      it.copy(
        diagnosticSession =
          DiagnosticSession(questions = VerHistCourseContent.buildDiagnosticQuestions())
      )
    }
  }

  // Profile, Support, Mood, Career actions
  fun selectAvatar(avatarName: String) {
    viewModelScope.launch {
      repository.selectAvatar(avatarName)
      localNavState.update { it.copy(statusMessage = "Обрано аватар: $avatarName") }
    }
  }

  fun selectSupportPrompt(key: String) {
    localNavState.update { it.copy(selectedSupportKey = key) }
  }

  fun recordMood(mood: String) {
    viewModelScope.launch {
      repository.addMoodEntry(mood)
      localNavState.update { it.copy(statusMessage = "Настрій «$mood» збережено") }
    }
  }

  fun startCareerTest() {
    localNavState.update {
      it.copy(careerTestSession = CareerTestSession(isStarted = true))
    }
  }

  fun answerCareerQuestion(optionIndex: Int) {
    val session = localNavState.value.careerTestSession
    val newAnswers = session.answers + optionIndex
    val nextIdx = session.currentIndex + 1
    if (nextIdx < VerHistCourseContent.careerQuestions.size) {
      localNavState.update {
        it.copy(careerTestSession = session.copy(currentIndex = nextIdx, answers = newAnswers))
      }
    } else {
      val scores = MutableList(4) { 0 }
      newAnswers.forEach { if (it in 0..3) scores[it]++ }
      viewModelScope.launch { repository.saveCareerResult(scores) }
      localNavState.update {
        it.copy(
          careerTestSession =
            session.copy(
              answers = newAnswers,
              isFinished = true,
              scores = scores,
            )
        )
      }
    }
  }

  fun toggleCareerFavorite(fieldIndex: Int, isCurrentlyFavorite: Boolean) {
    viewModelScope.launch { repository.toggleCareerFavorite(fieldIndex, isCurrentlyFavorite) }
  }

  fun resetAllProgress() {
    viewModelScope.launch {
      repository.resetAllProgress()
      localNavState.update {
        it.copy(
          diagnosticSession = DiagnosticSession(),
          mockExamSession = MockExamSession(),
          careerTestSession = CareerTestSession(),
          statusMessage = "Увесь локальний прогрес скинуто.",
        )
      }
    }
  }

  fun clearStatusMessage() {
    localNavState.update { it.copy(statusMessage = null) }
  }

  private data class LocalInteractionState(
    val currentTab: AppTab = AppTab.HOME,
    val courseSubTab: CourseSubTab = CourseSubTab.TOPICS,
    val practiceSubTab: PracticeSubTab = PracticeSubTab.DIAGNOSTIC,
    val profileSubTab: ProfileSubTab = ProfileSubTab.CHRONICLE,
    val backStack: List<SubScreen> = emptyList(),
    val planSearchQuery: String = "",
    val selectedAssociationEra: String = "Усі періоди",
    val selectedSupportKey: String = "motivation",
    val topicQuizSession: TopicQuizSession? = null,
    val overviewQuizSession: TopicQuizSession? = null,
    val mockExamSession: MockExamSession = MockExamSession(),
    val diagnosticSession: DiagnosticSession = DiagnosticSession(),
    val careerTestSession: CareerTestSession = CareerTestSession(),
    val aiChat: AiChatUiState = AiChatUiState(),
    val statusMessage: String? = null,
  )
}
