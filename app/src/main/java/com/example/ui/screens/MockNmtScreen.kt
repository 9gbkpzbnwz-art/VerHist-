package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.VerHistCourseContent
import com.example.ui.MockExamSession
import com.example.ui.components.EditorialCard
import com.example.ui.components.VerHistGoldButton
import com.example.ui.components.VerHistNavyButton
import com.example.ui.components.VerHistPill
import com.example.ui.components.VerHistProgressMeter
import com.example.ui.theme.VerHistGold
import com.example.ui.theme.VerHistGreen
import com.example.ui.theme.VerHistNavy
import com.example.ui.theme.VerHistRed

@Composable
fun MockNmtScreen(
  session: MockExamSession,
  onStartExam: () -> Unit,
  onAnswerQuestion: (Int) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  Column(modifier = modifier.fillMaxSize()) {
    Surface(color = VerHistNavy, contentColor = Color.White) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier.fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("mock_back_button")) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "До програми",
            tint = Color.White,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "ТРЕНУВАЛЬНИЙ ВАРІАНТ",
            style = MaterialTheme.typography.labelSmall,
            color = VerHistGold,
          )
          Text(
            text = "Пробний НМТ з історії України",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
          )
        }
      }
    }

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxSize().navigationBarsPadding(),
    ) {
      if (!session.isStarted) {
        item {
          EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
            VerHistPill(text = "32 завдання · 32 теми")
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "Готовність до тесту",
              style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text =
                "Тренувальний варіант на основі 32 тем курсу. 32 завдання, одна правильна відповідь, результат і розбір після завершення. Це авторський тренувальний варіант, не офіційний тест УЦОЯО.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Рекомендований час — до 90 хвилин. Можна завершити раніше.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
            VerHistGoldButton(
              text = "Почати пробний НМТ",
              onClick = onStartExam,
              modifier = Modifier.fillMaxWidth().testTag("start_mock_exam_button"),
            )
          }
        }
      } else if (!session.isFinished) {
        val currentQ = session.questions.getOrNull(session.currentIndex)
        if (currentQ != null) {
          item {
            EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
              Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                VerHistPill(text = "Тема ${currentQ.topicNumber}")
                Text(
                  text = "Завдання ${session.currentIndex + 1} із ${session.questions.size}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              VerHistProgressMeter(
                progress =
                  session.currentIndex.toFloat() / session.questions.size.coerceAtLeast(1)
              )
              Spacer(modifier = Modifier.height(16.dp))
              Text(
                text = currentQ.question,
                style = MaterialTheme.typography.titleLarge,
              )
              Spacer(modifier = Modifier.height(14.dp))
              currentQ.options.forEachIndexed { idx, opt ->
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier =
                    Modifier.fillMaxWidth()
                      .padding(vertical = 4.dp)
                      .clickable { onAnswerQuestion(idx) }
                      .testTag("mock_option_$idx"),
                ) {
                  Text(
                    text = opt,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(14.dp),
                  )
                }
              }
            }
          }
        }
      } else {
        val correctCount =
          session.questions.indices.count { idx ->
            session.answers.getOrNull(idx) == session.questions[idx].correctIndex
          }
        item {
          EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
            VerHistPill(text = "Варіант завершено")
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "Результат: $correctCount із ${session.questions.size}",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Витрачений час: ${session.durationMinutes} хв.",
              style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text =
                "Це тренувальний бал за цим набором завдань, не офіційний бал НМТ.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(14.dp))
            VerHistNavyButton(
              text = "Пройти ще раз",
              onClick = onStartExam,
              modifier = Modifier.fillMaxWidth().testTag("restart_mock_exam_button"),
            )
          }
        }

        item {
          Text(
            text = "Розбір відповідей",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp),
          )
        }

        itemsIndexed(session.questions) { idx, q ->
          val chosenIdx = session.answers.getOrNull(idx) ?: -1
          val ok = chosenIdx == q.correctIndex
          val topicTitle =
            VerHistCourseContent.topics.getOrNull(q.topicNumber - 1)?.title.orEmpty()
          EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
            Text(
              text = "${idx + 1}. ${q.question}",
              style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text =
                if (ok) "Правильно ✓"
                else "Правильна відповідь: ${q.options.getOrElse(q.correctIndex) { "" }}",
              style = MaterialTheme.typography.bodyMedium,
              color = if (ok) VerHistGreen else VerHistRed,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Тема ${q.topicNumber}: $topicTitle",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (q.explanation.isNotBlank()) {
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Пояснення: ${q.explanation}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}
