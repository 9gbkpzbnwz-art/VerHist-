package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TopicData
import com.example.data.VerHistAssociations
import com.example.data.VerHistCourseContent
import com.example.ui.CourseSubTab
import com.example.ui.VerHistUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.VerHistGoldButton
import com.example.ui.components.VerHistOutlineButton
import com.example.ui.components.VerHistPill
import com.example.ui.components.VerHistProgressMeter
import com.example.ui.components.VerHistSubTabBar
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.VerHistGold
import com.example.ui.theme.VerHistGoldSubtle
import com.example.ui.theme.VerHistGreen
import com.example.ui.theme.VerHistGreenContainer
import com.example.ui.theme.VerHistNavy
import com.example.ui.theme.VerHistNavyLight

@Composable
fun CourseScreen(
  uiState: VerHistUiState,
  onSelectSubTab: (CourseSubTab) -> Unit,
  onSelectAssociationEra: (String) -> Unit,
  onOpenTopic: (Int) -> Unit,
  onOpenOverview: (String) -> Unit,
  onOpenMockExam: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onAskAi: (topicContext: String?, initialQuestion: String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    VerHistSubTabBar(
      items = CourseSubTab.entries,
      selectedItem = uiState.courseSubTab,
      labelProvider = { it.label },
      onSelect = onSelectSubTab,
    )

    when (uiState.courseSubTab) {
      CourseSubTab.TOPICS ->
        TopicsCourseList(
          uiState = uiState,
          onOpenTopic = onOpenTopic,
          onOpenMockExam = onOpenMockExam,
        )
      CourseSubTab.ASSOCIATIONS ->
        AssociationsView(
          selectedEra = uiState.selectedAssociationEra,
          onSelectEra = onSelectAssociationEra,
          onOpenTopic = onOpenTopic,
          onAskAi = onAskAi,
        )
      CourseSubTab.PLAN ->
        StudyPlanView(
          uiState = uiState,
          onSearchQueryChange = onSearchQueryChange,
          onOpenTopic = onOpenTopic,
        )
      CourseSubTab.VIDEOS -> VideoLibraryView()
      CourseSubTab.OVERVIEWS ->
        OverviewLessonsView(
          completedOverviews = uiState.completedOverviews,
          onOpenOverview = onOpenOverview,
        )
    }
  }
}

@Composable
private fun TopicsCourseList(
  uiState: VerHistUiState,
  onOpenTopic: (Int) -> Unit,
  onOpenMockExam: () -> Unit,
) {
  val completedCount = uiState.completedTopics.size
  val nextTopic =
    VerHistCourseContent.topics.getOrNull(uiState.nextTopicNumber - 1)

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 960.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SectionHeading(
          eyebrow = "Послідовне навчання",
          title = "Програма НМТ: 32 теми",
        )
        Text(
          text =
            "Послідовне навчання від теми 1 до теми 32. Повторення пройдених тем не змінює основну чергу.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        EditorialCard {
          Text(
            text = "Завершено $completedCount із 32 тем",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text =
              if (completedCount >= 32) {
                "Усі 32 теми завершено! Час комплексного повторення."
              } else {
                "Наступна тема: ${uiState.nextTopicNumber}. ${nextTopic?.title.orEmpty()}"
              },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(10.dp))
          VerHistProgressMeter(progress = completedCount / 32f)
          Spacer(modifier = Modifier.height(14.dp))
          VerHistGoldButton(
            text = "Пробний НМТ · 32 завдання",
            onClick = onOpenMockExam,
            modifier = Modifier.fillMaxWidth().testTag("course_open_mock_button"),
          )
        }
      }
    }

    items(VerHistCourseContent.topics, key = { it.number }) { topic ->
      TopicRowCard(
        topic = topic,
        isCompleted = topic.number in uiState.completedTopics,
        isNext = topic.number == uiState.nextTopicNumber && topic.number !in uiState.completedTopics,
        onClick = { onOpenTopic(topic.number) },
      )
    }
  }
}

@Composable
private fun TopicRowCard(
  topic: TopicData,
  isCompleted: Boolean,
  isNext: Boolean,
  onClick: () -> Unit,
) {
  EditorialCard(
    onClick = onClick,
    modifier = Modifier.widthIn(max = 960.dp).testTag("topic_card_${topic.number}"),
  ) {
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      VerHistPill(text = "Тема ${topic.number}")
      when {
        isCompleted ->
          VerHistPill(
            text = "Завершено ✓",
            containerColor = VerHistGreenContainer,
            contentColor = VerHistGreen,
          )
        isNext -> VerHistPill(text = "Наступна тема")
        else ->
          VerHistPill(
            text = "У черзі",
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
      }
    }
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = topic.title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = topic.summary,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun StudyPlanView(
  uiState: VerHistUiState,
  onSearchQueryChange: (String) -> Unit,
  onOpenTopic: (Int) -> Unit,
) {
  val completedCount = uiState.completedTopics.size
  val pct = (completedCount * 100) / 32
  val q = uiState.planSearchQuery.trim().lowercase()
  val filtered =
    VerHistCourseContent.topics.filter {
      q.isBlank() || it.title.lowercase().contains(q) || "тема ${it.number}".contains(q)
    }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 960.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SectionHeading(
          eyebrow = "Навчальний маршрут",
          title = "Мій план НМТ",
        )
        EditorialCard {
          Text(
            text = "Завершено $completedCount із 32 тем · $pct%",
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(modifier = Modifier.height(8.dp))
          VerHistProgressMeter(progress = completedCount / 32f)
          Spacer(modifier = Modifier.height(8.dp))
          val nextTopic = VerHistCourseContent.topics.getOrNull(uiState.nextTopicNumber - 1)
          Text(
            text =
              if (completedCount >= 32) {
                "Усі теми завершено. Наступний крок — комплексне повторення та пробні варіанти НМТ."
              } else {
                "Наступна тема: ${uiState.nextTopicNumber}. ${nextTopic?.title.orEmpty()}"
              },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        OutlinedTextField(
          value = uiState.planSearchQuery,
          onValueChange = onSearchQueryChange,
          label = { Text("Знайти тему") },
          placeholder = { Text("Наприклад: Русь, козацтво, революція") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          trailingIcon = {
            if (uiState.planSearchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchQueryChange("") }) {
                Icon(Icons.Default.Close, contentDescription = "Очистити пошук")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("plan_search_input"),
        )
      }
    }

    if (filtered.isEmpty()) {
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 960.dp)) {
          Text(
            text = "За цим запитом тем не знайдено.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    } else {
      items(filtered, key = { it.number }) { topic ->
        val done = topic.number in uiState.completedTopics
        val isNext = topic.number == uiState.nextTopicNumber && !done
        EditorialCard(
          onClick = { onOpenTopic(topic.number) },
          modifier = Modifier.widthIn(max = 960.dp),
        ) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              VerHistPill(
                text =
                  when {
                    done -> "Завершено"
                    isNext -> "Наступна тема"
                    else -> "У черзі"
                  },
                containerColor =
                  if (done) VerHistGreenContainer
                  else if (isNext) MaterialTheme.colorScheme.secondaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant,
                contentColor =
                  if (done) VerHistGreen
                  else if (isNext) MaterialTheme.colorScheme.onSecondaryContainer
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "${topic.number}. ${topic.title}",
                style = MaterialTheme.typography.titleSmall,
              )
            }
            VerHistOutlineButton(
              text =
                when {
                  done -> "Повторити"
                  isNext -> "Відкрити"
                  else -> "Огляд"
                },
              onClick = { onOpenTopic(topic.number) },
            )
          }
        }
      }
    }

    item {
      EditorialCard(modifier = Modifier.widthIn(max = 960.dp)) {
        Text(
          text = "Як читати план",
          style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "• Завершено — тему зараховано після контрольного тесту.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "• Наступна тема — перша незавершена тема в програмі.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "• У черзі — наступні теми відкриваються послідовно.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun VideoLibraryView() {
  val context = LocalContext.current
  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Column(modifier = Modifier.fillMaxWidth().widthIn(max = 960.dp)) {
        SectionHeading(eyebrow = "Дивись і навчайся", title = "Відеотека")
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text =
            "Добірки відкривають відеоматеріали на YouTube за відповідними темами НМТ. Перевіряй автора та джерела відео.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    items(VerHistCourseContent.videos, key = { it.title }) { video ->
      EditorialCard(
        onClick = {
          val url =
            "https://www.youtube.com/results?search_query=${Uri.encode(video.searchQuery)}"
          val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
          runCatching { context.startActivity(intent) }.onFailure {
            Toast.makeText(
                context,
                "Не знайдено браузер або додаток YouTube",
                Toast.LENGTH_SHORT,
              )
              .show()
          }
        },
        modifier = Modifier.widthIn(max = 960.dp).testTag("video_card_${video.title}"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          VerHistPill(text = "Відеоурок")
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = "Відкрити на YouTube",
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.PlayCircleFilled,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = video.title,
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Знайти відео на YouTube: ${video.searchQuery}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OverviewLessonsView(
  completedOverviews: Set<String>,
  onOpenOverview: (String) -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Column(modifier = Modifier.fillMaxWidth().widthIn(max = 960.dp)) {
        SectionHeading(
          eyebrow = "Навчальна бібліотека",
          title = "Історичні огляди",
        )
      }
    }
    items(VerHistCourseContent.overviewLessons, key = { it.id }) { lesson ->
      val done = lesson.id in completedOverviews
      EditorialCard(
        onClick = { onOpenOverview(lesson.id) },
        modifier = Modifier.widthIn(max = 960.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          VerHistPill(text = lesson.period)
          if (done) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = "Вивчено",
              tint = VerHistGreen,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = lesson.title, style = MaterialTheme.typography.titleLarge)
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
          Spacer(modifier = Modifier.width(4.dp))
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssociationsView(
  selectedEra: String,
  onSelectEra: (String) -> Unit,
  onOpenTopic: (Int) -> Unit,
  onAskAi: (topicContext: String?, initialQuestion: String?) -> Unit,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var hideDatesMode by rememberSaveable { mutableStateOf(false) }
  var revealedIds by remember { mutableStateOf(setOf<String>()) }

  val q = searchQuery.trim().lowercase()
  val filtered =
    VerHistAssociations.items.filter { item ->
      val matchesEra = selectedEra == "Усі періоди" || item.era == selectedEra
      val matchesQuery =
        q.isBlank() ||
          item.date.lowercase().contains(q) ||
          item.event.lowercase().contains(q) ||
          item.mnemonicHook.lowercase().contains(q) ||
          item.association.lowercase().contains(q)
      matchesEra && matchesQuery
    }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 960.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SectionHeading(
          eyebrow = "Мнемоніка та образи",
          title = "Асоціації для дат",
          trailing = "${filtered.size} подій",
        )
        Text(
          text =
            "Запам’ятовуй дати НМТ через рими, образи цифр і порівняння парних подій. Увімкни приховування дат, щоб потренувати пам’ять.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          label = { Text("Пошук дати або події") },
          placeholder = { Text("Наприклад: 1569, Хмельницький, унія") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Default.Close, contentDescription = "Очистити пошук")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("associations_search_input"),
        )

        // Era filter pills
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        ) {
          VerHistAssociations.eras.forEach { era ->
            val selected = era == selectedEra
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = if (selected) VerHistNavyLight else MaterialTheme.colorScheme.surface,
              contentColor = if (selected) VerHistGold else MaterialTheme.colorScheme.onSurface,
              border =
                if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier =
                Modifier.height(40.dp)
                  .clip(RoundedCornerShape(20.dp))
                  .clickable { onSelectEra(era) }
                  .testTag("era_filter_$era"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp),
              ) {
                Text(
                  text = era,
                  style = MaterialTheme.typography.labelLarge,
                  maxLines = 1,
                )
              }
            }
          }
        }

        // Memory trainer toggle card
        EditorialCard(
          containerColor = VerHistGoldSubtle,
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f).padding(end = 12.dp),
            ) {
              Icon(
                imageVector =
                  if (hideDatesMode) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                contentDescription = null,
                tint = VerHistNavy,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Тренування пам’яті",
                  style = MaterialTheme.typography.titleSmall,
                  color = VerHistNavy,
                )
                Text(
                  text =
                    if (hideDatesMode) {
                      "Дати приховано — згадай рік і натисни на картку"
                    } else {
                      "Приховати дати, щоб перевірити себе"
                    },
                  style = MaterialTheme.typography.bodySmall,
                  color = VerHistNavy.copy(alpha = 0.8f),
                )
              }
            }
            Switch(
              checked = hideDatesMode,
              onCheckedChange = {
                hideDatesMode = it
                revealedIds = emptySet()
              },
              modifier = Modifier.testTag("hide_dates_switch"),
            )
          }
        }
      }
    }

    if (filtered.isEmpty()) {
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 960.dp)) {
          Text(
            text = "За цим фільтром асоціацій не знайдено.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(10.dp))
          VerHistOutlineButton(
            text = "Запитати ШІ про цю дату",
            onClick = {
              val prompt =
                if (searchQuery.isNotBlank()) {
                  "Придумай легку асоціацію для запам’ятовування події або дати: $searchQuery"
                } else {
                  "Запропонуй 3 яскраві асоціації для дат з історії України"
                }
              onAskAi("Асоціації для дат НМТ", prompt)
            },
          )
        }
      }
    } else {
      items(filtered, key = { it.id }) { item ->
        val isRevealed = !hideDatesMode || item.id in revealedIds
        AssociationCard(
          item = item,
          isDateRevealed = isRevealed,
          onToggleReveal = {
            if (hideDatesMode) {
              revealedIds =
                if (item.id in revealedIds) revealedIds - item.id else revealedIds + item.id
            }
          },
          onOpenTopic = { onOpenTopic(item.topicNumber) },
          onAskAi = {
            onAskAi(
              "Дата ${item.date}: ${item.event}",
              "Придумай ще одну яскраву асоціацію або риму для запам’ятовування дати ${item.date} (${item.event}) та коротко нагадай, що важливо знати на НМТ.",
            )
          },
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssociationCard(
  item: com.example.data.DateAssociationData,
  isDateRevealed: Boolean,
  onToggleReveal: () -> Unit,
  onOpenTopic: () -> Unit,
  onAskAi: () -> Unit,
) {
  EditorialCard(
    modifier = Modifier.widthIn(max = 960.dp).testTag("association_card_${item.id}"),
  ) {
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Surface(
        color = if (isDateRevealed) VerHistNavy else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (isDateRevealed) VerHistGold else MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(10.dp),
        border =
          if (isDateRevealed) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier =
          Modifier.clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggleReveal)
            .testTag("association_date_badge_${item.id}"),
      ) {
        Text(
          text = if (isDateRevealed) item.date else "???? · відкрити",
          fontFamily = PlayfairDisplayFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
      VerHistPill(text = item.era)
      VerHistPill(
        text = "Тема ${item.topicNumber}",
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = item.event,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(modifier = Modifier.height(8.dp))

    // Mnemonic hook pill/box
    Surface(
      color = VerHistGoldSubtle,
      shape = RoundedCornerShape(10.dp),
      border = BorderStroke(1.dp, VerHistGold.copy(alpha = 0.45f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Lightbulb,
          contentDescription = null,
          tint = VerHistNavy,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = item.mnemonicHook,
          style = MaterialTheme.typography.labelLarge,
          color = VerHistNavy,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = item.association,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Spacer(modifier = Modifier.height(12.dp))
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      VerHistOutlineButton(
        text = "До теми ${item.topicNumber}",
        onClick = onOpenTopic,
        modifier = Modifier.weight(1f),
      )
      Button(
        onClick = onAskAi,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = VerHistNavy,
            contentColor = VerHistGold,
          ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = Modifier.height(48.dp).testTag("association_ai_${item.id}"),
      ) {
        Icon(
          imageVector = Icons.Default.AutoAwesome,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "Ще асоціація", fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

