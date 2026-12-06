package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.AppTab
import com.example.ui.CourseSubTab
import com.example.ui.PracticeSubTab
import com.example.ui.ProfileSubTab
import com.example.ui.SubScreen
import com.example.ui.VerHistViewModel
import com.example.ui.components.AiAssistantSheet
import com.example.ui.components.VerHistTopHeader
import com.example.ui.screens.CourseScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MockNmtScreen
import com.example.ui.screens.OverviewLessonScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TopicDetailScreen
import com.example.ui.theme.VerHistGold
import com.example.ui.theme.VerHistNavy
import com.example.ui.theme.VerHistTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      VerHistTheme {
        VerHistApp()
      }
    }
  }
}

@Composable
fun VerHistApp(viewModel: VerHistViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.statusMessage) {
    val msg = uiState.statusMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearStatusMessage()
    }
  }

  val topSubScreen = uiState.backStack.lastOrNull()

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding(),
      )
    },
    floatingActionButton = {
      if (topSubScreen == null && !uiState.aiChat.isOpen) {
        ExtendedFloatingActionButton(
          onClick = { viewModel.openAiChat() },
          icon = {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "Запитати ШІ",
            )
          },
          text = { Text("Запитати ШІ") },
          containerColor = VerHistNavy,
          contentColor = VerHistGold,
          modifier =
            Modifier.navigationBarsPadding()
              .padding(bottom = 84.dp)
              .testTag("fab_ask_ai"),
        )
      }
    },
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      if (topSubScreen != null) {
        when (topSubScreen) {
          is SubScreen.TopicLesson ->
            TopicDetailScreen(
              topicNumber = topSubScreen.topicNumber,
              isCompleted = topSubScreen.topicNumber in uiState.completedTopics,
              nextTopicNumber = uiState.nextTopicNumber,
              quizSession = uiState.topicQuizSession,
              onSelectAnswer = viewModel::selectTopicQuizAnswer,
              onAdvanceQuiz = viewModel::advanceTopicQuiz,
              onRestartQuiz = viewModel::restartTopicQuiz,
              onCompleteTopic = viewModel::completeTopic,
              onBack = viewModel::navigateBack,
              onAskAi = viewModel::openAiChat,
            )
          is SubScreen.OverviewLesson ->
            OverviewLessonScreen(
              lessonId = topSubScreen.lessonId,
              isCompleted = topSubScreen.lessonId in uiState.completedOverviews,
              quizSession = uiState.overviewQuizSession,
              onSelectQuizAnswer = viewModel::selectOverviewQuizAnswer,
              onAdvanceQuiz = viewModel::advanceOverviewQuiz,
              onRestartQuiz = { viewModel.restartOverviewQuiz(topSubScreen.lessonId) },
              onMarkComplete = viewModel::completeOverviewLesson,
              onOpenDiagnostic = {
                viewModel.selectPracticeSubTab(PracticeSubTab.DIAGNOSTIC)
              },
              onBack = viewModel::navigateBack,
              onAskAi = viewModel::openAiChat,
            )
          is SubScreen.MockNmtExam ->
            MockNmtScreen(
              session = uiState.mockExamSession,
              onStartExam = viewModel::startMockExam,
              onAnswerQuestion = viewModel::answerMockQuestion,
              onBack = viewModel::navigateBack,
            )
        }
      } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val useRail = maxWidth >= 700.dp

          if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
              NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
              ) {
                AppTab.entries.forEach { tab ->
                  val selected = tab == uiState.currentTab
                  NavigationRailItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(tab) },
                    icon = {
                      Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.label,
                      )
                    },
                    label = { Text(tab.label) },
                    colors =
                      NavigationRailItemDefaults.colors(
                        selectedIconColor = VerHistNavy,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                      ),
                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                  )
                }
              }
              Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                VerHistTopHeader(
                  selectedAvatarName = uiState.selectedAvatar,
                  points = uiState.points,
                  onAvatarClick = { viewModel.selectProfileSubTab(ProfileSubTab.CHRONICLE) },
                )
                MainTabContent(
                  uiState = uiState,
                  viewModel = viewModel,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          } else {
            Column(modifier = Modifier.fillMaxSize()) {
              VerHistTopHeader(
                selectedAvatarName = uiState.selectedAvatar,
                points = uiState.points,
                onAvatarClick = { viewModel.selectProfileSubTab(ProfileSubTab.CHRONICLE) },
              )
              MainTabContent(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier.weight(1f),
              )
              NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
              ) {
                AppTab.entries.forEach { tab ->
                  val selected = tab == uiState.currentTab
                  NavigationBarItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(tab) },
                    icon = {
                      Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.label,
                      )
                    },
                    label = { Text(tab.label, maxLines = 1) },
                    colors =
                      NavigationBarItemDefaults.colors(
                        selectedIconColor = VerHistNavy,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                      ),
                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                  )
                }
              }
            }
          }
        }
      }
    }

    if (uiState.aiChat.isOpen) {
      AiAssistantSheet(
        aiChat = uiState.aiChat,
        onSendQuestion = viewModel::askAiQuestion,
        onClearChat = viewModel::clearAiChat,
        onDismiss = viewModel::closeAiChat,
      )
    }
  }
}

@Composable
private fun MainTabContent(
  uiState: com.example.ui.VerHistUiState,
  viewModel: VerHistViewModel,
  modifier: Modifier = Modifier,
) {
  Crossfade(
    targetState = uiState.currentTab,
    label = "tab_crossfade",
    modifier = modifier.fillMaxSize(),
  ) { tab ->
    when (tab) {
      AppTab.HOME ->
        HomeScreen(
          uiState = uiState,
          onStartDailyTopic = viewModel::openTopicLesson,
          onOpenDiagnostic = { viewModel.selectPracticeSubTab(PracticeSubTab.DIAGNOSTIC) },
          onOpenCourse = { viewModel.selectCourseSubTab(CourseSubTab.TOPICS) },
          onOpenAssociations = { viewModel.selectCourseSubTab(CourseSubTab.ASSOCIATIONS) },
          onOpenMockExam = viewModel::openMockNmt,
          onOpenSupport = { viewModel.selectProfileSubTab(ProfileSubTab.SUPPORT) },
          onOpenVideos = { viewModel.selectCourseSubTab(CourseSubTab.VIDEOS) },
          onOpenOverviewLesson = viewModel::openOverviewLesson,
          onAskAi = viewModel::openAiChat,
        )
      AppTab.COURSE ->
        CourseScreen(
          uiState = uiState,
          onSelectSubTab = viewModel::selectCourseSubTab,
          onSelectAssociationEra = viewModel::selectAssociationEra,
          onOpenTopic = viewModel::openTopicLesson,
          onOpenOverview = viewModel::openOverviewLesson,
          onOpenMockExam = viewModel::openMockNmt,
          onSearchQueryChange = viewModel::updatePlanSearch,
          onAskAi = viewModel::openAiChat,
        )
      AppTab.PRACTICE ->
        PracticeScreen(
          uiState = uiState,
          onSelectSubTab = viewModel::selectPracticeSubTab,
          onSelectDiagnosticAnswer = viewModel::selectDiagnosticAnswer,
          onSubmitDiagnostic = viewModel::submitDiagnostic,
          onResetDiagnostic = viewModel::resetDiagnostic,
          onOpenTopic = viewModel::openTopicLesson,
          onResetAllProgress = viewModel::resetAllProgress,
        )
      AppTab.PROFILE ->
        ProfileScreen(
          uiState = uiState,
          onSelectSubTab = viewModel::selectProfileSubTab,
          onSelectAvatar = viewModel::selectAvatar,
          onSelectSupportPrompt = viewModel::selectSupportPrompt,
          onRecordMood = viewModel::recordMood,
          onStartCareerTest = viewModel::startCareerTest,
          onAnswerCareerQuestion = viewModel::answerCareerQuestion,
          onToggleCareerFavorite = viewModel::toggleCareerFavorite,
        )
    }
  }
}

private fun tabIcon(tab: AppTab, selected: Boolean) =
  when (tab) {
    AppTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    AppTab.COURSE -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
    AppTab.PRACTICE -> if (selected) Icons.Filled.FactCheck else Icons.Outlined.FactCheck
    AppTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
  }
