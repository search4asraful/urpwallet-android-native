package io.github.search4asraful.urpwallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.search4asraful.urpwallet.logic.CurrencyManager
import io.github.search4asraful.urpwallet.ui.theme.LocalUrpColors
import io.github.search4asraful.urpwallet.ui.theme.UrpTextStyles
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArithmeticDialerSheet(
    initialAmount: String,
    currencyCode: String,
    title: String = "Enter Amount",
    subtitle: String? = null,
    confirmLabel: String = "Done",
    allowNegative: Boolean = false,
    onDismiss: () -> Unit,
    onDone: (String) -> Unit
) {
    val colors = LocalUrpColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var expr by remember(initialAmount) {
        mutableStateOf(if (initialAmount == "0" || initialAmount == "0.0") "" else initialAmount)
    }
    val operators = setOf('+', '-', '*', '/')
    val currencySymbol = remember(currencyCode) { CurrencyManager.getCurrencySymbol(currencyCode) }

    fun currentNumberSegment(): String {
        val lastOpIdx = expr.indexOfLast { it in operators }
        return if (lastOpIdx >= 0) expr.substring(lastOpIdx + 1) else expr
    }

    fun appendChar(ch: String) {
        val seg = currentNumberSegment()
        if (ch == ".") {
            if (seg.contains(".")) return
            expr = if (seg.isEmpty()) "${expr}0." else "$expr."
            return
        }
        val decIndex = seg.indexOf('.')
        if (decIndex >= 0 && seg.length - decIndex > 2) return
        if (seg == "0") {
            expr = expr.dropLast(1) + ch
            return
        }
        if (expr.length >= 24) return
        expr += ch
    }

    fun appendOperator(op: Char) {
        if (expr.isEmpty()) {
            if (op == '-' && allowNegative) expr = "-"
            return
        }
        val last = expr.last()
        if (last in operators) {
            if (expr.length == 1 && expr[0] == '-') return
            expr = expr.dropLast(1) + op
            return
        }
        if (last == '.') {
            expr = expr.dropLast(1) + op
            return
        }
        if (expr.length >= 24) return
        expr += op
    }

    val liveResult = remember(expr) {
        evaluateAmountExpression(expr, allowNegative = allowNegative)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.cardBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.cardSurfaceSubtle)
                        .border(1.dp, colors.cardBorder, CircleShape)
                        .clickable { expr = "" }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        "Clear",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textMuted
                    )
                }
            }

            // Live Expression Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.cardSurfaceSubtle)
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val prettyExpr = expr
                    .replace("*", " × ")
                    .replace("/", " ÷ ")
                    .replace("+", " + ")
                    .replace("-", " - ")
                    .ifBlank { "0" }
                Text(
                    text = "$currencySymbol $prettyExpr",
                    style = UrpTextStyles.amountLarge.copy(fontSize = 20.sp),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (liveResult != null && expr.any { it in operators }) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "= $liveResult",
                        style = UrpTextStyles.amountMedium.copy(fontSize = 16.sp),
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                        maxLines = 1
                    )
                }
            }

            // 4x4 Tactile Matte Keypad
            val rows = listOf(
                listOf("7", "8", "9", "÷"),
                listOf("4", "5", "6", "×"),
                listOf("1", "2", "3", "-"),
                listOf(".", "0", "⌫", "+")
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowKeys.forEach { key ->
                            val isOperator = key in listOf("÷", "×", "-", "+")
                            val bg = if (isOperator) {
                                if (colors.isDark) Color(0xFF252C3B) else Color(0xFFE2E8F0)
                            } else {
                                colors.cardSurfaceSubtle
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(bg)
                                    .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                                    .clickable {
                                        when (key) {
                                            "÷" -> appendOperator('/')
                                            "×" -> appendOperator('*')
                                            "-" -> appendOperator('-')
                                            "+" -> appendOperator('+')
                                            "⌫" -> if (expr.isNotEmpty()) expr = expr.dropLast(1)
                                            else -> appendChar(key)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (key == "⌫") {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Backspace",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = key,
                                        style = UrpTextStyles.amountLarge.copy(fontSize = if (isOperator) 22.sp else 20.sp),
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full-width invertedSurface Done pill button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(CircleShape)
                    .background(colors.invertedSurface)
                    .clickable {
                        val finalVal = evaluateAmountExpression(expr, allowNegative = allowNegative) ?: expr
                        onDone(finalVal)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    confirmLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onInvertedSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarDateTimeSheet(
    initialIsoDate: String,
    initialTime24: String,
    showTimePicker: Boolean = true,
    onDismiss: () -> Unit,
    onApply: (isoDate: String, time24: String) -> Unit
) {
    val colors = LocalUrpColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialDate = remember(initialIsoDate) {
        runCatching { LocalDate.parse(initialIsoDate) }.getOrElse { LocalDate.now() }
    }
    val initialTime = remember(initialTime24) {
        runCatching { LocalTime.parse(initialTime24, DateTimeFormatter.ofPattern("H:mm")) }
            .getOrElse { LocalTime.now() }
    }

    var selectedDate by remember { mutableStateOf(initialDate) }
    var displayMonth by remember { mutableStateOf(YearMonth.from(initialDate)) }
    var hour24 by remember { mutableIntStateOf(initialTime.hour) }
    var minute by remember { mutableIntStateOf(initialTime.minute) }

    val today = remember { LocalDate.now() }
    val monthTitle = remember(displayMonth) {
        "${displayMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${displayMonth.year}"
    }

    val isPm = hour24 >= 12
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.cardBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Month/Year, < > chevrons, Today pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    monthTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.cardSurfaceSubtle)
                            .border(1.dp, colors.cardBorder, CircleShape)
                            .clickable {
                                selectedDate = today
                                displayMonth = YearMonth.from(today)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "Today",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.cardSurfaceSubtle)
                            .border(1.dp, colors.cardBorder, CircleShape)
                            .clickable { displayMonth = displayMonth.minusMonths(1) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month", tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.cardSurfaceSubtle)
                            .border(1.dp, colors.cardBorder, CircleShape)
                            .clickable { displayMonth = displayMonth.plusMonths(1) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next month", tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // 7-Column Weekday Headers
            val weekdays = listOf("S", "M", "T", "W", "T", "F", "S")
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textMuted
                    )
                }
            }

            // 7-Column Calendar Grid
            val firstOfMonth = displayMonth.atDay(1)
            val startOffset = firstOfMonth.dayOfWeek.value % 7 // Sunday = 0
            val daysInMonth = displayMonth.lengthOfMonth()
            val totalCells = ((startOffset + daysInMonth + 6) / 7) * 7

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (rowStart in 0 until totalCells step 7) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (col in 0 until 7) {
                            val cellIndex = rowStart + col
                            val dayNum = cellIndex - startOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val date = displayMonth.atDay(dayNum)
                                val isSelected = date == selectedDate
                                val isToday = date == today
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) colors.invertedSurface else Color.Transparent)
                                        .clickable { selectedDate = date },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = dayNum.toString(),
                                            style = UrpTextStyles.amountMedium.copy(fontSize = 13.5.sp),
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) colors.onInvertedSurface else colors.textPrimary
                                        )
                                        if (isToday) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) colors.onInvertedSurface else colors.primary)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(40.dp))
                            }
                        }
                    }
                }
            }

            if (showTimePicker) {
                HorizontalDivider(color = colors.cardBorder)

                // Inline Time Row: Hour/Minute pills + AM | PM inverted pill toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Time",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Hour stepper pill
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.cardSurfaceSubtle)
                                .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Remove,
                                contentDescription = "Decrease hour",
                                tint = colors.textMuted,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable { hour24 = (hour24 + 23) % 24 }
                                    .padding(4.dp)
                            )
                            Text(
                                text = String.format(Locale.US, "%02d", hour12),
                                style = UrpTextStyles.amountMedium,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Increase hour",
                                tint = colors.textMuted,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable { hour24 = (hour24 + 1) % 24 }
                                    .padding(4.dp)
                            )
                        }

                        Text(":", style = UrpTextStyles.amountMedium, color = colors.textMuted)

                        // Minute stepper pill
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.cardSurfaceSubtle)
                                .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Remove,
                                contentDescription = "Decrease minute",
                                tint = colors.textMuted,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable { minute = (minute + 59) % 60 }
                                    .padding(4.dp)
                            )
                            Text(
                                text = String.format(Locale.US, "%02d", minute),
                                style = UrpTextStyles.amountMedium,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Increase minute",
                                tint = colors.textMuted,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable { minute = (minute + 1) % 60 }
                                    .padding(4.dp)
                            )
                        }

                        // AM | PM inverted pill toggle
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.cardSurfaceSubtle)
                                .border(1.dp, colors.cardBorder, CircleShape)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            listOf(false to "AM", true to "PM").forEach { (pmFlag, label) ->
                                val active = isPm == pmFlag
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (active) colors.invertedSurface else Color.Transparent)
                                        .clickable {
                                            if (pmFlag && !isPm) hour24 = (hour24 + 12) % 24
                                            else if (!pmFlag && isPm) hour24 = (hour24 + 12) % 24
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) colors.onInvertedSurface else colors.textMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full-width invertedSurface Apply Date & Time pill button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(CircleShape)
                    .background(colors.invertedSurface)
                    .clickable {
                        val iso = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
                        val t24 = String.format(Locale.US, "%02d:%02d", hour24, minute)
                        onApply(iso, t24)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (showTimePicker) "Apply Date & Time" else "Apply Date",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onInvertedSurface
                )
            }
        }
    }
}

data class PickerOption<T>(
    val value: T,
    val title: String,
    val subtitle: String? = null,
    val badgeColor: Color? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> UrpPickerSheet(
    title: String,
    options: List<PickerOption<T>>,
    selectedValue: T?,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalUrpColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.cardBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(options) { opt ->
                    val isSelected = opt.value == selectedValue
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) colors.cardSurfaceSubtle else Color.Transparent)
                            .border(
                                1.dp,
                                if (isSelected) colors.invertedSurface.copy(alpha = 0.45f) else colors.cardBorder,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                onSelect(opt.value)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (opt.badgeColor != null) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(opt.badgeColor)
                                )
                            }
                            Column {
                                Text(
                                    opt.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!opt.subtitle.isNullOrBlank()) {
                                    Text(
                                        opt.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(colors.invertedSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = colors.onInvertedSurface,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
