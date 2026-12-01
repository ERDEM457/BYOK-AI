package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ApiSettings
import com.example.model.AiModelOption
import com.example.model.AiProvider
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ApiKeySheet(
  currentSettings: ApiSettings,
  availableModels: List<AiModelOption>,
  isRefreshingModels: Boolean,
  onRefreshModels: (apiKey: String, provider: AiProvider) -> Unit,
  onDismiss: () -> Unit,
  onSave: (apiKey: String, provider: AiProvider, model: String) -> Unit,
  onRemoveKey: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val context = LocalContext.current
  val systemClipboard = remember(context) {
    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  }

  var selectedProvider by remember { mutableStateOf(currentSettings.provider) }
  var selectedModel by remember { mutableStateOf(currentSettings.model) }
  var apiKeyInput by remember { mutableStateOf(currentSettings.apiKey) }
  var isKeyVisible by remember { mutableStateOf(false) }
  var showEmptyError by remember { mutableStateOf(false) }
  var clipboardFeedback by remember { mutableStateOf<String?>(null) }

  val displayedModels =
    if (selectedProvider == AiProvider.GEMINI) {
      val geminiList =
        availableModels.filter { it.id.startsWith("gemini", ignoreCase = true) }.ifEmpty {
          selectedProvider.models
        }
      if (geminiList.any { it.id == selectedModel }) geminiList
      else listOf(AiModelOption(selectedModel, AiProvider.formatModelDisplayName(selectedModel))) + geminiList
    } else {
      selectedProvider.models
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp)
          .padding(bottom = 24.dp)
          .navigationBarsPadding()
          .imePadding()
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.Key,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(26.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(R.string.sheet_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.sheet_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(20.dp))
      Text(
        text = stringResource(R.string.provider_label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        AiProvider.entries.forEachIndexed { index, provider ->
          SegmentedButton(
            selected = selectedProvider == provider,
            onClick = {
              selectedProvider = provider
              if (provider.models.none { it.id == selectedModel }) {
                selectedModel = provider.defaultModel
              }
              onRefreshModels(apiKeyInput, provider)
            },
            shape = SegmentedButtonDefaults.itemShape(index = index, count = AiProvider.entries.size),
            modifier = Modifier.testTag("provider_chip_${provider.name}"),
          ) {
            Text(text = provider.displayName, style = MaterialTheme.typography.labelLarge)
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.model_label),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (selectedProvider == AiProvider.GEMINI) {
          IconButton(
            onClick = { onRefreshModels(apiKeyInput, selectedProvider) },
            enabled = !isRefreshingModels && apiKeyInput.isNotBlank(),
            modifier = Modifier.size(48.dp).testTag("refresh_models_button"),
          ) {
            if (isRefreshingModels) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
              )
            } else {
              Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = stringResource(R.string.cd_refresh_models),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(4.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        displayedModels.forEach { option ->
          val selected = selectedModel == option.id
          FilterChip(
            selected = selected,
            onClick = { selectedModel = option.id },
            label = { Text(text = option.label, style = MaterialTheme.typography.labelMedium) },
            leadingIcon =
              if (selected) {
                {
                  Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                }
              } else null,
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
            modifier = Modifier.testTag("model_chip_${option.id}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))
      Text(
        text = stringResource(R.string.api_key_field_label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))

      OutlinedTextField(
        value = apiKeyInput,
        onValueChange = {
          apiKeyInput = it
          clipboardFeedback = null
          if (showEmptyError && it.isNotBlank()) showEmptyError = false
        },
        modifier = Modifier.fillMaxWidth().testTag("api_key_input"),
        placeholder = {
          Text(
            text = selectedProvider.keyHint,
            fontFamily = JetBrainsMonoFontFamily,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
          )
        },
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
        singleLine = true,
        isError = showEmptyError,
        visualTransformation =
          if (isKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done,
            autoCorrectEnabled = false,
          ),
        keyboardActions =
          KeyboardActions(
            onDone = {
              if (apiKeyInput.isBlank()) {
                showEmptyError = true
              } else {
                onSave(apiKeyInput, selectedProvider, selectedModel)
              }
            }
          ),
        trailingIcon = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (apiKeyInput.isNotEmpty()) {
              IconButton(
                onClick = {
                  apiKeyInput = ""
                  clipboardFeedback = null
                }
              ) {
                Icon(
                  imageVector = Icons.Outlined.Clear,
                  contentDescription = stringResource(R.string.cd_clear_input),
                )
              }
            }
            IconButton(onClick = { isKeyVisible = !isKeyVisible }) {
              Icon(
                imageVector =
                  if (isKeyVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = stringResource(R.string.cd_toggle_key_visibility),
              )
            }
          }
        },
        supportingText = {
          if (showEmptyError) {
            Text(
              text = stringResource(R.string.key_empty_error),
              color = MaterialTheme.colorScheme.error,
            )
          } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = stringResource(R.string.api_key_helper),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        },
        shape = RoundedCornerShape(14.dp),
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        FilledTonalButton(
          onClick = {
            val clipText =
              systemClipboard.primaryClip
                ?.takeIf { it.itemCount > 0 }
                ?.getItemAt(0)
                ?.coerceToText(context)
                ?.toString()
                ?.trim()
                .orEmpty()
            if (clipText.isNotEmpty()) {
              apiKeyInput = clipText
              showEmptyError = false
              clipboardFeedback = context.getString(R.string.key_pasted_status)
              onRefreshModels(clipText, selectedProvider)
            } else {
              clipboardFeedback = context.getString(R.string.clipboard_empty_status)
            }
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("paste_api_key_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.ContentPaste,
            contentDescription = stringResource(R.string.cd_paste_key),
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.paste_key_button),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        OutlinedButton(
          onClick = {
            val clean = apiKeyInput.trim()
            if (clean.isNotEmpty()) {
              systemClipboard.setPrimaryClip(ClipData.newPlainText("API Key", clean))
              clipboardFeedback = context.getString(R.string.key_copied_status)
            }
          },
          enabled = apiKeyInput.isNotBlank(),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("copy_api_key_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.ContentCopy,
            contentDescription = stringResource(R.string.cd_copy_key),
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.copy_key_button),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      AnimatedVisibility(visible = clipboardFeedback != null) {
        Text(
          text = clipboardFeedback.orEmpty(),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(top = 8.dp),
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      Button(
        onClick = {
          if (apiKeyInput.isBlank()) {
            showEmptyError = true
          } else {
            onSave(apiKeyInput, selectedProvider, selectedModel)
          }
        },
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_api_key_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Text(
          text = stringResource(R.string.save_key_button),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      if (currentSettings.hasApiKey) {
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
          onClick = onRemoveKey,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("clear_api_key_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.error,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.remove_key_button),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}
