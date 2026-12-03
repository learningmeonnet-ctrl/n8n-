package com.riostudio.app.ui.theme

import androidx.compose.foundation.Border
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedShape
import androidx.compose.foundation.shape.RoundedShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CompoundButton
import androidx.compose.material3.FilledTextField
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextInputType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration

// ============================================================================
// RIO Design System - Professional dark studio components
// Palette: background #0E1013, surface #15181D, elevated #1C2027,
// primary text #E8EAED, secondary #A3A9B3, accent #4C8DFF,
// success #3FB27F, warning #E5A93B, error #E5534B
// ============================================================================

val RioColors = RioColorPalette(
    background = Color(0xFF0E1013),
    surface = Color(0xFF15181D),
    elevated = Color(0xFF1C2027),
    primaryText = Color(0xFFE8EAED),
    secondaryText = Color(0xFFA3A9B3),
    accent = Color(0xFF4C8DFF),
    success = Color(0xFF3FB27F),
    warning = Color(0xFFE5A93B),
    error = Color(0xFFE5534B),
    surfaceOnAccent = Color(0xFF0E1013),
    divider = Color(0xFF2A2F37),
    surfaceContainer = Color(0xFF1C2027),
)

data class RioColorPalette(
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val surfaceOnAccent: Color,
    val divider: Color,
    val surfaceContainer: Color,
)

// ----------------------------------------------------------------
// Typography helpers
// ----------------------------------------------------------------
private fun rioTitleLarge() = MaterialTheme.typography.titleLarge.copy(
    fontWeight = FontWeight.SemiBold,
    color = RioColors.primaryText
)
private fun rioTitleMedium() = MaterialTheme.typography.titleMedium.copy(
    fontWeight = FontWeight.Medium,
    color = RioColors.primaryText
)
private fun rioBodyLarge() = MaterialTheme.typography.bodyLarge.copy(
    color = RioColors.primaryText
)
private fun rioBodyMedium() = MaterialTheme.typography.bodyMedium.copy(
    color = RioColors.primaryText
)
private fun rioBodySmall() = MaterialTheme.typography.bodySmall.copy(
    color = RioColors.secondaryText
)
private fun rioLabel() = MaterialTheme.typography.labelLarge.copy(
    fontWeight = FontWeight.Medium,
    color = RioColors.secondaryText
)

// ----------------------------------------------------------------
// RioScaffold - consistent page shell with top bar and telemetry
// ----------------------------------------------------------------
@Composable
fun RioScaffold(
    title: String,
    subtitle: String? = null,
    showTelemetry: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit
) {
    androidx.compose.material3.Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            RioTopAppBar(title = title, subtitle = subtitle)
        },
        containerColor = RioColors.background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (showTelemetry) {
                CompactTelemetryIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(12.dp))
            }
            content(padding)
        }
    }
}

// ----------------------------------------------------------------
// RioTopAppBar
// ----------------------------------------------------------------
@Composable
fun RioTopAppBar(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        modifier = modifier.fillMaxWidth(),
        title = {
            Column(modifier = Modifier.padding(start = 8.dp)) {
                Text(text = title, style = rioTitleMedium())
                subtitle?.let {
                    Text(text = it, style = rioLabel())
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = RioColors.surface,
        ),
        actions = actions
    )
}

// ----------------------------------------------------------------
// RioCard - consistent card with elevated surface
// ----------------------------------------------------------------
@Composable
fun RioCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    clickable: Boolean = false,
    onClick: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val cardMod = if (clickable) {
        modifier.clickable { onClick() }
    } else modifier

    Card(
        modifier = cardMod.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RioColors.surfaceContainer),
        shape = RoundedShape(12.dp),
        elevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            title?.let {
                Text(text = it, style = rioTitleMedium())
                subtitle?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = it, style = rioBodySmall())
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            content()
        }
    }
}

// ----------------------------------------------------------------
// RioButton - primary accent button
// ----------------------------------------------------------------
@Composable
fun RioButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    label: String,
    icon: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) RioColors.accent else RioColors.surfaceContainer,
            contentColor = RioColors.surfaceOnAccent,
            disabledContainerColor = RioColors.surfaceContainer,
            disabledContentColor = RioColors.secondaryText.copy(alpha = 0.5f)
        ),
        shape = RoundedShape(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon?.let {
                Text(text = it, style = rioBodyMedium())
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = label, style = rioBodyMedium().copy(fontWeight = FontWeight.Medium))
        }
    }
}

// ----------------------------------------------------------------
// RioSecondaryButton - outlined secondary action
// ----------------------------------------------------------------
@Composable
fun RioSecondaryButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    label: String
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = androidx.compose.material3.TextButtonDefaults.textButtonColors(
            containerColor = Color.Transparent,
            contentColor = if (enabled) RioColors.accent else RioColors.secondaryText.copy(alpha = 0.5f)
        )
    ) {
        Text(text = label, style = rioBodyMedium().copy(fontWeight = FontWeight.Medium))
    }
}

// ----------------------------------------------------------------
// RioTextField - outlined input field
// ----------------------------------------------------------------
@Composable
fun RioTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String? = null,
    error: Boolean = false,
    errorText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false
) {
    val hasError = error || errorText != null
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label, style = rioLabel()) },
        placeholder = { placeholder?.let { Text(text = it, style = rioBodySmall()) } },
        supportingText = {
            if (hasError && errorText != null) {
                Text(text = errorText, style = rioBodySmall().copy(color = RioColors.error))
            }
        },
        colors = if (hasError) {
            androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = RioColors.error,
                unfocusedBorderColor = RioColors.error.copy(alpha = 0.5f),
                disabledBorderColor = RioColors.divider.copy(alpha = 0.3f),
                focusedLabelColor = RioColors.error,
                unfocusedLabelColor = RioColors.secondaryText,
                disabledLabelColor = RioColors.secondaryText.copy(alpha = 0.3f)
            )
        } else {
            androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = RioColors.accent,
                unfocusedBorderColor = RioColors.divider,
                disabledBorderColor = RioColors.divider.copy(alpha = 0.3f),
                focusedLabelColor = RioColors.accent,
                unfocusedLabelColor = RioColors.secondaryText,
                disabledLabelColor = RioColors.secondaryText.copy(alpha = 0.3f)
            )
        },
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = if (singleLine) ImeAction.Done else null
        ),
        shape = RoundedShape(8.dp)
    )
}

// ----------------------------------------------------------------
// RioProgress - linear progress with stage label
// ----------------------------------------------------------------
@Composable
fun RioProgress(
    progress: Float, // 0..1
    stageLabel: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        stageLabel?.let {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = it, style = rioBodySmall())
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "${(progress * 100).roundToInt()}%", style = rioBodySmall().copy(fontWeight = FontWeight.Medium))
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            progress = progress.coerceIn(0f, 1f),
            color = RioColors.accent,
            trackColor = RioColors.divider
        )
    }
}

// ----------------------------------------------------------------
// RioStatusChip - small status pill
// ----------------------------------------------------------------
@Composable
fun RioStatusChip(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (status.lowercase()) {
        "completed", "ready", "ok", "success" -> RioColors.success to RioColors.surfaceOnAccent
        "failed", "error", "rejected" -> RioColors.error to RioColors.surfaceOnAccent
        "pending", "queued", "running", "rendering", "encoding", "inspecting" -> RioColors.warning to Color(0xFF0E1013)
        "paused" -> RioColors.secondaryText to RioColors.surfaceOnAccent
        else -> RioColors.secondaryText to RioColors.primaryText
    }

    androidx.compose.material3.Chip(
        modifier = modifier,
        colors = androidx.compose.material3.ChipDefaults.chipColors(
            containerColor = bgColor,
            contentColor = textColor
        ),
        label = { Text(text = status.capitalize(), style = rioBodySmall().copy(fontWeight = FontWeight.Medium)) },
        shape = RoundedShape(6.dp)
    )
}

// ----------------------------------------------------------------
// RioSectionHeader - section divider with title
// ----------------------------------------------------------------
@Composable
fun RioSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().verticalAlignment(Alignment.CenterVertically)) {
            Spacer(modifier = Modifier.weight(1f))
            Text(text = title, style = rioTitleMedium().copy(fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(4.dp))
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
            androidx.compose.foundation.layout.Spacer(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(1.dp)
                    .background(RioColors.divider)
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
        }
    }
}

// ----------------------------------------------------------------
// RioEmptyState - empty state with illustration text and action
// ----------------------------------------------------------------
@Composable
fun RioEmptyState(
    icon: String,
    title: String,
    description: String?,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = icon, style = MaterialTheme.typography.displayLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = title, style = rioTitleLarge())
        Spacer(modifier = Modifier.height(8.dp))
        description?.let {
            Text(text = it, style = rioBodySmall(), textAlign = androidx.compose.ui.text.TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
        }
        actionLabel?.let {
            RioButton(onClick = onAction, label = it, modifier = Modifier.width(200.dp))
        }
    }
}

// ----------------------------------------------------------------
// RioErrorCard - error display with recovery action
// ----------------------------------------------------------------
@Composable
fun RioErrorCard(
    error: String,
    recovery: String? = null,
    onRecovery: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    RioCard(
        modifier = modifier.fillMaxWidth(),
        title = "Error",
        subtitle = error,
        content = {
            recovery?.let {
                Spacer(modifier = Modifier.height(12.dp))
                RioSecondaryButton(onClick = onRecovery, label = recovery, modifier = Modifier.fillMaxWidth())
            }
        }
    )
}

// ----------------------------------------------------------------
// RioListItem - consistent list item with leading icon and trailing action
// ----------------------------------------------------------------
@Composable
fun RioListItem(
    leading: String? = null,
    title: String,
    subtitle: String? = null,
    trailing: @Composable () -> Unit = {},
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val itemMod = if (onClick != null) modifier.clickable { onClick() } else modifier
    Row(
        modifier = itemMod.fillMaxWidth().padding(vertical = 8.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading?.let {
            Text(text = it, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = rioBodyMedium())
            subtitle?.let {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = it, style = rioBodySmall())
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        trailing()
    }
    Spacer(modifier = Modifier.fillMaxWidth().height(1.dp).background(RioColors.divider))
}

// ----------------------------------------------------------------
// CompactTelemetryIndicator - keep existing but ensure it compiles
// ----------------------------------------------------------------
// (The existing CompactTelemetryIndicator.kt remains as-is)

// ----------------------------------------------------------------
// String helpers
// ----------------------------------------------------------------
private fun String.capitalize(): String = if (isEmpty()) this else this[0].uppercase() + substring(1)
