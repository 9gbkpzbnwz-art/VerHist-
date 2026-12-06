package com.example

import com.example.data.VerHistAssociations
import com.example.data.VerHistCourseContent
import com.example.data.VerHistTopicNotes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VerHistCourseContentTest {

  @Test
  fun allTopicsHaveConspectsAndTermDefinitions() {
    assertEquals(32, VerHistCourseContent.topics.size)
    VerHistCourseContent.topics.forEach { topic ->
      val conspect = VerHistTopicNotes.conspectFor(topic.number)
      assertNotNull("Topic ${topic.number} missing conspect", conspect)
      conspect!!
      assertTrue("Topic ${topic.number} intro blank", conspect.intro.isNotBlank())
      assertTrue("Topic ${topic.number} sections empty", conspect.sections.isNotEmpty())
      assertTrue("Topic ${topic.number} examTip blank", conspect.examTip.isNotBlank())
      assertTrue("Topic ${topic.number} termDefinitions empty", conspect.termDefinitions.isNotEmpty())
      topic.terms.forEach { term ->
        assertNotNull(
          "Topic ${topic.number} missing definition for term '$term'",
          VerHistTopicNotes.termExplanation(topic.number, term),
        )
      }
      assertFalse(
        "Topic ${topic.number} primaryQuestion still has generic stub explanation",
        topic.primaryQuestion.explanation.contains("Це ключове контрольне запитання теми"),
      )
    }
  }

  @Test
  fun allOverviewLessonsHaveConspectsAndTwentyFourQuestions() {
    assertEquals(6, VerHistCourseContent.overviewLessons.size)
    VerHistCourseContent.overviewLessons.forEach { lesson ->
      val conspect = VerHistTopicNotes.overviewConspectFor(lesson.id)
      assertNotNull("Overview ${lesson.id} missing conspect", conspect)
      val quiz = VerHistCourseContent.buildOverviewQuiz(lesson.id)
      assertEquals("Overview ${lesson.id} should have 24 questions", 24, quiz.size)
      assertTrue("Overview ${lesson.id} should have multiple formats", quiz.map { it.format }.distinct().size >= 5)
    }
  }

  @Test
  fun allTopicsProduceTwentyFourVariedQuestionsWithExplanations() {
    VerHistCourseContent.topics.forEach { topic ->
      val quiz = VerHistCourseContent.buildTopicQuiz(topic.number)
      assertEquals("Topic ${topic.number} should have 24 questions", 24, quiz.size)
      assertTrue("Topic ${topic.number} should have multiple formats", quiz.map { it.format }.distinct().size >= 5)
      quiz.forEach { q ->
        assertTrue("Topic ${topic.number} question missing explanation", q.explanation.isNotBlank())
        assertTrue("Topic ${topic.number} invalid correctIndex", q.correctIndex in q.options.indices)
      }
    }
  }

  @Test
  fun diagnosticQuestionsHaveRichExplanations() {
    val diagnostic = VerHistCourseContent.buildDiagnosticQuestions()
    assertEquals(12, diagnostic.size)
    diagnostic.forEach { q ->
      assertTrue(q.explanation.isNotBlank())
      assertFalse("Diagnostic question still has stub explanation: ${q.explanation}", q.explanation.startsWith("Правильна відповідь:"))
    }
  }

  @Test
  fun avatarsMatchRequestedList() {
    val names = VerHistCourseContent.avatars.map { it.name }
    assertTrue(names.contains("Тарас Шевченко"))
    val excluded = listOf("Грушевськ", "Роксолан", "Сагайдачн", "Скоропадськ", "Петлюр", "Чорнов")
    excluded.forEach { needle ->
      assertFalse("Excluded avatar matched '$needle'", names.any { it.contains(needle) })
    }
  }

  @Test
  fun associationsDatasetIsValid() {
    assertTrue(VerHistAssociations.eras.contains("Усі періоди"))
    assertTrue(VerHistAssociations.items.size >= 25)
    val ids = VerHistAssociations.items.map { it.id }
    assertEquals(ids.size, ids.distinct().size)
    VerHistAssociations.items.forEach { item ->
      assertTrue(item.date.isNotBlank())
      assertTrue(item.event.isNotBlank())
      assertTrue(item.mnemonicHook.isNotBlank())
      assertTrue(item.association.isNotBlank())
      assertTrue("Invalid era '${item.era}'", item.era in VerHistAssociations.eras)
      assertTrue("Invalid topic ${item.topicNumber}", item.topicNumber in 1..32)
    }
  }
}
