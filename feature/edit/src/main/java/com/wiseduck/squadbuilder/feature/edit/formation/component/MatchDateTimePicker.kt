package com.wiseduck.squadbuilder.feature.edit.formation.component

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadBuilderTheme
import com.wiseduck.squadbuilder.core.designsystem.theme.SquadColorTokens
import com.wiseduck.squadbuilder.feature.edit.R
import com.wiseduck.squadbuilder.feature.edit.formation.data.QuickMatchDay
import com.wiseduck.squadbuilder.feature.edit.formation.data.hourOfPeriod
import com.wiseduck.squadbuilder.feature.edit.formation.data.isAfternoon
import com.wiseduck.squadbuilder.feature.edit.formation.data.minuteOptions
import com.wiseduck.squadbuilder.feature.edit.formation.data.quickMatchDays
import com.wiseduck.squadbuilder.feature.edit.formation.data.sundayFirstWeeks
import com.wiseduck.squadbuilder.feature.edit.formation.data.withAfternoon
import com.wiseduck.squadbuilder.feature.edit.formation.data.withHourOfPeriod
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import com.wiseduck.squadbuilder.core.ui.R as CoreUiR

enum class MatchPickerStep { Date, Time }

private val DefaultMatchTime: LocalTime = LocalTime.of(8, 0)
private val PickerBodyHeight = 348.dp
private val WheelItemHeight = 44.dp
private val WheelHeight = 220.dp
private val WheelEdgePadding = 88.dp
private const val AUTO_ADVANCE_DELAY_MS = 260L

@Composable
fun MatchDateTimePicker(
    initialStep: MatchPickerStep,
    initialDate: LocalDate?,
    initialTime: LocalTime?,
    onBack: () -> Unit,
    onConfirm: (LocalDate, LocalTime) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val scope = rememberCoroutineScope()
    var date by rememberSaveable { mutableStateOf(initialDate) }
    var time by rememberSaveable { mutableStateOf(initialTime) }
    var month by rememberSaveable { mutableStateOf(YearMonth.from(initialDate ?: today)) }
    var step by rememberSaveable { mutableStateOf(if (initialDate == null) MatchPickerStep.Date else initialStep) }

    fun openTime() {
        if (time == null) time = DefaultMatchTime
        step = MatchPickerStep.Time
    }

    Column(modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        PickerHeader(onBack = onBack, onClear = onClear.takeIf { initialDate != null })
        StepTabs(
            step = step,
            dateText = date?.let { formatMatchDate(it, today) },
            timeText = time?.let { formatMatchTime(it) },
            isTimeEnabled = date != null,
            onDateClick = { step = MatchPickerStep.Date },
            onTimeClick = ::openTime,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = PickerBodyHeight)
                .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, top = 14.dp),
        ) {
            val currentTime = time
            if (step == MatchPickerStep.Time && currentTime != null) {
                TimeWheels(time = currentTime, onTimeChange = { time = it }, modifier = Modifier.padding(top = 48.dp))
            } else {
                MatchCalendar(
                    month = month,
                    selectedDate = date,
                    today = today,
                    onMonthChange = { month = it },
                    onDateClick = {
                        date = it
                        month = YearMonth.from(it)
                        if (time == null) {
                            scope.launch {
                                delay(AUTO_ADVANCE_DELAY_MS)
                                openTime()
                            }
                        }
                    },
                )
            }
        }
        Button(
            onClick = {
                val pickedDate = date
                val pickedTime = time
                if (pickedDate != null && pickedTime != null) onConfirm(pickedDate, pickedTime)
            },
            enabled = date != null && time != null,
            modifier = Modifier
                .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, top = 12.dp, bottom = 16.dp)
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(SquadBuilderTheme.radius.md),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                disabledContainerColor = SquadColorTokens.Surface2,
                disabledContentColor = SquadColorTokens.TextTertiary,
            ),
        ) {
            Text(stringResource(R.string.match_sheet_done), style = SquadBuilderTheme.typography.body1Bold)
        }
    }
}

@Composable
private fun PickerHeader(
    onBack: () -> Unit,
    onClear: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.padding(start = 6.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChevronButton(description = stringResource(R.string.match_picker_back), onClick = onBack)
        Text(
            text = stringResource(R.string.match_picker_title),
            modifier = Modifier.weight(1f),
            style = SquadBuilderTheme.typography.headline18Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (onClear != null) {
            Text(
                text = stringResource(R.string.match_picker_clear),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onClear)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                style = SquadBuilderTheme.typography.label2SemiBold,
                color = SquadColorTokens.TextSecondary,
            )
        }
    }
}

@Composable
private fun ChevronButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isForward: Boolean = false,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(CoreUiR.drawable.ic_back),
            contentDescription = description,
            modifier = Modifier
                .size(20.dp)
                .rotate(if (isForward) 180f else 0f),
            tint = SquadColorTokens.TextSecondary,
        )
    }
}

@Composable
private fun StepTabs(
    step: MatchPickerStep,
    dateText: String?,
    timeText: String?,
    isTimeEnabled: Boolean,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .padding(start = SquadBuilderTheme.spacing.screenX, end = SquadBuilderTheme.spacing.screenX, top = 10.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SquadColorTokens.Bg)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        StepTab(
            label = stringResource(R.string.match_date),
            value = dateText,
            isSelected = step == MatchPickerStep.Date,
            isEnabled = true,
            onClick = onDateClick,
            modifier = Modifier.weight(1f),
        )
        StepTab(
            label = stringResource(R.string.match_time),
            value = timeText,
            isSelected = step == MatchPickerStep.Time,
            isEnabled = isTimeEnabled,
            onClick = onTimeClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StepTab(
    label: String,
    value: String?,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) SquadColorTokens.Surface3 else Color.Transparent)
            .selectable(selected = isSelected, enabled = isEnabled, role = Role.Tab, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = label, style = SquadBuilderTheme.typography.caption1Regular, color = SquadColorTokens.TextTertiary)
        Text(
            text = value ?: stringResource(R.string.match_picker_unset),
            style = SquadBuilderTheme.typography.body15SemiBold,
            color = if (isSelected) SquadColorTokens.TextPrimary else SquadColorTokens.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MatchCalendar(
    month: YearMonth,
    selectedDate: LocalDate?,
    today: LocalDate,
    onMonthChange: (YearMonth) -> Unit,
    onDateClick: (LocalDate) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            quickMatchDays(today).forEach { (day, date) ->
                QuickDayPill(text = quickDayLabel(day), isSelected = date == selectedDate, onClick = { onDateClick(date) })
            }
        }
        Row(modifier = Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = formatWithSkeleton(month.atDay(1), "yMMMM"),
                modifier = Modifier.weight(1f),
                style = SquadBuilderTheme.typography.body15SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            ChevronButton(
                description = stringResource(R.string.match_picker_previous_month),
                onClick = { onMonthChange(month.minusMonths(1)) },
            )
            ChevronButton(
                description = stringResource(R.string.match_picker_next_month),
                onClick = { onMonthChange(month.plusMonths(1)) },
                isForward = true,
            )
        }
        val weeks = remember(month) { month.sundayFirstWeeks() }
        Row {
            weeks[1].forEach { date ->
                Text(
                    text = date?.dayOfWeek?.getDisplayName(TextStyle.NARROW, Locale.getDefault()).orEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    style = SquadBuilderTheme.typography.caption1Regular,
                    color = SquadColorTokens.TextTertiary,
                    textAlign = TextAlign.Center,
                )
            }
        }
        weeks.forEach { week ->
            Row {
                week.forEach { date ->
                    if (date == null) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        CalendarDay(
                            date = date,
                            isSelected = date == selectedDate,
                            isToday = date == today,
                            isPast = date.isBefore(today),
                            onClick = { onDateClick(date) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickDayPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = text,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isSelected) Color.White else SquadColorTokens.Surface2)
            .selectable(selected = isSelected, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = SquadBuilderTheme.typography.label2SemiBold,
        color = if (isSelected) Color.Black else SquadColorTokens.TextSecondary,
        maxLines = 1,
    )
}

@Composable
private fun quickDayLabel(day: QuickMatchDay): String = stringResource(
    when (day) {
        QuickMatchDay.ThisSaturday -> R.string.match_picker_this_saturday
        QuickMatchDay.ThisSunday -> R.string.match_picker_this_sunday
        QuickMatchDay.NextSaturday -> R.string.match_picker_next_saturday
        QuickMatchDay.NextSunday -> R.string.match_picker_next_sunday
    },
)

@Composable
private fun CalendarDay(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    isPast: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = formatWithSkeleton(date, "yMMMdE")
    Box(modifier = modifier.height(38.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                .border(1.5.dp, if (isToday && !isSelected) SquadColorTokens.Surface3 else Color.Transparent, CircleShape)
                .selectable(selected = isSelected, role = Role.Button, onClick = onClick)
                .semantics { contentDescription = description },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = SquadBuilderTheme.typography.body2Regular.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                ),
                color = when {
                    isSelected -> Color.White
                    isPast -> SquadColorTokens.TextTertiary
                    else -> SquadColorTokens.TextPrimary
                },
            )
        }
    }
}

@Composable
private fun TimeWheels(
    time: LocalTime,
    onTimeChange: (LocalTime) -> Unit,
    modifier: Modifier = Modifier,
) {
    val minutes = remember { minuteOptions(time.minute) }
    val periods = persistentListOf(stringResource(R.string.match_picker_am), stringResource(R.string.match_picker_pm))
    val hourLabels = remember { (1..12).map { it.toString() }.toPersistentList() }
    val minuteLabels = remember { minutes.map { it.toString().padStart(2, '0') }.toPersistentList() }

    Box(modifier = modifier.height(WheelHeight), contentAlignment = Alignment.Center) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(WheelItemHeight)
                .background(SquadColorTokens.Surface2, RoundedCornerShape(12.dp)),
        )
        Row {
            Wheel(
                labels = periods,
                initialIndex = if (time.isAfternoon) 1 else 0,
                onIndexChange = { onTimeChange(time.withAfternoon(it == 1)) },
                modifier = Modifier.weight(1f),
            )
            Wheel(
                labels = hourLabels,
                initialIndex = time.hourOfPeriod - 1,
                onIndexChange = { onTimeChange(time.withHourOfPeriod(it + 1)) },
                modifier = Modifier.weight(1f),
            )
            Wheel(
                labels = minuteLabels,
                initialIndex = minutes.indexOf(time.minute),
                onIndexChange = { onTimeChange(time.withMinute(minutes[it])) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun Wheel(
    labels: ImmutableList<String>,
    initialIndex: Int,
    onIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val currentOnIndexChange by rememberUpdatedState(onIndexChange)
    val centeredIndex by remember {
        derivedStateOf {
            val itemHeight = listState.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 0
            val isPastHalf = itemHeight > 0 && listState.firstVisibleItemScrollOffset > itemHeight / 2
            (listState.firstVisibleItemIndex + if (isPastHalf) 1 else 0).coerceIn(labels.indices)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { centeredIndex }.collect { currentOnIndexChange(it) }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .height(WheelHeight)
            .nestedScroll(KeepScrollInsideWheel)
            .fadingEdges(),
        contentPadding = PaddingValues(vertical = WheelEdgePadding),
        flingBehavior = rememberSnapFlingBehavior(listState),
    ) {
        itemsIndexed(labels) { index, label ->
            val isSelected = index == centeredIndex
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WheelItemHeight)
                    .selectable(
                        selected = isSelected,
                        interactionSource = null,
                        indication = null,
                        role = Role.RadioButton,
                        onClick = { scope.launch { listState.animateScrollToItem(index) } },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = SquadBuilderTheme.typography.heading2SemiBold.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    ),
                    color = if (isSelected) SquadColorTokens.TextPrimary else SquadColorTokens.TextTertiary,
                )
            }
        }
    }
}

private object KeepScrollInsideWheel : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset = available

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = available
}

private fun Modifier.fadingEdges(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(0f to Color.Transparent, 0.4f to Color.Black, 0.6f to Color.Black, 1f to Color.Transparent),
            blendMode = BlendMode.DstIn,
        )
    }

internal fun formatMatchDate(date: LocalDate, today: LocalDate): String =
    formatWithSkeleton(date, if (date.year == today.year) "MMMdE" else "yMMMdE")

internal fun formatMatchTime(time: LocalTime): String = time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))

private fun formatWithSkeleton(date: LocalDate, skeleton: String): String {
    val locale = Locale.getDefault()
    return date.format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale))
}

@Preview(showBackground = true, backgroundColor = 0xFF111113)
@Composable
private fun MatchDateTimePickerDatePreview() {
    SquadBuilderTheme {
        MatchDateTimePicker(
            initialStep = MatchPickerStep.Date,
            initialDate = null,
            initialTime = null,
            onBack = {},
            onConfirm = { _, _ -> },
            onClear = {},
            today = LocalDate.of(2026, 12, 16),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111113)
@Composable
private fun MatchDateTimePickerTimePreview() {
    SquadBuilderTheme {
        MatchDateTimePicker(
            initialStep = MatchPickerStep.Time,
            initialDate = LocalDate.of(2026, 12, 20),
            initialTime = LocalTime.of(8, 0),
            onBack = {},
            onConfirm = { _, _ -> },
            onClear = {},
            today = LocalDate.of(2026, 12, 16),
        )
    }
}
