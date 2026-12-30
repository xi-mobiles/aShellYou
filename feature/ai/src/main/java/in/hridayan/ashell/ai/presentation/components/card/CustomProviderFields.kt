package `in`.hridayan.ashell.ai.presentation.components.card

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import `in`.hridayan.ashell.ai.data.local.CustomProviderConfig
import `in`.hridayan.ashell.core.presentation.components.haptic.withHaptic
import `in`.hridayan.ashell.core.resources.R

/**
 * Base URL and model entry for the custom OpenAI-compatible provider, shown above its API key
 * controls. The endpoint is saved separately from the key because key verification already needs
 * it: save endpoint first, then the key is verified against it.
 */
@Composable
fun CustomProviderFields(
    config: CustomProviderConfig,
    onSave: (baseUrl: String, model: String) -> Unit,
) {
    val baseUrlState = key("custom_base_url", config.baseUrl) {
        rememberTextFieldState(config.baseUrl)
    }
    val modelState = key("custom_model", config.model) {
        rememberTextFieldState(config.model)
    }

    val baseUrl = baseUrlState.text.toString()
    val model = modelState.text.toString()
    val isValid = CustomProviderConfig.chatCompletionsUrl(baseUrl) != null && model.isNotBlank()
    val isChanged = baseUrl.trim() != config.baseUrl || model.trim() != config.model

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.custom_provider_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            state = baseUrlState,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.custom_provider_base_url)) },
            placeholder = { Text(stringResource(R.string.custom_provider_base_url_hint)) },
            keyboardOptions = KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Next
            ),
            isError = baseUrl.isNotBlank() &&
                CustomProviderConfig.chatCompletionsUrl(baseUrl) == null,
            lineLimits = TextFieldLineLimits.SingleLine,
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            state = modelState,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.custom_provider_model)) },
            placeholder = { Text(stringResource(R.string.custom_provider_model_hint)) },
            keyboardOptions = KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            lineLimits = TextFieldLineLimits.SingleLine,
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = withHaptic { onSave(baseUrl, model) },
            enabled = isValid && isChanged,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.custom_provider_save_endpoint))
        }

        Spacer(Modifier.height(12.dp))
    }
}
