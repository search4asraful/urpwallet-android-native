package io.github.search4asraful.urpwallet.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.ui.graphics.SolidColor
import io.github.search4asraful.urpwallet.logic.DateFormatUtils
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors

fun parseHexColor(hex: String?, fallback: Color = Color(0xFF10B981)): Color {
    if (hex.isNullOrBlank()) return fallback
    return runCatching {
        Color(android.graphics.Color.parseColor(hex.trim()))
    }.getOrDefault(fallback)
}

fun iconForName(name: String?): ImageVector = when (name) {
    "ShoppingBag" -> Icons.Default.ShoppingBag
    "Utensils" -> Icons.Default.Restaurant
    "Shirt" -> Icons.Default.ShoppingCart
    "Home" -> Icons.Default.Home
    "Car" -> Icons.Default.DirectionsCar
    "Fuel" -> Icons.Default.LocalGasStation
    "Film" -> Icons.Default.Movie
    "Wifi" -> Icons.Default.Wifi
    "Activity" -> Icons.Default.FitnessCenter
    "Landmark" -> Icons.Default.AccountBalance
    "Briefcase" -> Icons.Default.Work
    "Laptop" -> Icons.Default.Laptop
    "TrendingUp" -> Icons.AutoMirrored.Filled.TrendingUp
    "Gift" -> Icons.Default.CardGiftcard
    "CreditCard" -> Icons.Default.CreditCard
    "PiggyBank" -> Icons.Default.Savings
    "Wallet" -> Icons.Default.AccountBalanceWallet
    else -> Icons.Default.AttachMoney
}

@Composable
fun UrpCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalUrpColors.current
    val shape = RoundedCornerShape(18.dp)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}

@Composable
fun UrpHeroCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalUrpColors.current
    val shape = RoundedCornerShape(22.dp)
    val gradient = Brush.linearGradient(
        colors = listOf(
            colors.surface,
            colors.primarySubtle.copy(alpha = if (colors.isDark) 0.55f else 0.7f)
        )
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(gradient)
            .border(1.dp, colors.primary.copy(alpha = 0.25f), shape)
            .padding(20.dp)
    ) {
        Column(content = content)
    }
}

@Composable
fun StatusPill(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = LocalUrpColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = colors.primary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val colors = LocalUrpColors.current
    UrpCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(24.dp))
            }
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun UrpProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalUrpColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "progress_bar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(colors.surfaceSubtle)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalUrpColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(22.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.dangerSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = colors.danger, modifier = Modifier.size(22.dp))
            }
        },
        title = { Text(title, fontWeight = FontWeight.Bold, color = colors.textPrimary) },
        text = { Text(message, color = colors.textSecondary, textAlign = TextAlign.Center) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.danger)
            ) { Text("Delete", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = colors.textMuted) }
        }
    )
}

@Composable
fun UrpModalHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onDismiss: () -> Unit
) {
    val colors = LocalUrpColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    if (subtitle != null) {
                        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                    }
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceSubtle)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = colors.textMuted, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = colors.border)
    }
}

@Composable
fun UrpAmountInputCard(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    currencySymbol: String = "",
    accentColor: Color? = null
) {
    val colors = LocalUrpColors.current
    val tint = accentColor ?: colors.primary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.textMuted)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (currencySymbol.isNotBlank()) {
                Text(currencySymbol, style = UrpTextStyles.amountLarge, color = tint)
            }
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text("0.00", style = UrpTextStyles.amountHero, color = colors.textMuted.copy(alpha = 0.4f))
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = UrpTextStyles.amountHero.copy(color = colors.textPrimary),
                    singleLine = true,
                    cursorBrush = SolidColor(tint),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun <T> UrpSegmentedSelector(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    activeColor: Color? = null
) {
    val colors = LocalUrpColors.current
    val pillColor = activeColor ?: colors.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (item, label) ->
            val isSelected = item == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) pillColor else Color.Transparent)
                    .clickable { onSelect(item) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color(0xFFF1F5F9) else colors.textSecondary
                )
            }
        }
    }
}

@Composable
fun UrpModalActionBar(
    saveLabel: String = "Save",
    saveEnabled: Boolean = true,
    onSave: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val colors = LocalUrpColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = colors.border)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onDelete != null) {
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.danger),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Delete", fontWeight = FontWeight.SemiBold)
                }
            }
            Button(
                onClick = onSave,
                enabled = saveEnabled,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text(saveLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun UrpPinDialer(
    pin: String,
    maxLength: Int = 4,
    enabled: Boolean = true,
    onPinChange: (String) -> Unit,
    onPinComplete: ((String) -> Unit)? = null,
    onBiometricClick: (() -> Unit)? = null
) {
    val colors = LocalUrpColors.current

    fun handleDigit(digit: String) {
        if (!enabled || pin.length >= maxLength) return
        val next = pin + digit
        onPinChange(next)
        if (next.length == maxLength) {
            onPinComplete?.invoke(next)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // PIN Dots Indicator
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until maxLength) {
                val filled = i < pin.length
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (filled) colors.primary else colors.surfaceSubtle)
                        .border(
                            width = 1.5.dp,
                            color = if (filled) colors.primary else colors.borderStrong,
                            shape = CircleShape
                        )
                )
            }
        }

        // 3x4 Numeric Keypad
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            rows.forEach { rowDigits ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    rowDigits.forEach { digit ->
                        DialerKeyButton(
                            label = digit,
                            enabled = enabled && pin.length < maxLength,
                            onClick = { handleDigit(digit) }
                        )
                    }
                }
            }
            // Bottom row: Biometric (or Clear), 0, Backspace
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onBiometricClick != null) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(colors.primarySubtle)
                            .clickable(enabled = enabled) { onBiometricClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = "Biometrics", tint = colors.primary, modifier = Modifier.size(26.dp))
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .clickable(enabled = enabled && pin.isNotEmpty()) { onPinChange("") },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Clear",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (pin.isNotEmpty()) colors.textMuted else colors.textMuted.copy(alpha = 0.3f)
                        )
                    }
                }

                DialerKeyButton(
                    label = "0",
                    enabled = enabled && pin.length < maxLength,
                    onClick = { handleDigit("0") }
                )

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceSubtle)
                        .clickable(enabled = enabled && pin.isNotEmpty()) {
                            if (pin.isNotEmpty()) onPinChange(pin.dropLast(1))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Backspace",
                        tint = if (pin.isNotEmpty()) colors.textPrimary else colors.textMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DialerKeyButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalUrpColors.current
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.border, CircleShape)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = UrpTextStyles.amountLarge,
            color = if (enabled) colors.textPrimary else colors.textMuted
        )
    }
}

@Composable
fun PinLockOverlay(
    pinError: String?,
    lockoutRemainingSec: Int = 0,
    onUnlock: (String) -> Unit,
    onBiometricClick: (() -> Unit)? = null
) {
    val colors = LocalUrpColors.current
    var pin by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(colors.primarySubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = colors.primary, modifier = Modifier.size(28.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("UrpWallet Locked", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text("Enter your master PIN to continue", style = MaterialTheme.typography.bodySmall, color = colors.textMuted)
            }

            if (pinError != null) {
                Text(pinError, color = colors.danger, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
            }

            UrpPinDialer(
                pin = pin,
                enabled = lockoutRemainingSec == 0,
                onPinChange = { pin = it },
                onPinComplete = { completed ->
                    onUnlock(completed)
                    pin = ""
                },
                onBiometricClick = onBiometricClick
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrpDatePickerField(
    label: String,
    isoDate: String,
    dateFormat: String = "YYYY-MM-DD",
    optional: Boolean = false,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalUrpColors.current
    var showPicker by remember { mutableStateOf(false) }
    val displayText = if (isoDate.isBlank()) {
        if (optional) "$label (Optional)" else label
    } else {
        DateFormatUtils.formatDate(isoDate, dateFormat)
    }

    OutlinedButton(
        onClick = { showPicker = true },
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.height(52.dp)
    ) {
        Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.primary)
        Spacer(Modifier.width(6.dp))
        Text(
            displayText,
            color = if (isoDate.isBlank()) colors.textMuted else colors.textPrimary,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        if (optional && isoDate.isNotBlank()) {
            IconButton(
                onClick = { onDateSelected("") },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Clear date", modifier = Modifier.size(14.dp), tint = colors.textMuted)
            }
        }
    }

    if (showPicker) {
        val initialMillis = remember(isoDate) {
            runCatching {
                LocalDate.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE)
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli()
            }.getOrElse { System.currentTimeMillis() }
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            .format(DateTimeFormatter.ISO_LOCAL_DATE)
                        onDateSelected(picked)
                    }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
