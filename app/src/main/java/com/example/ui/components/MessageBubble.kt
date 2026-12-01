package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChatMessage
import com.example.model.MessageRole
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalKeyAiColors

@Composable
fun MessageBubble(
  message: ChatMessage,
  onCopy: (String) -> Unit,
  onEditKey: () -> Unit,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (message.role == MessageRole.USER) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
      Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
        modifier = Modifier.widthIn(max = 520.dp),
      ) {
        SelectionContainer {
          Text(
            text = message.text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
          )
        }
      }
    }
  } else if (message.isError) {
    Surface(
      color = MaterialTheme.colorScheme.errorContainer,
      contentColor = MaterialTheme.colorScheme.onErrorContainer,
      shape = RoundedCornerShape(18.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f)),
      modifier = modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = message.modelLabel ?: "AI",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onErrorContainer,
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = message.text, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (message.isAuthError) {
            OutlinedButton(
              onClick = onEditKey,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.testTag("edit_key_from_error_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Key,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = stringResource(R.string.edit_key_action))
            }
          }
          OutlinedButton(
            onClick = onRetry,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("retry_message_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Refresh,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.retry_action))
          }
        }
      }
    }
  } else {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.onSurface,
      shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier =
                Modifier.size(24.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(14.dp),
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = message.modelLabel ?: "AI",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = { onCopy(message.text) },
            modifier = Modifier.size(48.dp).testTag("copy_message_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.ContentCopy,
              contentDescription = stringResource(R.string.cd_copy_message),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(4.dp))
        SelectionContainer {
          FormattedAssistantContent(
            text = message.text,
            modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
          )
        }
      }
    }
  }
}

@Composable
fun ThinkingIndicator(modelLabel: String, modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "thinking")
  val pulse by
    transition.animateFloat(
      initialValue = 0.35f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Reverse),
      label = "pulse",
    )

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(10.dp)
            .alpha(pulse)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = "$modelLabel · ${stringResource(R.string.thinking_label)}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

private sealed interface ContentSegment {
  data class Prose(val text: String) : ContentSegment

  data class CodeBlock(val language: String, val code: String) : ContentSegment
}

@Composable
private fun FormattedAssistantContent(text: String, modifier: Modifier = Modifier) {
  val segments = remember(text) { splitContentSegments(text) }
  val codeBg = LocalKeyAiColors.current.codeBlockBg
  val inlineCodeColor = MaterialTheme.colorScheme.primary

  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
    segments.forEach { segment ->
      when (segment) {
        is ContentSegment.Prose -> {
          val styled =
            remember(segment.text, codeBg, inlineCodeColor) {
              parseInlineFormatting(segment.text, codeBg, inlineCodeColor)
            }
          Text(
            text = styled,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        is ContentSegment.CodeBlock -> {
          Surface(
            color = codeBg,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              if (segment.language.isNotEmpty()) {
                Text(
                  text = segment.language.uppercase(),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(bottom = 6.dp),
                )
              }
              Text(
                text = segment.code,
                style =
                  MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.horizontalScroll(rememberScrollState()),
              )
            }
          }
        }
      }
    }
  }
}

private fun splitContentSegments(input: String): List<ContentSegment> {
  val regex = Regex("```([a-zA-Z0-9_+-]*)[ \\t]*\\n([\\s\\S]*?)```")
  val result = mutableListOf<ContentSegment>()
  var lastIndex = 0
  for (match in regex.findAll(input)) {
    if (match.range.first > lastIndex) {
      val prose = input.substring(lastIndex, match.range.first).trim()
      if (prose.isNotEmpty()) result += ContentSegment.Prose(prose)
    }
    val lang = match.groupValues[1].trim()
    val code = match.groupValues[2].trimEnd()
    result += ContentSegment.CodeBlock(lang, code)
    lastIndex = match.range.last + 1
  }
  if (lastIndex < input.length) {
    val tail = input.substring(lastIndex).trim()
    if (tail.isNotEmpty()) result += ContentSegment.Prose(tail)
  }
  if (result.isEmpty()) result += ContentSegment.Prose(input)
  return result
}

private fun parseInlineFormatting(
  text: String,
  codeBg: androidx.compose.ui.graphics.Color,
  inlineCodeColor: androidx.compose.ui.graphics.Color,
): AnnotatedString {
  val tokenRegex = Regex("(\\*\\*(.+?)\\*\\*|`([^`]+)`)")
  return buildAnnotatedString {
    var cursor = 0
    for (match in tokenRegex.findAll(text)) {
      if (match.range.first > cursor) {
        append(text.substring(cursor, match.range.first))
      }
      val boldContent = match.groups[2]?.value
      val codeContent = match.groups[3]?.value
      if (boldContent != null) {
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(boldContent) }
      } else if (codeContent != null) {
        withStyle(
          SpanStyle(
            fontFamily = JetBrainsMonoFontFamily,
            background = codeBg,
            color = inlineCodeColor,
          )
        ) {
          append(" $codeContent ")
        }
      }
      cursor = match.range.last + 1
    }
    if (cursor < text.length) {
      append(text.substring(cursor))
    }
  }
}
