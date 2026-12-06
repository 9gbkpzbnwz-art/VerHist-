package com.example.data

object VerHistTopicNotes {
  private val allTopicNotes: Map<Int, TopicConspect> by lazy {
    VerHistTopicNotesEarly.notes + VerHistTopicNotesModern.notes
  }

  fun conspectFor(topicNumber: Int): TopicConspect? = allTopicNotes[topicNumber]

  fun overviewConspectFor(lessonId: String): TopicConspect? =
    VerHistTopicNotesModern.overviewNotes[lessonId]

  fun termExplanation(topicNumber: Int, term: String): String? {
    val clean = term.trim().trimEnd('.')
    return allTopicNotes[topicNumber]
      ?.termDefinitions
      ?.firstOrNull { it.term.equals(clean, ignoreCase = true) }
      ?.explanation
  }
}
