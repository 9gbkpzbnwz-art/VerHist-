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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.QuestionFormat
import com.example.data.TopicConspect
import com.example.data.VerHistCourseContent
import com.example.data.VerHistTopicNotes
import com.example.ui.TopicQuizSession
import com.example.ui.components.EditorialCard
import com.example.ui.components.VerHistGoldButton
import com.example.ui.components.VerHistNavyButton
import com.example.ui.components.VerHistOutlineButton
import com.example.ui.components.VerHistPill
import com.example.ui.components.VerHistProgressMeter
import com.example.ui.theme.VerHistGold
import com.example.ui.theme.VerHistGoldSubtle
import com.example.ui.theme.VerHistGreen
import com.example.ui.theme.VerHistGreenContainer
import com.example.ui.theme.VerHistNavy
import com.example.ui.theme.VerHistRed
import com.example.ui.theme.VerHistRedContainer

@Composable
fun TopicDetailScreen(
  topicNumber: Int,
  isCompleted: Boolean,
  nextTopicNumber: Int,
  quizSession: TopicQuizSession?,
  onSelectAnswer: (Int) -> Unit,
  onAdvanceQuiz: () -> Unit,
  onRestartQuiz: () -> Unit,
  onCompleteTopic: (Int) -> Unit,
  onBack: () -> Unit,
  onAskAi: ((topicContext: String?, initialQuestion: String?) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val topic =
    VerHistCourseContent.topics.getOrNull(topicNumber - 1)
      ?: VerHistCourseContent.topics.first()
  val conspect = VerHistTopicNotes.conspectFor(topic.number)

  Column(modifier = modifier.fillMaxSize()) {
    Surface(color = VerHistNavy, contentColor = Color.White) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier.fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_button")) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "До всіх тем",
            tint = Color.White,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "ТЕМА ${topic.number} ІЗ 32",
            style = MaterialTheme.typography.labelSmall,
            color = VerHistGold,
          )
          Text(
            text = topic.title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            maxLines = 2,
          )
        }
        if (onAskAi != null) {
          IconButton(
            onClick = { onAskAi("Тема ${topic.number}: ${topic.title}", null) },
            modifier = Modifier.testTag("topic_ask_ai_button"),
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "Запитати ШІ про тему",
              tint = VerHistGold,
            )
          }
        }
      }
    }

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxSize().navigationBarsPadding(),
    ) {
      // 1. Загальна характеристика та конспект теми
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            VerHistPill(text = "1. Загальна характеристика")
            if (isCompleted) {
              VerHistPill(
                text = "Зараховано ✓",
                containerColor = VerHistGreenContainer,
                contentColor = VerHistGreen,
              )
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(text = topic.summary, style = MaterialTheme.typography.bodyLarge)
          if (conspect != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = conspect.intro,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (conspect != null) {
        item {
          ConspectCard(
            badgeText = "Конспект теми",
            conspect = conspect,
            modifier = Modifier.widthIn(max = 900.dp),
          )
        }
      }

      // 2. Хронологія подій
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          VerHistPill(text = "2. Хронологія подій")
          Spacer(modifier = Modifier.height(10.dp))
          topic.dates.forEachIndexed { idx, item ->
            Text(
              text = "${idx + 1}. $item",
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(vertical = 3.dp),
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Вивчай дату разом із подією, а не окремо від неї.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // 3. Історичні діячі
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          VerHistPill(text = "3. Історичні діячі")
          Spacer(modifier = Modifier.height(10.dp))
          topic.figures.forEach { person ->
            Text(
              text = "• $person",
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(vertical = 2.dp),
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Для кожної постаті визнач період діяльності, роль і пов’язані події.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // 4. Терміни й поняття з поясненнями
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          VerHistPill(text = "4. Терміни й поняття")
          Spacer(modifier = Modifier.height(10.dp))
          val definitions = conspect?.termDefinitions.orEmpty()
          if (definitions.isNotEmpty()) {
            definitions.forEach { def ->
              Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Text(
                    text = def.term.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(
                    text = def.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          } else {
            topic.terms.forEach { term ->
              Text(
                text = "• $term",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 2.dp),
              )
            }
          }
        }
      }

      // 5. Причини, перебіг і наслідки
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          VerHistPill(text = "5. Причини, перебіг і наслідки")
          Spacer(modifier = Modifier.height(10.dp))
          Text(text = topic.causes, style = MaterialTheme.typography.bodyMedium)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text =
              "Під час повторення розділяй передумови, безпосередній привід, основні події та коротко- і довгострокові наслідки.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // 6. Історичне джерело й карта
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          VerHistPill(text = "6. Історичне джерело й карта")
          Spacer(modifier = Modifier.height(10.dp))
          Text(text = topic.sourceTask, style = MaterialTheme.typography.bodyMedium)
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text =
              "У джерелі перевір автора, час, обставини створення, адресата та мету. На карті звертай увагу на кордони, напрямки руху й місця подій.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // 7. Як опрацювати тему
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          Text(
            text = "Як опрацювати тему",
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(modifier = Modifier.height(8.dp))
          listOf(
              "1. Прочитай теорію та склади короткий план із 5–7 тез.",
              "2. Відтвори хронологію без підглядання.",
              "3. Поясни зв’язок між причинами й наслідками.",
              "4. Порівняй діячів, поняття та події, які легко сплутати.",
              "5. Пройди тематичний тест і розбери кожну помилку.",
            )
            .forEach { step ->
              Text(
                text = step,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 2.dp),
              )
            }
        }
      }

      // Interactive Topic Quiz
      if (quizSession != null) {
        item {
          TopicQuizSection(
            topicNumber = topicNumber,
            isCompleted = isCompleted,
            nextTopicNumber = nextTopicNumber,
            quizSession = quizSession,
            onSelectAnswer = onSelectAnswer,
            onAdvanceQuiz = onAdvanceQuiz,
            onRestartQuiz = onRestartQuiz,
            onCompleteTopic = onCompleteTopic,
          )
        }
      }
    }
  }
}

@Composable
private fun TopicQuizSection(
  topicNumber: Int,
  isCompleted: Boolean,
  nextTopicNumber: Int,
  quizSession: TopicQuizSession,
  onSelectAnswer: (Int) -> Unit,
  onAdvanceQuiz: () -> Unit,
  onRestartQuiz: () -> Unit,
  onCompleteTopic: (Int) -> Unit,
) {
  EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
    Text(
      text = "Контрольні запитання",
      style = MaterialTheme.typography.headlineSmall,
    )
    Spacer(modifier = Modifier.height(6.dp))

    if (!quizSession.isFinished) {
      val q = quizSession.questions.getOrNull(quizSession.currentIndex) ?: return@EditorialCard
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        VerHistPill(
          text = "Запитання ${quizSession.currentIndex + 1} із ${quizSession.questions.size}"
        )
        VerHistPill(
          text = q.format.label,
          containerColor = MaterialTheme.colorScheme.surfaceVariant,
          contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Правильно: ${quizSession.score}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))
      VerHistProgressMeter(
        progress = quizSession.currentIndex.toFloat() / quizSession.questions.size.coerceAtLeast(1)
      )
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = q.question,
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(modifier = Modifier.height(12.dp))

      val answered = quizSession.selectedOptionIndex != null
      val letters = listOf("А", "Б", "В", "Г")
      if (q.format == QuestionFormat.TRUE_FALSE && q.options.size == 2) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          q.options.forEachIndexed { idx, opt ->
            val isChosen = quizSession.selectedOptionIndex == idx
            val isCorrectOpt = idx == q.correctIndex
            val bgColor =
              when {
                !answered -> MaterialTheme.colorScheme.surface
                isCorrectOpt -> VerHistGreenContainer
                isChosen && !isCorrectOpt -> VerHistRedContainer
                else -> MaterialTheme.colorScheme.surface
              }
            val borderColor =
              when {
                !answered -> MaterialTheme.colorScheme.outline
                isCorrectOpt -> VerHistGreen
                isChosen && !isCorrectOpt -> VerHistRed
                else -> MaterialTheme.colorScheme.outline
              }
            Surface(
              color = bgColor,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.5.dp, borderColor),
              modifier =
                Modifier.weight(1f)
                  .clickable(enabled = !answered) { onSelectAnswer(idx) }
                  .testTag("topic_quiz_option_$idx"),
            ) {
              Text(
                text = if (idx == 0) "✓ $opt" else "✕ $opt",
                style = MaterialTheme.typography.titleSmall,
                color =
                  if (answered && isCorrectOpt) VerHistGreen
                  else if (answered && isChosen) VerHistRed
                  else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
              )
            }
          }
        }
      } else {
        q.options.forEachIndexed { idx, opt ->
          val isChosen = quizSession.selectedOptionIndex == idx
          val isCorrectOpt = idx == q.correctIndex
          val bgColor =
            when {
              !answered -> MaterialTheme.colorScheme.surface
              isCorrectOpt -> VerHistGreenContainer
              isChosen && !isCorrectOpt -> VerHistRedContainer
              else -> MaterialTheme.colorScheme.surface
            }
          val borderColor =
            when {
              !answered -> MaterialTheme.colorScheme.outline
              isCorrectOpt -> VerHistGreen
              isChosen && !isCorrectOpt -> VerHistRed
              else -> MaterialTheme.colorScheme.outline
            }

          Surface(
            color = bgColor,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, borderColor),
            modifier =
              Modifier.fillMaxWidth()
                .padding(vertical = 4.dp)
                .clickable(enabled = !answered) { onSelectAnswer(idx) }
                .testTag("topic_quiz_option_$idx"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(14.dp),
            ) {
              Text(
                text = "${letters.getOrElse(idx) { "${idx + 1}" }}.",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(end = 10.dp),
              )
              Text(
                text = opt,
                style = MaterialTheme.typography.bodyMedium,
                color =
                  if (answered && isCorrectOpt) VerHistGreen
                  else if (answered && isChosen) VerHistRed
                  else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      if (answered) {
        Spacer(modifier = Modifier.height(10.dp))
        val ok = quizSession.selectedOptionIndex == q.correctIndex
        Surface(
          color = if (ok) VerHistGreenContainer else VerHistRedContainer,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, if (ok) VerHistGreen else VerHistRed),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = if (ok) "Правильно! Пояснення:" else "Не зовсім. Пояснення:",
              style = MaterialTheme.typography.labelLarge,
              color = if (ok) VerHistGreen else VerHistRed,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = q.explanation,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
        VerHistNavyButton(
          text =
            if (quizSession.currentIndex == quizSession.questions.lastIndex) {
              "Перевірити результат"
            } else {
              "Наступне запитання"
            },
          onClick = onAdvanceQuiz,
          modifier = Modifier.fillMaxWidth().testTag("topic_quiz_next_button"),
        )
      }
    } else {
      val passed = quizSession.passed
      Text(
        text = "Результат: ${quizSession.score} із ${quizSession.questions.size}",
        style = MaterialTheme.typography.titleLarge,
        color = if (passed) VerHistGreen else VerHistRed,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text =
          if (passed) {
            "Тест складено (поріг 75%). Можеш зарахувати тему!"
          } else {
            "Поріг для зарахування — 75%. Повтори матеріал і спробуй ще раз."
          },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))

      quizSession.review.forEachIndexed { idx, item ->
        Surface(
          color = MaterialTheme.colorScheme.background,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = "${idx + 1}. ${item.question}",
              style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text =
                if (item.isCorrect) "Правильно ✓"
                else "Твоя відповідь: ${item.chosenOption} · Правильна: ${item.correctOption}",
              style = MaterialTheme.typography.bodySmall,
              color = if (item.isCorrect) VerHistGreen else VerHistRed,
            )
            Text(
              text = item.explanation,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      val canCompleteInOrder = isCompleted || topicNumber == nextTopicNumber
      if (!canCompleteInOrder) {
        Text(
          text =
            "Дотримуйся послідовності курсу: спочатку заверши тему $nextTopicNumber.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
        Spacer(modifier = Modifier.height(8.dp))
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        VerHistOutlineButton(
          text = "Ще раз",
          onClick = onRestartQuiz,
        )
        VerHistGoldButton(
          text = if (isCompleted) "Тему вже зараховано ✓" else "Зарахувати тему",
          enabled = passed && canCompleteInOrder && !isCompleted,
          onClick = { onCompleteTopic(topicNumber) },
          modifier = Modifier.weight(1f).testTag("complete_topic_button"),
        )
      }
    }
  }
}

@Composable
fun OverviewLessonScreen(
  lessonId: String,
  isCompleted: Boolean,
  quizSession: TopicQuizSession?,
  onSelectQuizAnswer: (Int) -> Unit,
  onAdvanceQuiz: () -> Unit,
  onRestartQuiz: () -> Unit,
  onMarkComplete: (String, String) -> Unit,
  onOpenDiagnostic: () -> Unit,
  onBack: () -> Unit,
  onAskAi: ((topicContext: String?, initialQuestion: String?) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val lesson =
    VerHistCourseContent.overviewLessons.firstOrNull { it.id == lessonId }
      ?: VerHistCourseContent.overviewLessons.first()
  val overviewConspect = VerHistTopicNotes.overviewConspectFor(lesson.id)

  Column(modifier = modifier.fillMaxSize()) {
    Surface(color = VerHistNavy, contentColor = Color.White) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier.fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("overview_back_button")) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "До уроків",
            tint = Color.White,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "НАВЧАЛЬНИЙ МАТЕРІАЛ",
            style = MaterialTheme.typography.labelSmall,
            color = VerHistGold,
          )
          Text(
            text = lesson.title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
          )
        }
        if (onAskAi != null) {
          IconButton(
            onClick = { onAskAi(lesson.title, null) },
            modifier = Modifier.testTag("overview_ask_ai_button"),
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "Запитати ШІ про урок",
              tint = VerHistGold,
            )
          }
        }
      }
    }

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxSize().navigationBarsPadding(),
    ) {
      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            VerHistPill(text = lesson.era)
            Text(
              text = lesson.period,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(text = lesson.summaryParagraph, style = MaterialTheme.typography.bodyLarge)
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = lesson.highlightsTitle,
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(modifier = Modifier.height(6.dp))
          lesson.highlights.forEach { item ->
            Text(
              text = "• $item",
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(vertical = 3.dp),
            )
          }
        }
      }

      if (overviewConspect != null) {
        item {
          ConspectCard(
            badgeText = "Конспект уроку",
            conspect = overviewConspect,
            includeTerms = true,
            modifier = Modifier.widthIn(max = 900.dp),
          )
        }
      }

      item {
        EditorialCard(modifier = Modifier.widthIn(max = 900.dp)) {
          Text(text = "Ключові дати", style = MaterialTheme.typography.titleMedium)
          Spacer(modifier = Modifier.height(8.dp))
          lesson.dates.forEach { d ->
            Text(
              text = "• $d",
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(vertical = 2.dp),
            )
          }
        }
      }

      item {
        EditorialCard(
          containerColor = VerHistGoldSubtle,
          modifier = Modifier.widthIn(max = 900.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Lightbulb,
              contentDescription = null,
              tint = VerHistNavy,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Цікавий факт",
              style = MaterialTheme.typography.titleSmall,
              color = VerHistNavy,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = lesson.fact,
            style = MaterialTheme.typography.bodyMedium,
            color = VerHistNavy,
          )
        }
      }

      if (quizSession != null) {
        item {
          TopicQuizSection(
            topicNumber = quizSession.topicNumber,
            isCompleted = isCompleted,
            nextTopicNumber = quizSession.topicNumber,
            quizSession = quizSession,
            onSelectAnswer = onSelectQuizAnswer,
            onAdvanceQuiz = onAdvanceQuiz,
            onRestartQuiz = onRestartQuiz,
            onCompleteTopic = { onMarkComplete(lesson.id, lesson.title) },
          )
        }
      }

      item {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth().widthIn(max = 900.dp),
        ) {
          VerHistGoldButton(
            text = if (isCompleted) "Урок вивчено ✓" else "Позначити як вивчений",
            enabled = !isCompleted,
            onClick = { onMarkComplete(lesson.id, lesson.title) },
            modifier = Modifier.weight(1f).testTag("complete_overview_button"),
          )
          VerHistOutlineButton(
            text = "Перевірити себе",
            onClick = onOpenDiagnostic,
          )
        }
      }
    }
  }
}

@Composable
private fun ConspectCard(
  badgeText: String,
  conspect: TopicConspect,
  includeTerms: Boolean = false,
  modifier: Modifier = Modifier,
) {
  EditorialCard(modifier = modifier) {
    VerHistPill(text = badgeText)
    Spacer(modifier = Modifier.height(10.dp))
    if (includeTerms) {
      Text(
        text = conspect.intro,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(10.dp))
    }
    conspect.sections.forEach { section ->
      Text(
        text = section.heading,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = section.body,
        style = MaterialTheme.typography.bodyMedium,
      )
      Spacer(modifier = Modifier.height(10.dp))
    }
    if (includeTerms && conspect.termDefinitions.isNotEmpty()) {
      Text(
        text = "Терміни та поняття",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      conspect.termDefinitions.forEach { def ->
        Surface(
          color = MaterialTheme.colorScheme.background,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = def.term,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = def.explanation,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
    }
    Surface(
      color = VerHistGoldSubtle,
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.padding(12.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Lightbulb,
          contentDescription = null,
          tint = VerHistNavy,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "Порада для НМТ",
            style = MaterialTheme.typography.labelLarge,
            color = VerHistNavy,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = conspect.examTip,
            style = MaterialTheme.typography.bodySmall,
            color = VerHistNavy,
          )
        }
      }
    }
  }
}
