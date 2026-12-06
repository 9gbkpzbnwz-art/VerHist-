package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.AiChatMessage
import com.example.ui.AiChatUiState
import com.example.ui.theme.VerHistGold
import com.example.ui.theme.VerHistGoldSubtle
import com.example.ui.theme.VerHistNavy
import com.example.ui.theme.VerHistRed
import com.example.ui.theme.VerHistRedContainer

private val StarterPrompts =
  listOf(
    "Придумай асоціацію до дат 1569 і 1596",
    "У чому різниця між I і IV Універсалами УЦР?",
    "Чому важлива Конституція Пилипа Орлика 1710 року?",
    "Як легко розрізнити Богдана Хмельницького та Івана Мазепу на НМТ?",
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantSheet(
  aiChat: AiChatUiState,
  onSendQuestion: (String) -> Unit,
  onClearChat: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var draft by rememberSaveable { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(aiChat.messages.size, aiChat.streamingText.length, aiChat.isLoading) {
    val totalItems =
      aiChat.messages.size +
        (if (aiChat.isLoading || aiChat.streamingText.isNotEmpty()) 1 else 0) +
        (if (aiChat.errorMessage != null) 1 else 0)
    if (totalItems > 0) {
      listState.animateScrollToItem((totalItems - 1).coerceAtLeast(0))
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.background,
    dragHandle = null,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(min = 420.dp, max = 680.dp)
          .navigationBarsPadding()
          .imePadding(),
    ) {
      // Navy Header
      Surface(color = VerHistNavy, contentColor = Color.White) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(38.dp)
                .clip(CircleShape)
                .background(VerHistGold.copy(alpha = 0.2f)),
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = VerHistGold,
              modifier = Modifier.size(20.dp),
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "ШІ-помічник VerHist",
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Відповіді на запитання, дати й асоціації до НМТ",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFDCE3EE),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          if (aiChat.messages.isNotEmpty() && !aiChat.isLoading) {
            IconButton(
              onClick = onClearChat,
              modifier = Modifier.testTag("ai_clear_button"),
            ) {
              Icon(
                imageVector = Icons.Default.DeleteSweep,
                contentDescription = "Очистити розмову",
                tint = Color(0xFFDCE3EE),
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("ai_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Закрити вікно ШІ",
              tint = Color.White,
            )
          }
        }
      }

      if (!aiChat.topicContext.isNullOrBlank()) {
        Surface(
          color = VerHistGoldSubtle,
          border = BorderStroke(1.dp, VerHistGold.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Контекст: ${aiChat.topicContext}",
            style = MaterialTheme.typography.labelMedium,
            color = VerHistNavy,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          )
        }
      }

      // Conversation area
      LazyColumn(
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) {
        if (aiChat.messages.isEmpty() && !aiChat.isLoading) {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Text(
                    text = "Постав будь-яке запитання з історії України",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text =
                      "Можеш запитати про причини події, пояснення терміна або попросити зручну асоціацію для запам’ятовування дати.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Text(
                text = "Швидкі приклади запитань:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              StarterPrompts.forEachIndexed { idx, prompt ->
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .clickable { onSendQuestion(prompt) }
                      .testTag("ai_starter_prompt_$idx"),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Default.AutoAwesome,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                      text = prompt,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        } else {
          items(aiChat.messages, key = { it.id }) { msg ->
            ChatBubble(message = msg)
          }

          if (aiChat.isLoading) {
            item(key = "streaming_bubble") {
              if (aiChat.streamingText.isNotEmpty()) {
                ChatBubble(
                  message =
                    AiChatMessage(
                      id = -1L,
                      isUser = false,
                      text = aiChat.streamingText,
                    ),
                  isStreaming = true,
                )
              } else {
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  ) {
                    CircularProgressIndicator(
                      strokeWidth = 2.dp,
                      color = VerHistNavy,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                      text = "ШІ готує відповідь...",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }

          if (!aiChat.errorMessage.isNullOrBlank()) {
            item(key = "error_banner") {
              val lastUserPrompt = aiChat.messages.lastOrNull { it.isUser }?.text
              Surface(
                color = VerHistRedContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, VerHistRed),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Text(
                    text = aiChat.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = VerHistRed,
                  )
                  if (!lastUserPrompt.isNullOrBlank()) {
                    TextButton(
                      onClick = { onSendQuestion(lastUserPrompt) },
                      contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = VerHistRed,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Спробувати ще раз",
                        color = VerHistRed,
                        fontWeight = FontWeight.SemiBold,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Quick suggestion strip when chat already has messages
      if (aiChat.messages.isNotEmpty() && !aiChat.isLoading) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier =
            Modifier.fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
          listOf(
              "Дай асоціацію для запам’ятовування",
              "Назви головну причину й наслідок",
              "Яке типове питання на НМТ?",
            )
            .forEach { followUp ->
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier =
                  Modifier.clip(RoundedCornerShape(18.dp))
                    .clickable { onSendQuestion(followUp) },
              ) {
                Text(
                  text = followUp,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
              }
            }
        }
      }

      // Input bar
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
          OutlinedTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = { Text("Напиши запитання з історії...") },
            maxLines = 3,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions =
              KeyboardActions(
                onSend = {
                  val clean = draft.trim()
                  if (clean.isNotEmpty() && !aiChat.isLoading) {
                    onSendQuestion(clean)
                    draft = ""
                  }
                }
              ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).testTag("ai_question_input"),
          )
          FilledIconButton(
            onClick = {
              val clean = draft.trim()
              if (clean.isNotEmpty() && !aiChat.isLoading) {
                onSendQuestion(clean)
                draft = ""
              }
            },
            enabled = draft.trim().isNotEmpty() && !aiChat.isLoading,
            colors =
              IconButtonDefaults.filledIconButtonColors(
                containerColor = VerHistNavy,
                contentColor = VerHistGold,
              ),
            modifier = Modifier.size(48.dp).testTag("ai_send_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Send,
              contentDescription = "Надіслати запитання",
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ChatBubble(
  message: AiChatMessage,
  isStreaming: Boolean = false,
) {
  Row(
    horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Surface(
      color = if (message.isUser) VerHistNavy else MaterialTheme.colorScheme.surface,
      contentColor = if (message.isUser) Color.White else MaterialTheme.colorScheme.onSurface,
      shape =
        RoundedCornerShape(
          topStart = 16.dp,
          topEnd = 16.dp,
          bottomStart = if (message.isUser) 16.dp else 4.dp,
          bottomEnd = if (message.isUser) 4.dp else 16.dp,
        ),
      border =
        if (message.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.widthIn(max = 560.dp),
    ) {
      Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
        if (!message.isUser) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 4.dp),
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (isStreaming) "ШІ відповідає..." else "ШІ-репетитор",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }
        Text(
          text = message.text,
          style = MaterialTheme.typography.bodyMedium,
        )
      }
    }
  }
}
