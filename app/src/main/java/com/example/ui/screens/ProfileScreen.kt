package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.VerHistCourseContent
import com.example.ui.ProfileSubTab
import com.example.ui.VerHistUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.VerHistGoldButton
import com.example.ui.components.VerHistNavyButton
import com.example.ui.components.VerHistOutlineButton
import com.example.ui.components.VerHistPill
import com.example.ui.components.VerHistProgressMeter
import com.example.ui.components.VerHistSubTabBar
import com.example.ui.theme.VerHistGold
import com.example.ui.theme.VerHistGoldSubtle
import com.example.ui.theme.VerHistGreen
import com.example.ui.theme.VerHistGreenContainer
import com.example.ui.theme.VerHistNavy
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
  uiState: VerHistUiState,
  onSelectSubTab: (ProfileSubTab) -> Unit,
  onSelectAvatar: (String) -> Unit,
  onSelectSupportPrompt: (String) -> Unit,
  onRecordMood: (String) -> Unit,
  onStartCareerTest: () -> Unit,
  onAnswerCareerQuestion: (Int) -> Unit,
  onToggleCareerFavorite: (Int, Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    VerHistSubTabBar(
      items = ProfileSubTab.entries,
      selectedItem = uiState.profileSubTab,
      labelProvider = { it.label },
      onSelect = onSelectSubTab,
    )

    when (uiState.profileSubTab) {
      ProfileSubTab.CHRONICLE ->
        ChronicleAndAvatarView(uiState = uiState, onSelectAvatar = onSelectAvatar)
      ProfileSubTab.SUPPORT ->
        SupportCornerView(
          uiState = uiState,
          onSelectPrompt = onSelectSupportPrompt,
          onRecordMood = onRecordMood,
        )
      ProfileSubTab.CAREER ->
        CareerGuidanceView(
          uiState = uiState,
          onStartTest = onStartCareerTest,
          onAnswerQuestion = onAnswerCareerQuestion,
          onToggleFavorite = onToggleCareerFavorite,
        )
    }
  }
}

@Composable
private fun ChronicleAndAvatarView(
  uiState: VerHistUiState,
  onSelectAvatar: (String) -> Unit,
) {
  val activeAvatar =
    VerHistCourseContent.avatars.firstOrNull { it.name == uiState.selectedAvatar }
      ?: VerHistCourseContent.avatars.first()
  val bestTest = uiState.testHistory.maxByOrNull { it.score * 100 / it.total.coerceAtLeast(1) }
  val dateFmt = remember { SimpleDateFormat("dd.MM · HH:mm", Locale.forLanguageTag("uk-UA")) }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxSize(),
  ) {
    // Active Avatar & Summary
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SectionHeading(eyebrow = "Особистий літопис", title = "Моя історія")
        EditorialCard {
          Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Image(
              painter = painterResource(id = activeAvatar.drawableRes),
              contentDescription = "Обраний аватар: ${activeAvatar.name}",
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.size(84.dp)
                  .clip(CircleShape)
                  .border(2.5.dp, VerHistGold, CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
              VerHistPill(text = "Мій аватар")
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = activeAvatar.name,
                style = MaterialTheme.typography.titleLarge,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = activeAvatar.bio,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            MiniProfileStat(
              label = "Теми",
              value = "${uiState.completedTopics.size}/32",
              modifier = Modifier.weight(1f),
            )
            MiniProfileStat(
              label = "Бали",
              value = "${uiState.points}",
              modifier = Modifier.weight(1f),
            )
            MiniProfileStat(
              label = "Тести",
              value = "${uiState.testHistory.size}",
              modifier = Modifier.weight(1f),
            )
            MiniProfileStat(
              label = "Кращий",
              value = bestTest?.let { "${it.score}/${it.total}" } ?: "—",
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    // 17 Historical Avatars
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "Історичний аватар",
          style = MaterialTheme.typography.titleLarge,
        )
        Text(
          text =
            "Обери постать української історії. Ілюстрації створені в єдиному художньому стилі й не є архівними портретами.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(vertical = 4.dp),
        ) {
          items(VerHistCourseContent.avatars, key = { it.name }) { avatar ->
            val chosen = avatar.name == uiState.selectedAvatar
            Surface(
              color =
                if (chosen) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surface,
              shape = MaterialTheme.shapes.medium,
              border =
                BorderStroke(
                  width = if (chosen) 2.dp else 1.dp,
                  color = if (chosen) VerHistGold else MaterialTheme.colorScheme.outline,
                ),
              modifier =
                Modifier.width(156.dp)
                  .clickable { onSelectAvatar(avatar.name) }
                  .testTag("avatar_card_${avatar.name}"),
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(12.dp),
              ) {
                Image(
                  painter = painterResource(id = avatar.drawableRes),
                  contentDescription = "Художній портрет: ${avatar.name}",
                  contentScale = ContentScale.Crop,
                  modifier =
                    Modifier.size(78.dp)
                      .clip(CircleShape)
                      .border(1.5.dp, VerHistGold, CircleShape),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = avatar.name,
                  style = MaterialTheme.typography.titleSmall,
                  textAlign = TextAlign.Center,
                  maxLines = 2,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = avatar.bio,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                  maxLines = 3,
                )
              }
            }
          }
        }
      }
    }

    // Study Timeline ("Хроніка навчання")
    item {
      Text(
        text = "Хроніка навчання",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp),
      )
    }

    if (uiState.studyEvents.isEmpty()) {
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          Text(
            text = "Тут з’являтимуться твої навчальні події: завершені теми та пройдені тести.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    } else {
      items(uiState.studyEvents, key = { it.id }) { event ->
        EditorialCard(
          contentPadding = PaddingValues(14.dp),
          modifier = Modifier.widthIn(max = 900.dp),
        ) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(text = event.title, style = MaterialTheme.typography.titleSmall)
              Text(
                text = event.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              if (event.pointsDelta > 0) {
                VerHistPill(
                  text = "+${event.pointsDelta}",
                  containerColor = VerHistGreenContainer,
                  contentColor = VerHistGreen,
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = dateFmt.format(Date(event.timestampMillis)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MiniProfileStat(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.background,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SupportCornerView(
  uiState: VerHistUiState,
  onSelectPrompt: (String) -> Unit,
  onRecordMood: (String) -> Unit,
) {
  val activePrompt =
    VerHistCourseContent.supportPrompts.firstOrNull { it.key == uiState.selectedSupportKey }
      ?: VerHistCourseContent.supportPrompts.first()
  val dateFmt = remember { SimpleDateFormat("d MMMM · HH:mm", Locale.forLanguageTag("uk-UA")) }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SectionHeading(
          eyebrow = "Турбота про себе",
          title = "Твій простір підтримки",
        )
        Text(
          text = "Підтримка без тиску: відпочинок і невеликі кроки важливі.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        VerHistCourseContent.supportPrompts.forEach { prompt ->
          val selected = prompt.key == uiState.selectedSupportKey
          Surface(
            color =
              if (selected) MaterialTheme.colorScheme.secondaryContainer
              else MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            border =
              BorderStroke(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) VerHistGold else MaterialTheme.colorScheme.outline,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onSelectPrompt(prompt.key) }
                .testTag("support_prompt_${prompt.key}"),
          ) {
            Text(
              text = prompt.label,
              style = MaterialTheme.typography.titleSmall,
              modifier = Modifier.padding(14.dp),
            )
          }
        }

        EditorialCard(containerColor = VerHistGoldSubtle) {
          VerHistPill(text = "Підтримка поруч")
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = activePrompt.title,
            style = MaterialTheme.typography.titleLarge,
            color = VerHistNavy,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = activePrompt.message,
            style = MaterialTheme.typography.bodyLarge,
            color = VerHistNavy,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Твій результат не визначає твою цінність.",
            style = MaterialTheme.typography.bodySmall,
            color = VerHistNavy.copy(alpha = 0.75f),
          )
        }
      }
    }

    item {
      EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
        Text(
          text = "Як ти сьогодні почуваєшся?",
          style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Позначка необов’язкова та зберігається локально.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))
        val latestMood = uiState.moodEntries.firstOrNull()?.mood
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          VerHistCourseContent.moodOptions.forEach { mood ->
            FilterChip(
              selected = mood == latestMood,
              onClick = { onRecordMood(mood) },
              label = { Text(mood) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
              modifier = Modifier.testTag("mood_chip_$mood"),
            )
          }
        }

        if (uiState.moodEntries.isNotEmpty()) {
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = "Моя історія настрою",
            style = MaterialTheme.typography.titleSmall,
          )
          Spacer(modifier = Modifier.height(6.dp))
          uiState.moodEntries.take(10).forEach { entry ->
            Row(
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
            ) {
              Text(text = entry.mood, style = MaterialTheme.typography.bodyMedium)
              Text(
                text = dateFmt.format(Date(entry.timestampMillis)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CareerGuidanceView(
  uiState: VerHistUiState,
  onStartTest: () -> Unit,
  onAnswerQuestion: (Int) -> Unit,
  onToggleFavorite: (Int, Boolean) -> Unit,
) {
  val session = uiState.careerTestSession
  val questions = VerHistCourseContent.careerQuestions
  val groups = VerHistCourseContent.careerGroups

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SectionHeading(
          eyebrow = "Профорієнтація",
          title = "Мій майбутній шлях",
        )
        Text(
          text =
            "Тест допоможе дослідити інтереси. Це орієнтир, а не остаточний вибір професії.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        EditorialCard {
          when {
            !session.isStarted -> {
              Text(
                text = "25 коротких запитань про твої інтереси",
                style = MaterialTheme.typography.titleMedium,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text =
                  "Після проходження ти побачиш розподіл схильностей за 4 напрямами та приклади професій.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(14.dp))
              VerHistNavyButton(
                text = "Почати тест",
                onClick = onStartTest,
                modifier = Modifier.fillMaxWidth().testTag("start_career_test_button"),
              )
            }
            !session.isFinished -> {
              val q = questions.getOrNull(session.currentIndex)
              if (q != null) {
                VerHistPill(text = "Запитання ${session.currentIndex + 1} із ${questions.size}")
                Spacer(modifier = Modifier.height(8.dp))
                VerHistProgressMeter(
                  progress = session.currentIndex.toFloat() / questions.size.coerceAtLeast(1)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = q.question, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                q.options.forEachIndexed { idx, opt ->
                  Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier =
                      Modifier.fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clickable { onAnswerQuestion(idx) }
                        .testTag("career_option_$idx"),
                  ) {
                    Text(
                      text = opt,
                      style = MaterialTheme.typography.bodyMedium,
                      modifier = Modifier.padding(13.dp),
                    )
                  }
                }
              }
            }
            else -> {
              Text(
                text = "Результат: твої напрями інтересів",
                style = MaterialTheme.typography.titleLarge,
              )
              Spacer(modifier = Modifier.height(10.dp))
              val maxScore = session.scores.maxOrNull() ?: 0
              groups.forEachIndexed { idx, g ->
                val score = session.scores.getOrElse(idx) { 0 }
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                  Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text(
                      text = g.title,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = if (score == maxScore) FontWeight.Bold else FontWeight.Normal,
                      modifier = Modifier.weight(1f),
                    )
                    Text(text = "$score/25", style = MaterialTheme.typography.labelMedium)
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  VerHistProgressMeter(progress = score / 25f)
                }
              }
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "Рекомендовано дослідити:",
                style = MaterialTheme.typography.titleSmall,
              )
              groups.forEachIndexed { idx, g ->
                if (session.scores.getOrElse(idx) { 0 } == maxScore) {
                  Text(
                    text = "• ${g.title}: ${g.professions.joinToString(", ")}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 2.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(14.dp))
              VerHistGoldButton(
                text = "Пройти тест ще раз",
                onClick = onStartTest,
                modifier = Modifier.fillMaxWidth().testTag("restart_career_test_button"),
              )
            }
          }
        }
      }
    }

    item {
      Text(
        text = "Каталог напрямів",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp),
      )
    }

    items(VerHistCourseContent.careerFields, key = { it.index }) { field ->
      val isFav = field.index in uiState.careerFavorites
      EditorialCard(
        onClick = { onToggleFavorite(field.index, isFav) },
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.widthIn(max = 900.dp).testTag("career_field_${field.index}"),
      ) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(text = field.title, style = MaterialTheme.typography.titleSmall)
            Text(
              text = "Досліди напрям, освітні програми та пов’язані професії.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
            contentDescription = if (isFav) "У вибраному" else "Додати до обраного",
            tint = if (isFav) VerHistGold else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
