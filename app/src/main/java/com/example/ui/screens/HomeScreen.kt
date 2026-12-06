package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VerHistCourseContent
import com.example.ui.VerHistUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.VerHistGoldButton
import com.example.ui.components.VerHistNavyButton
import com.example.ui.components.VerHistOutlineButton
import com.example.ui.components.VerHistPill
import com.example.ui.components.VerHistProgressMeter
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.VerHistGold
import com.example.ui.theme.VerHistGreen
import com.example.ui.theme.VerHistGreenContainer
import com.example.ui.theme.VerHistNavy
import com.example.ui.theme.VerHistNavyLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
  uiState: VerHistUiState,
  onStartDailyTopic: (Int) -> Unit,
  onOpenDiagnostic: () -> Unit,
  onOpenCourse: () -> Unit,
  onOpenAssociations: () -> Unit,
  onOpenMockExam: () -> Unit,
  onOpenSupport: () -> Unit,
  onOpenVideos: () -> Unit,
  onOpenOverviewLesson: (String) -> Unit,
  onAskAi: (topicContext: String?, initialQuestion: String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val todayLabel = remember {
    SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("uk-UA")).format(Date())
  }
  val nextTopic =
    VerHistCourseContent.topics.getOrNull(uiState.nextTopicNumber - 1)
      ?: VerHistCourseContent.topics.first()
  val lastScoreLabel =
    uiState.testHistory.firstOrNull()?.let { "${it.score}/${it.total}" } ?: "—"

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 700.dp

    LazyColumn(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxSize(),
    ) {
      // Hero + Author row (side-by-side on tablets, stacked on phones)
      item {
        Column(
          modifier = Modifier.fillMaxWidth().widthIn(max = 960.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          if (isWide) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(16.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              HeroBannerCard(
                onStartClick = { onStartDailyTopic(uiState.nextTopicNumber) },
                modifier = Modifier.weight(1.3f),
              )
              AuthorWelcomeCard(
                onCheckKnowledge = onOpenDiagnostic,
                modifier = Modifier.weight(0.9f),
              )
            }
          } else {
            HeroBannerCard(onStartClick = { onStartDailyTopic(uiState.nextTopicNumber) })
            AuthorWelcomeCard(onCheckKnowledge = onOpenDiagnostic)
          }
        }
      }

      // 4 Stat Tiles
      item {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 960.dp)) {
          if (isWide) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              StatTile(
                label = "Завершені теми",
                value = "${uiState.completedTopics.size}/32",
                unit = "тем НМТ",
                modifier = Modifier.weight(1f),
              )
              StatTile(
                label = "Набрані бали",
                value = "${uiState.points}",
                unit = "балів",
                modifier = Modifier.weight(1f),
              )
              StatTile(
                label = "Навчальна серія",
                value = "${uiState.streak}",
                unit = "днів поспіль",
                modifier = Modifier.weight(1f),
              )
              StatTile(
                label = "Останній тест",
                value = lastScoreLabel,
                unit = "результат",
                modifier = Modifier.weight(1f),
              )
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                StatTile(
                  label = "Завершені теми",
                  value = "${uiState.completedTopics.size}/32",
                  unit = "тем НМТ",
                  modifier = Modifier.weight(1f),
                )
                StatTile(
                  label = "Набрані бали",
                  value = "${uiState.points}",
                  unit = "балів",
                  modifier = Modifier.weight(1f),
                )
              }
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                StatTile(
                  label = "Навчальна серія",
                  value = "${uiState.streak}",
                  unit = "днів поспіль",
                  modifier = Modifier.weight(1f),
                )
                StatTile(
                  label = "Останній тест",
                  value = lastScoreLabel,
                  unit = "результат",
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      // Next sequential topic ("Історія дня")
      item {
        Column(
          modifier = Modifier.fillMaxWidth().widthIn(max = 960.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SectionHeading(
            eyebrow = "Твій наступний крок",
            title = "Історія дня",
            trailing = todayLabel,
          )
          EditorialCard {
            val isCompleted = nextTopic.number in uiState.completedTopics
            Row(
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth(),
            ) {
              VerHistPill(text = "Підготовка до НМТ · ${nextTopic.number}/32")
              if (isCompleted) {
                VerHistPill(
                  text = "Завершено ✓",
                  containerColor = VerHistGreenContainer,
                  contentColor = VerHistGreen,
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "Тема ${nextTopic.number}: ${nextTopic.title}",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = nextTopic.summary,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            VerHistProgressMeter(
              progress = uiState.completedTopics.size / 32f,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              VerHistNavyButton(
                text = "Читати урок",
                onClick = { onStartDailyTopic(nextTopic.number) },
                modifier = Modifier.weight(1f).testTag("open_daily_lesson_button"),
              )
              VerHistOutlineButton(
                text = "Усі 32 теми",
                onClick = onOpenCourse,
                modifier = Modifier.testTag("open_all_topics_button"),
              )
            }
          }
        }
      }

      // Inline AI Q&A Window ("Запитати ШІ")
      item {
        var homeQuestion by rememberSaveable { mutableStateOf("") }
        EditorialCard(
          modifier = Modifier.fillMaxWidth().widthIn(max = 960.dp).testTag("home_ai_card"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = VerHistGold,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "ШІ-помічник з історії",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            VerHistPill(text = "Запитати ШІ")
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text =
              "Задай запитання про подію, постать або попроси асоціацію для дати — ШІ відповість українською.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            OutlinedTextField(
              value = homeQuestion,
              onValueChange = { homeQuestion = it },
              placeholder = { Text("Напр.: Як запам’ятати дату 1569?") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
              keyboardActions =
                KeyboardActions(
                  onSend = {
                    val q = homeQuestion.trim()
                    if (q.isNotEmpty()) {
                      onAskAi(null, q)
                      homeQuestion = ""
                    } else {
                      onAskAi(null, null)
                    }
                  }
                ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).testTag("home_ai_input"),
            )
            VerHistNavyButton(
              text = "Запитати",
              onClick = {
                val q = homeQuestion.trim()
                if (q.isNotEmpty()) {
                  onAskAi(null, q)
                  homeQuestion = ""
                } else {
                  onAskAi(null, null)
                }
              },
              modifier = Modifier.testTag("home_ai_send_button"),
            )
          }
        }
      }

      // Quick shortcuts to Associations, Mock NMT, Video Library, Support
      item {
        Column(
          modifier = Modifier.fillMaxWidth().widthIn(max = 960.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SectionHeading(
            eyebrow = "Інструменти підготовки",
            title = "Тренуйся комплексно",
          )
          if (isWide) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              QuickToolCard(
                icon = Icons.Default.Lightbulb,
                title = "Асоціації",
                subtitle = "Мнемоніка дат",
                onClick = onOpenAssociations,
                modifier = Modifier.weight(1f).testTag("home_associations_card"),
              )
              QuickToolCard(
                icon = Icons.Default.Assignment,
                title = "Пробний НМТ",
                subtitle = "32 завдання курсу",
                onClick = onOpenMockExam,
                modifier = Modifier.weight(1f).testTag("home_mock_nmt_card"),
              )
              QuickToolCard(
                icon = Icons.Default.PlayCircleOutline,
                title = "Відеотека",
                subtitle = "Добірки YouTube",
                onClick = onOpenVideos,
                modifier = Modifier.weight(1f).testTag("home_videos_card"),
              )
              QuickToolCard(
                icon = Icons.Default.Favorite,
                title = "Підтримка",
                subtitle = "Настрій і фокус",
                onClick = onOpenSupport,
                modifier = Modifier.weight(1f).testTag("home_support_card"),
              )
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                QuickToolCard(
                  icon = Icons.Default.Lightbulb,
                  title = "Асоціації",
                  subtitle = "Мнемоніка дат",
                  onClick = onOpenAssociations,
                  modifier = Modifier.weight(1f).testTag("home_associations_card"),
                )
                QuickToolCard(
                  icon = Icons.Default.Assignment,
                  title = "Пробний НМТ",
                  subtitle = "32 завдання курсу",
                  onClick = onOpenMockExam,
                  modifier = Modifier.weight(1f).testTag("home_mock_nmt_card"),
                )
              }
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                QuickToolCard(
                  icon = Icons.Default.PlayCircleOutline,
                  title = "Відеотека",
                  subtitle = "Добірки YouTube",
                  onClick = onOpenVideos,
                  modifier = Modifier.weight(1f).testTag("home_videos_card"),
                )
                QuickToolCard(
                  icon = Icons.Default.Favorite,
                  title = "Підтримка",
                  subtitle = "Настрій і фокус",
                  onClick = onOpenSupport,
                  modifier = Modifier.weight(1f).testTag("home_support_card"),
                )
              }
            }
          }
        }
      }

      // Featured Overview Lessons ("Популярні теми")
      item {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 960.dp)) {
          SectionHeading(
            eyebrow = "Обери напрям",
            title = "Популярні теми",
          )
        }
      }

      items(VerHistCourseContent.overviewLessons, key = { it.id }) { lesson ->
        val done = lesson.id in uiState.completedOverviews
        EditorialCard(
          onClick = { onOpenOverviewLesson(lesson.id) },
          modifier = Modifier.widthIn(max = 960.dp).testTag("overview_card_${lesson.id}"),
        ) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            VerHistPill(text = lesson.period)
            if (done) {
              VerHistPill(
                text = "Вивчено ✓",
                containerColor = VerHistGreenContainer,
                contentColor = VerHistGreen,
              )
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = lesson.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = lesson.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = if (done) "Повторити урок" else "Відкрити урок",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroBannerCard(
  onStartClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth().background(VerHistNavy)) {
      Image(
        painter = painterResource(id = R.drawable.img_hero_history_1796595674423),
        contentDescription = "Ілюстрація Софії Київської та історичної карти",
        contentScale = ContentScale.Crop,
        alpha = 0.34f,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    VerHistNavy.copy(alpha = 0.72f),
                    VerHistNavyLight.copy(alpha = 0.90f),
                  )
              )
            )
      )
      Column(modifier = Modifier.padding(24.dp)) {
        Text(
          text = "ІСТОРІЯ ПОЧИНАЄТЬСЯ СЬОГОДНІ",
          style = MaterialTheme.typography.labelSmall,
          color = VerHistGold,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Готуйся до НМТ.\nВивчай історію України.",
          fontFamily = PlayfairDisplayFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.displaySmall,
          color = Color.White,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text =
            "Послідовні уроки, тренувальні завдання та аналітика підготовки до НМТ. 10–15 хвилин щодня — і ти впевнено орієнтуєшся в історії України.",
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFFDCE3EE),
        )
        Spacer(modifier = Modifier.height(18.dp))
        VerHistGoldButton(
          text = "Почати урок дня →",
          onClick = onStartClick,
          modifier = Modifier.testTag("start_daily_button"),
        )
      }
    }
  }
}

@Composable
private fun AuthorWelcomeCard(
  onCheckKnowledge: () -> Unit,
  modifier: Modifier = Modifier,
) {
  EditorialCard(modifier = modifier) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_author_portrait),
        contentDescription = "Фото авторки проєкту VerHist",
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.size(width = 92.dp, height = 118.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
      )
      Column(modifier = Modifier.weight(1f)) {
        VerHistPill(text = "Твій історичний простір")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Вітаю у VerHist!",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text =
            "Навчайся у власному темпі, відстежуй результати та знаходь теми, які варто повторити.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))
        VerHistOutlineButton(
          text = "Перевірити знання",
          onClick = onCheckKnowledge,
          modifier = Modifier.testTag("author_diagnostic_button"),
        )
      }
    }
  }
}

@Composable
private fun StatTile(
  label: String,
  value: String,
  unit: String,
  modifier: Modifier = Modifier,
) {
  EditorialCard(
    contentPadding = PaddingValues(14.dp),
    modifier = modifier,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = value,
      fontFamily = PlayfairDisplayFamily,
      fontWeight = FontWeight.Bold,
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = unit,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun QuickToolCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.height(106.dp),
  ) {
    Column(
      verticalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.padding(12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(22.dp),
      )
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
    }
  }
}
