package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "VerHistAiAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

data class AiTurn(
  val isUser: Boolean,
  val text: String,
)

class VerHistAiAssistant {
  private val tutorSystemInstruction: Content by lazy {
    content {
      text(
        """
        Ти — доброзичливий та компетентний ШІ-репетитор застосунку VerHist із підготовки до НМТ з історії України.
        Відповідай українською мовою чітко, зрозуміло й лаконічно (зазвичай 3–7 речень, структуровано).
        Коли учень просить асоціацію для дати, пропонуй яскравий мнемонічний образ, гру цифр або риму, щоб дату легко було запам’ятати.
        Коли запитує про подію, постать або термін програми НМТ — пояснюй причини, хронологію та на що звертають увагу на тесті.
        Не вигадуй неіснуючих фактів і не використовуй зайвого форматування markdown.
        """
          .trimIndent()
      )
    }
  }

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          thinkingConfig = thinkingConfig { thinkingLevel = level }
        },
      systemInstruction = tutorSystemInstruction,
    )

  private val primaryModel by lazy {
    createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
  }

  private val fallbackModel by lazy {
    createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  fun askStream(
    historyTurns: List<AiTurn>,
    userQuestion: String,
    topicContext: String? = null,
  ): Flow<String> = flow {
    val sdkHistory =
      historyTurns
        .filter { it.text.isNotBlank() }
        .map { turn ->
          content(if (turn.isUser) "user" else "model") { text(turn.text) }
        }
    val prompt =
      if (!topicContext.isNullOrBlank()) {
        "Контекст уроку: $topicContext\n\nЗапитання учня: $userQuestion"
      } else {
        userQuestion
      }

    val accumulated = StringBuilder()
    runWithFallback { model ->
      accumulated.clear()
      val chat = model.startChat(history = sdkHistory)
      chat.sendMessageStream(prompt).collect { chunk ->
        val delta = chunk.text
        if (!delta.isNullOrEmpty()) {
          accumulated.append(delta)
          emit(accumulated.toString())
        }
      }
      if (accumulated.isBlank()) {
        throw IllegalStateException("Модель повернула порожню відповідь.")
      }
    }
  }
}
