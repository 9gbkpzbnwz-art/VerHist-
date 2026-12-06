package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

enum class QuestionFormat(val label: String) {
  SINGLE_CHOICE("Тест із вибором"),
  CHRONOLOGY_DATE("Хронологія: дата"),
  CHRONOLOGY_EVENT("Хронологія: подія"),
  CHRONOLOGY_ORDER("Послідовність подій"),
  TERM_MATCH("Термінологія"),
  ODD_ONE_OUT("Знайди зайве"),
  FIGURE_MATCH("Історична постать"),
  TRUE_FALSE("Правда чи міф"),
  SOURCE_CONTEXT("Причини й джерела"),
}

@Immutable
data class QuizQuestionData(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String,
  val topicNumber: Int = 0,
  val category: String = "",
  val format: QuestionFormat = QuestionFormat.SINGLE_CHOICE,
)

@Immutable
data class ConspectSection(
  val heading: String,
  val body: String,
)

@Immutable
data class TermDefinition(
  val term: String,
  val explanation: String,
)

@Immutable
data class TopicConspect(
  val intro: String,
  val sections: List<ConspectSection>,
  val termDefinitions: List<TermDefinition>,
  val examTip: String,
)

@Immutable
data class TopicData(
  val number: Int,
  val title: String,
  val summary: String,
  val dates: List<String>,
  val figures: List<String>,
  val terms: List<String>,
  val causes: String,
  val sourceTask: String,
  val primaryQuestion: QuizQuestionData,
)

@Immutable
data class OverviewLessonData(
  val id: String,
  val title: String,
  val era: String,
  val period: String,
  val description: String,
  val fact: String,
  val dates: List<String>,
  val summaryParagraph: String,
  val highlightsTitle: String,
  val highlights: List<String>,
)

@Immutable
data class VideoCollectionData(
  val title: String,
  val searchQuery: String,
)

@Immutable
data class HistoricalAvatarData(
  val name: String,
  val bio: String,
  @param:DrawableRes val drawableRes: Int,
)

@Immutable
data class SupportPromptData(
  val key: String,
  val label: String,
  val title: String,
  val message: String,
)

@Immutable
data class CareerQuestionData(
  val question: String,
  val options: List<String>,
)

@Immutable
data class CareerGroupData(
  val title: String,
  val professions: List<String>,
)

@Immutable
data class CareerFieldData(
  val index: Int,
  val title: String,
)

@Immutable
data class DateAssociationData(
  val id: String,
  val date: String,
  val event: String,
  val era: String,
  val association: String,
  val mnemonicHook: String,
  val topicNumber: Int,
)
