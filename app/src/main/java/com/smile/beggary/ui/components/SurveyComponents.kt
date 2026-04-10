package com.smile.beggary.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import com.smile.beggary.ui.theme.*

/**
 * 🏛️ SMILE Official "Gov-Grade" Reusable Components
 * All elements follow a structured, high-contrast Material 3 standard.
 */

@Composable
fun SurveyProgressBar(currentStep: Int, totalSteps: Int, stepLabel: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stepLabel.uppercase(), style = MaterialTheme.typography.labelMedium, color = TextSecondary, letterSpacing = 1.sp)
            Text("Step $currentStep / $totalSteps", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = SmileAccent)
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { currentStep.toFloat() / totalSteps.toFloat() },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(SmileShapes.small),
            color = SmileAccent,
            trackColor = NeutralGray100
        )
    }
}

@Composable
fun AnnotatedLabel(text: String, baseStyle: androidx.compose.ui.text.TextStyle) {
    Text(
        text = buildAnnotatedString {
            append(text.replace("*", ""))
            if (text.contains("*")) {
                withStyle(style = SpanStyle(color = SmileError, fontWeight = FontWeight.Bold)) {
                    append("*")
                }
            }
        },
        style = baseStyle
    )
}

@Composable
fun SurveySection(title: String, icon: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = SmileShapes.medium,
        colors = CardDefaults.cardColors(containerColor = SmileCardLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(icon, fontSize = 22.sp)
                Spacer(Modifier.width(12.dp))
                AnnotatedLabel(title, MaterialTheme.typography.titleLarge.copy(color = SmileBlue, fontWeight = FontWeight.Bold))
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = NeutralGray100)
            content()
        }
    }
}

@Composable
fun SmileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    topLabel: String? = null,
    topHelperText: String? = null,
    readOnly: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (topLabel != null) {
            Text(
                text = topLabel,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        if (topHelperText != null) {
            Text(
                text = topHelperText,
                style = MaterialTheme.typography.labelSmall,
                color = TextHint,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            label = { 
                Text(
                    text = buildAnnotatedString {
                        append(label.replace("*", ""))
                        if (label.contains("*")) {
                            withStyle(style = SpanStyle(color = SmileError, fontWeight = FontWeight.Bold)) {
                                append("*")
                            }
                        }
                    }
                )
            },
            leadingIcon = { Icon(icon, contentDescription = null, tint = SmileBlue) },
            modifier = modifier.fillMaxWidth(),
            isError = isError,
            shape = SmileShapes.small,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black, fontWeight = FontWeight.Bold),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SmileBlue,
                unfocusedBorderColor = NeutralGray400,
                focusedLabelColor = SmileBlue,
                cursorColor = SmileBlue,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            ),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else 10
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun SmileDatePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isError: Boolean = false,
    errorMessage: String? = null,
    modifier: Modifier = Modifier,
    maxDateMillis: Long? = System.currentTimeMillis()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val calendar = java.util.Calendar.getInstance()
    if (value.isNotEmpty() && value.contains("/")) {
        try {
            val parts = value.split("/")
            if (parts.size == 3) {
                calendar.set(java.util.Calendar.DAY_OF_MONTH, parts[0].toInt())
                calendar.set(java.util.Calendar.MONTH, parts[1].toInt() - 1)
                calendar.set(java.util.Calendar.YEAR, parts[2].toInt())
            }
        } catch(e: Exception) {}
    }

    val datePickerDialog = android.app.DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val formattedDate = String.format(java.util.Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year)
            onValueChange(formattedDate)
        },
        calendar.get(java.util.Calendar.YEAR),
        calendar.get(java.util.Calendar.MONTH),
        calendar.get(java.util.Calendar.DAY_OF_MONTH)
    )

    if (maxDateMillis != null) {
        datePickerDialog.datePicker.maxDate = maxDateMillis
    }

    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    if (isPressed) {
        LaunchedEffect(isPressed) {
            datePickerDialog.show()
        }
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {}, // ReadOnly
            readOnly = true,
            label = { 
                Text(
                    text = buildAnnotatedString {
                        append(label.replace("*", ""))
                        if (label.contains("*")) {
                            withStyle(style = SpanStyle(color = SmileError, fontWeight = FontWeight.Bold)) {
                                append("*")
                            }
                        }
                    }
                )
            },
            leadingIcon = { Icon(icon, contentDescription = null, tint = SmileBlue) },
            interactionSource = interactionSource,
            modifier = Modifier.fillMaxWidth(),
            isError = isError,
            shape = SmileShapes.small,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black, fontWeight = FontWeight.Bold),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SmileBlue,
                unfocusedBorderColor = NeutralGray400,
                focusedLabelColor = SmileBlue,
                cursorColor = SmileBlue,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            ),
            singleLine = true
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun YesNoQuestion(question: String?, value: Boolean?, onChange: (Boolean?) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!question.isNullOrEmpty()) {
            AnnotatedLabel(question, MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(8.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            listOf(true to "a) Yes", false to "b) No").forEach { (v, label) ->
                FilterChip(
                    selected = value == v,
                    onClick = { 
                        // BRD: Non-mandatory Yes/No fields support deselection
                        if (value == v) onChange(null) else onChange(v) 
                    },
                    label = { 
                        Text(
                            text = label, 
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = if (value == v) Color.White else TextPrimary,
                                fontWeight = if (value == v) FontWeight.ExtraBold else FontWeight.Medium
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) 
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SmileBlue,
                        selectedLabelColor = Color.White,
                        containerColor = Color.White,
                        labelColor = TextPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = value == v,
                        borderColor = if (value == v) Color.Transparent else NeutralGray400,
                        borderWidth = 1.dp
                    ),
                    shape = SmileShapes.extraLarge
                )
            }
        }
    }
}

/**
 * Strips alphabetical/numeric prefixes from option labels for clean UI display.
 * Examples: "a) Yes" → "Yes", "b. No" → "No", "k. Vocational" → "Vocational"
 * Does NOT affect the underlying data value — only the displayed text.
 */
private fun stripOptionPrefix(option: String): String {
    // Match patterns like: "a) ", "b. ", "a. ", "k) ", "ii) ", "1) ", "p) "
    return option.replace(Regex("""^[a-zA-Z0-9]{1,3}[.)]\s*"""), "").trim()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRowChips(options: List<String>, selected: Set<String>, onToggle: (String) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            FilterChip(
                selected = selected.contains(option),
                onClick = { onToggle(option) },
                label = { 
                    Text(
                        text = stripOptionPrefix(option), 
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    ) 
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SmileBlue,
                    selectedLabelColor = Color.White
                ),
                shape = SmileShapes.medium
            )
        }
    }
}

@Composable
fun MediaActionCard(
    title: String,
    subtitle: String,
    emoji: String,
    captured: Boolean,
    mandatory: Boolean,
    onAction: () -> Unit,
    onReset: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onAction),
        shape = SmileShapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (captured) SmileSuccessLight else Color.White
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (captured) SmileSuccess.copy(0.3f) else NeutralGray100
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(SmileShapes.small)
                    .background(if (captured) SmileSuccessLight else SmileBlueMuted),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 24.sp)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (mandatory) "$title *" else title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            if (captured) {
                IconButton(onClick = onReset) {
                    Icon(Icons.Default.RestartAlt, "Reset Capture", tint = SmileError)
                }
                Icon(Icons.Default.CheckCircle, "Captured", tint = SmileSuccess)
            } else {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = NeutralGray400)
            }
        }
    }
}
@Composable
fun MediaCaptureButton(
    label: String,
    uri: android.net.Uri?,
    icon: ImageVector,
    onCaptured: (android.net.Uri?) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showCamera by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    
    // 🛡️ Universal Camera Permission Handler
    val hasCameraPermission = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission.value = granted
        if (granted) showCamera = true
    }

    if (showCamera) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showCamera = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                SecureCameraView(
                    onImageCaptured = {
                        onCaptured(it)
                        showCamera = false
                    },
                    onCancel = { showCamera = false }
                )
            }
        }
    } else {
        OutlinedButton(
            onClick = {
                if (hasCameraPermission.value) {
                    showCamera = true
                } else {
                    permissionLauncher.launch(android.Manifest.permission.CAMERA)
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = SmileShapes.medium,
            border = BorderStroke(1.5.dp, if (uri != null) SmileSuccess else SmileBlue),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = if (uri != null) SmileSuccess else SmileBlue
            )
        ) {
            Icon(if (uri != null) Icons.Default.CheckCircle else icon, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (uri != null) "Photo Captured ✅" else label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmileDropdownField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    options: List<String>,
    icon: ImageVector,
    isError: Boolean = false,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = {}, // Read-only
                readOnly = true,
                label = { 
                    Text(
                        text = buildAnnotatedString {
                            append(label.replace("*", ""))
                            if (label.contains("*")) {
                                withStyle(style = SpanStyle(color = SmileError, fontWeight = FontWeight.Bold)) {
                                    append("*")
                                }
                            }
                        }
                    )
                },
                leadingIcon = { Icon(icon, contentDescription = null, tint = SmileBlue) },
                trailingIcon = { 
                    Icon(
                        if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier.clickable { expanded = !expanded }
                    )
                },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                isError = isError,
                shape = SmileShapes.small,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black, fontWeight = FontWeight.Bold),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SmileBlue,
                    unfocusedBorderColor = NeutralGray400,
                    focusedLabelColor = SmileBlue,
                    cursorColor = SmileBlue,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                singleLine = true
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                options.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption, style = MaterialTheme.typography.bodyLarge) },
                        onClick = {
                            onValueChange(selectionOption)
                            expanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}
