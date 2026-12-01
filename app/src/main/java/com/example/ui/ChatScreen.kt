package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ApiSettings
import com.example.ui.components.ApiKeySheet
import com.example.ui.components.MessageBubble
import com.example.ui.components.ThinkingIndicator
import com.example.ui.theme.LocalKeyAiColors

@Composable
fun ChatScreen(viewModel: ChatViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val context = LocalContext.current
  val systemClipboard = remember(context) {
    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  }

  LaunchedEffect(Unit) {
    viewModel.events.collect { event ->
      when (event) {
        is ChatUiEvent.ShowSnackbar -> {
          snackbarHostState.showSnackbar(context.getString(event.messageResId))
        }
      }
    }
  }

  val listState = rememberLazyListState()
  LaunchedEffect(uiState.messages.size, uiState.isLoading) {
    val totalItems = uiState.messages.size + if (uiState.isLoading) 1 else 0
    if (totalItems > 0) {
      listState.animateScrollToItem(totalItems - 1)
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      KeyAiTopBar(
        settings = uiState.settings,
        hasMessages = uiState.messages.isNotEmpty(),
        onOpenKeySheet = viewModel::openKeySheet,
        onNewChat = viewModel::clearChat,
      )
    },
    bottomBar = {
      PromptInputBar(
        value = uiState.promptInput,
        hasApiKey = uiState.settings.hasApiKey,
        isLoading = uiState.isLoading,
        onValueChange = viewModel::onPromptInputChanged,
        onSend = {
          viewModel.sendMessage(missingKeySnackbarResId = R.string.key_required_snackbar)
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Box(modifier = Modifier.fillMaxSize().widthIn(max = 760.dp)) {
        if (uiState.messages.isEmpty() && !uiState.isLoading) {
          WelcomeEmptyState(
            hasApiKey = uiState.settings.hasApiKey,
            onOpenKeySheet = viewModel::openKeySheet,
            onSelectStarterPrompt = { prompt ->
              viewModel.sendMessage(
                overridePrompt = prompt,
                missingKeySnackbarResId = R.string.key_required_snackbar,
              )
            },
          )
        } else {
          LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(items = uiState.messages, key = { it.id }) { message ->
              MessageBubble(
                message = message,
                onCopy = { copiedText ->
                  systemClipboard.setPrimaryClip(ClipData.newPlainText("AI Yanıtı", copiedText))
                  coroutineScope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.copied_to_clipboard))
                  }
                },
                onEditKey = viewModel::openKeySheet,
                onRetry = {
                  viewModel.retryLastMessage(missingKeySnackbarResId = R.string.key_required_snackbar)
                },
              )
            }
            if (uiState.isLoading) {
              item(key = "thinking") {
                ThinkingIndicator(
                  modelLabel = uiState.settings.provider.labelForModel(uiState.settings.model)
                )
              }
            }
          }
        }
      }
    }
  }

  if (uiState.isKeySheetVisible) {
    ApiKeySheet(
      currentSettings = uiState.settings,
      availableModels = uiState.availableModels,
      isRefreshingModels = uiState.isRefreshingModels,
      onRefreshModels = viewModel::refreshModels,
      onDismiss = viewModel::closeKeySheet,
      onSave = { apiKey, provider, model ->
        viewModel.saveApiKeySettings(
          apiKey = apiKey,
          provider = provider,
          model = model,
          snackbarResId = R.string.key_saved_snackbar,
        )
      },
      onRemoveKey = {
        viewModel.removeApiKey(snackbarResId = R.string.key_removed_snackbar)
      },
    )
  }
}

@Composable
private fun KeyAiTopBar(
  settings: ApiSettings,
  hasMessages: Boolean,
  onOpenKeySheet: () -> Unit,
  onNewChat: () -> Unit,
) {
  val semanticColors = LocalKeyAiColors.current
  val badgeBg =
    if (settings.hasApiKey) semanticColors.activeBadgeBg else semanticColors.warningBadgeBg
  val badgeFg =
    if (settings.hasApiKey) semanticColors.activeBadgeFg else semanticColors.warningBadgeFg
  val dotColor =
    if (settings.hasApiKey) semanticColors.activeDot else semanticColors.warningDot

  Surface(color = MaterialTheme.colorScheme.background) {
    Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text =
              "${settings.provider.displayName} · ${settings.provider.labelForModel(settings.model)}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            color = badgeBg,
            contentColor = badgeFg,
            shape = RoundedCornerShape(999.dp),
            modifier =
              Modifier.sizeIn(minHeight = 48.dp)
                .clip(RoundedCornerShape(999.dp))
                .clickable(onClick = onOpenKeySheet)
                .testTag("api_key_pill_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
              Spacer(modifier = Modifier.width(7.dp))
              Icon(
                imageVector = Icons.Outlined.Key,
                contentDescription = stringResource(R.string.cd_api_key_settings),
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text =
                  if (settings.hasApiKey) settings.maskedKey
                  else stringResource(R.string.api_key_enter),
                style =
                  if (settings.hasApiKey) MaterialTheme.typography.labelSmall
                  else MaterialTheme.typography.labelLarge,
              )
            }
          }

          AnimatedVisibility(visible = hasMessages, enter = fadeIn(), exit = fadeOut()) {
            IconButton(
              onClick = onNewChat,
              modifier = Modifier.padding(start = 4.dp).size(48.dp).testTag("new_chat_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.AddComment,
                contentDescription = stringResource(R.string.cd_new_chat),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    }
  }
}

@Composable
private fun WelcomeEmptyState(
  hasApiKey: Boolean,
  onOpenKeySheet: () -> Unit,
  onSelectStarterPrompt: (String) -> Unit,
) {
  val starterPrompts =
    listOf(
      stringResource(R.string.starter_prompt_1),
      stringResource(R.string.starter_prompt_2),
      stringResource(R.string.starter_prompt_3),
      stringResource(R.string.starter_prompt_4),
    )

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp, vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      tonalElevation = 2.dp,
      modifier = Modifier.size(120.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_ai_welcome),
        contentDescription = stringResource(R.string.cd_welcome_illustration),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text(
      text = stringResource(R.string.welcome_title),
      style = MaterialTheme.typography.headlineMedium,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = stringResource(R.string.welcome_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.widthIn(max = 420.dp),
    )

    Spacer(modifier = Modifier.height(24.dp))

    if (!hasApiKey) {
      Button(
        onClick = onOpenKeySheet,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.height(52.dp).testTag("open_api_key_sheet_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Key,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.welcome_cta_enter_key),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.Lock,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.welcome_security_note),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      Text(
        text = stringResource(R.string.welcome_ready_hint),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(14.dp))
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        starterPrompts.forEachIndexed { index, prompt ->
          Surface(
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier =
              Modifier.fillMaxWidth()
                .sizeIn(minHeight = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSelectStarterPrompt(prompt) }
                .testTag("starter_prompt_chip_$index"),
          ) {
            Text(
              text = prompt,
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PromptInputBar(
  value: String,
  hasApiKey: Boolean,
  isLoading: Boolean,
  onValueChange: (String) -> Unit,
  onSend: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.background,
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding()) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
      Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(24.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.Bottom,
          ) {
            TextField(
              value = value,
              onValueChange = onValueChange,
              modifier = Modifier.weight(1f).testTag("prompt_input_field"),
              placeholder = {
                Text(
                  text =
                    if (hasApiKey) stringResource(R.string.input_placeholder_ready)
                    else stringResource(R.string.input_placeholder_no_key),
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              },
              textStyle = MaterialTheme.typography.bodyLarge,
              maxLines = 5,
              colors =
                TextFieldDefaults.colors(
                  focusedContainerColor = Color.Transparent,
                  unfocusedContainerColor = Color.Transparent,
                  disabledContainerColor = Color.Transparent,
                  focusedIndicatorColor = Color.Transparent,
                  unfocusedIndicatorColor = Color.Transparent,
                  disabledIndicatorColor = Color.Transparent,
                ),
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
              keyboardActions = KeyboardActions(onSend = { onSend() }),
            )

            val canSend = value.isNotBlank() && !isLoading
            IconButton(
              onClick = onSend,
              enabled = canSend || (!hasApiKey && value.isNotBlank()),
              modifier = Modifier.padding(bottom = 2.dp).size(48.dp).testTag("send_message_button"),
            ) {
              Box(
                modifier =
                  Modifier.size(40.dp)
                    .clip(CircleShape)
                    .background(
                      if (canSend) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center,
              ) {
                if (isLoading) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                  )
                } else {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = stringResource(R.string.cd_send_message),
                    tint =
                      if (canSend) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
