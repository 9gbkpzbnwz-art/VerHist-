package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.VerHistCourseContent
import com.example.ui.PracticeSubTab
import com.example.ui.VerHistUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.VerHistGoldButton
import com.example.ui.components.VerHistNavyButton
import com.example.ui.components.VerHistOutlineButton
import com.example.ui.components.VerHistPill
import com.example.ui.components.VerHistProgressMeter
import com.example.ui.components.VerHistSubTabBar
import com.example.ui.theme.VerHistGreen
import com.example.ui.theme.VerHistGreenContainer
import com.example.ui.theme.VerHistRed
import com.example.ui.theme.VerHistRedContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PracticeScreen(
  uiState: VerHistUiState,
  onSelectSubTab: (PracticeSubTab) -> Unit,
  onSelectDiagnosticAnswer: (Int, Int) -> Unit,
  onSubmitDiagnostic: () -> Unit,
  onResetDiagnostic: () -> Unit,
  onOpenTopic: (Int) -> Unit,
  onResetAllProgress: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    VerHistSubTabBar(
      items = PracticeSubTab.entries,
      selectedItem = uiState.practiceSubTab,
      labelProvider = { it.label },
      onSelect = onSelectSubTab,
    )

    when (uiState.practiceSubTab) {
      PracticeSubTab.DIAGNOSTIC ->
        DiagnosticView(
          uiState = uiState,
          onSelectAnswer = onSelectDiagnosticAnswer,
          onSubmit = onSubmitDiagnostic,
          onReset = onResetDiagnostic,
        )
      PracticeSubTab.ANALYTICS ->
        AnalyticsView(
          uiState = uiState,
          onOpenTopic = onOpenTopic,
          onResetAllProgress = onResetAllProgress,
        )
    }
  }
}

@Composable
private fun DiagnosticView(
  uiState: VerHistUiState,
  onSelectAnswer: (Int, Int) -> Unit,
  onSubmit: () -> Unit,
  onReset: () -> Unit,
) {
  val session = uiState.diagnosticSession
  val questions = session.questions

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          SectionHeading(
            eyebrow = "Діагностика знань",
            title = "Знайди сильні сторони",
            modifier = Modifier.weight(1f),
          )
          VerHistPill(text = "${questions.size} запитань")
        }
        Text(
          text =
            "Відповідай самостійно — щоразу формується оновлений набір із 12 запитань за 6 напрямами: Русь-Україна, Козацька доба, Революція, Радянська, Незалежна та Сучасна Україна.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        VerHistOutlineButton(
          text = "Оновити набір запитань",
          onClick = onReset,
          modifier = Modifier.testTag("refresh_diagnostic_button"),
        )
      }
    }

    if (session.isSubmitted) {
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          VerHistPill(
            text = "Діагностику завершено",
            containerColor = VerHistGreenContainer,
            contentColor = VerHistGreen,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Результат: ${session.score} із ${questions.size}",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(12.dp))
          session.categoryResults.forEach { (cat, pair) ->
            val (correct, total) = pair
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
              Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(text = cat, style = MaterialTheme.typography.labelLarge)
                Text(
                  text = "$correct/$total",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              VerHistProgressMeter(
                progress = correct.toFloat() / total.coerceAtLeast(1),
                barColor = if (correct == total) VerHistGreen else MaterialTheme.colorScheme.secondary,
              )
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
          VerHistGoldButton(
            text = "Пройти діагностику ще раз",
            onClick = onReset,
            modifier = Modifier.fillMaxWidth().testTag("diagnostic_retry_button"),
          )
        }
      }
    }

    itemsIndexed(questions) { qIndex, q ->
      val chosen = session.selectedAnswers[qIndex]
      EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          VerHistPill(text = q.category)
          Text(
            text = "${qIndex + 1}/${questions.size}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "${qIndex + 1}. ${q.question}",
          style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(10.dp))
        q.options.forEachIndexed { oIndex, opt ->
          val isSelected = chosen == oIndex
          val isCorrect = oIndex == q.correctIndex
          val bgColor =
            when {
              !session.isSubmitted && isSelected -> MaterialTheme.colorScheme.secondaryContainer
              session.isSubmitted && isCorrect -> VerHistGreenContainer
              session.isSubmitted && isSelected && !isCorrect -> VerHistRedContainer
              else -> MaterialTheme.colorScheme.surface
            }
          val borderColor =
            when {
              !session.isSubmitted && isSelected -> MaterialTheme.colorScheme.secondary
              session.isSubmitted && isCorrect -> VerHistGreen
              session.isSubmitted && isSelected && !isCorrect -> VerHistRed
              else -> MaterialTheme.colorScheme.outline
            }

          Surface(
            color = bgColor,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, borderColor),
            modifier =
              Modifier.fillMaxWidth()
                .padding(vertical = 3.dp)
                .clickable(enabled = !session.isSubmitted) {
                  onSelectAnswer(qIndex, oIndex)
                },
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
              RadioButton(
                selected = isSelected,
                onClick =
                  if (session.isSubmitted) null
                  else {
                    { onSelectAnswer(qIndex, oIndex) }
                  },
              )
              Text(text = opt, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
        if (session.isSubmitted && q.explanation.isNotBlank()) {
          Spacer(modifier = Modifier.height(8.dp))
          val wasRight = chosen == q.correctIndex
          Surface(
            color = if (wasRight) VerHistGreenContainer else VerHistRedContainer,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, if (wasRight) VerHistGreen else VerHistRed),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = if (wasRight) "Пояснення:" else "Розбір:",
                style = MaterialTheme.typography.labelMedium,
                color = if (wasRight) VerHistGreen else VerHistRed,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = q.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    if (!session.isSubmitted) {
      item {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp)) {
          Text(
            text =
              "Відповіли на ${session.selectedAnswers.size} із ${questions.size} запитань",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(8.dp))
          VerHistNavyButton(
            text = "Завершити тест і побачити результат",
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth().testTag("submit_diagnostic_button"),
          )
        }
      }
    }
  }
}

@Composable
private fun AnalyticsView(
  uiState: VerHistUiState,
  onOpenTopic: (Int) -> Unit,
  onResetAllProgress: () -> Unit,
) {
  var showResetDialog by remember { mutableStateOf(false) }
  val dateFmt = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("uk-UA")) }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text("Скинути прогрес?") },
      text = {
        Text("Усі пройдені теми, бали, результати тестів і записи настрою будуть видалені з цього пристрою.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            showResetDialog = false
            onResetAllProgress()
          }
        ) {
          Text("Скинути", color = VerHistRed)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) { Text("Скасувати") }
      },
    )
  }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          SectionHeading(
            eyebrow = "Твоя статистика",
            title = "Моя аналітика",
            modifier = Modifier.weight(1f),
          )
          VerHistOutlineButton(
            text = "Скинути",
            contentColor = VerHistRed,
            onClick = { showResetDialog = true },
            modifier = Modifier.testTag("reset_progress_button"),
          )
        }

        EditorialCard {
          Text(
            text = "Загальна картина",
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text =
              "Пройдено ${uiState.completedTopics.size} із 32 тем · Відповідей у тестах: ${uiState.totalAttempts} · Точність: ${uiState.overallAccuracyPercent}%",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(10.dp))
          VerHistProgressMeter(progress = uiState.completedTopics.size / 32f)
        }
      }
    }

    // Strong topics
    item {
      EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
        VerHistPill(
          text = "Сильні теми",
          containerColor = VerHistGreenContainer,
          contentColor = VerHistGreen,
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (uiState.strongTopics.isEmpty()) {
          Text(
            text =
              "Для виділення сильних тем потрібно щонайменше 3 тестові відповіді в темі з точністю від 75%.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          uiState.strongTopics.forEach { stat ->
            Row(
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            ) {
              Text(
                text = "${stat.topicNumber}. ${stat.topicTitle}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "${stat.accuracyPercent}%",
                style = MaterialTheme.typography.labelLarge,
                color = VerHistGreen,
              )
            }
          }
        }
      }
    }

    // Weak topics
    item {
      EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
        VerHistPill(
          text = "Теми для повторення",
          containerColor = VerHistRedContainer,
          contentColor = VerHistRed,
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (uiState.weakTopics.isEmpty()) {
          Text(
            text =
              "Поки немає тем, які потребують термінового повторення (потрібно щонайменше 3 відповіді в темі та результат нижче 60%).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          uiState.weakTopics.forEach { stat ->
            Row(
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                  text = "${stat.topicNumber}. ${stat.topicTitle}",
                  style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                  text = "Точність: ${stat.accuracyPercent}% (${stat.correct}/${stat.attempts})",
                  style = MaterialTheme.typography.bodySmall,
                  color = VerHistRed,
                )
              }
              VerHistOutlineButton(
                text = "Повторити",
                onClick = { onOpenTopic(stat.topicNumber) },
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        val nextTitle =
          VerHistCourseContent.topics.getOrNull(uiState.nextTopicNumber - 1)?.title.orEmpty()
        Text(
          text =
            if (uiState.completedTopics.size >= 32) {
              "Усі 32 теми завершено — час комплексного повторення."
            } else {
              "Наступний урок за програмою: тема ${uiState.nextTopicNumber} — $nextTitle"
            },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Recent test history
    item {
      Text(
        text = "Останні результати тестів",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp),
      )
    }

    if (uiState.testHistory.isEmpty()) {
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          Text(
            text = "Тут з’являться результати діагностики та пробного НМТ.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    } else {
      items(uiState.testHistory, key = { it.id }) { res ->
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            VerHistPill(
              text = if (res.testType == "MOCK_NMT") "Пробний НМТ" else "Діагностика"
            )
            Text(
              text = dateFmt.format(Date(res.timestampMillis)),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Результат: ${res.score} із ${res.total}",
            style = MaterialTheme.typography.titleMedium,
          )
          if (res.categorySummary.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = res.categorySummary,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
