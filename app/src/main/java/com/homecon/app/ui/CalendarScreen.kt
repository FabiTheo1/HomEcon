package com.homecon.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.homecon.app.R
import com.homecon.app.model.TaskPriority
import com.homecon.app.viewmodel.CalendarDaySummary
import com.homecon.app.viewmodel.CalendarTaskUiState
import com.homecon.app.viewmodel.CalendarTaskViewModel

private val WeekdayHeaders = listOf("L", "M", "X", "J", "V", "S", "D")

@Composable
fun CalendarRoute(
    viewModel: CalendarTaskViewModel,
    isExpandedScreen: Boolean,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarScreen(
        uiState = uiState,
        isExpandedScreen = isExpandedScreen,
        onSelectDay = viewModel::selectDay,
        onPreviousMonth = viewModel::previousMonth,
        onNextMonth = viewModel::nextMonth,
        onAddTask = viewModel::addTask,
        onToggleCompleted = viewModel::toggleTaskCompleted,
        onDeleteTask = viewModel::deleteTask,
        onClearError = viewModel::clearError,
        modifier = modifier,
    )
}

@Composable
fun CalendarScreen(
    uiState: CalendarTaskUiState,
    isExpandedScreen: Boolean,
    onSelectDay: (Long?) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddTask: (String, String, TaskPriority, Int, Int, Boolean) -> Unit,
    onToggleCompleted: (String, Boolean) -> Unit,
    onDeleteTask: (String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AdaptiveMasterDetailPane(
        isExpandedScreen = isExpandedScreen,
        hasSelection = uiState.selectedDayStartMillis != null,
        masterPane = { paneModifier ->
            MonthOverviewPane(
                uiState = uiState,
                onSelectDay = { onSelectDay(it) },
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                modifier = paneModifier,
            )
        },
        detailPane = { paneModifier ->
            DayAgendaDetailPane(
                uiState = uiState,
                showBackButton = !isExpandedScreen,
                onBack = { onSelectDay(null) },
                onAddTask = onAddTask,
                onToggleCompleted = onToggleCompleted,
                onDeleteTask = onDeleteTask,
                onClearError = onClearError,
                modifier = paneModifier,
            )
        },
        emptyDetailPane = { paneModifier ->
            Box(
                modifier = paneModifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.calendar_empty_detail),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun MonthOverviewPane(
    uiState: CalendarTaskUiState,
    onSelectDay: (Long) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.calendar_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            SyncStatusBadge(status = uiState.syncBadgeStatus)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onPreviousMonth,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.calendar_prev_month),
                )
            }
            Text(text = uiState.monthLabel, style = MaterialTheme.typography.titleLarge)
            IconButton(
                onClick = onNextMonth,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.calendar_next_month),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            WeekdayHeaders.forEach { dayName ->
                Text(
                    text = dayName,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        val cells: List<CalendarDaySummary?> = List(uiState.firstDayOffset) { null } + uiState.daysInMonth
        cells.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (index in 0 until 7) {
                    val day = week.getOrNull(index)
                    if (day == null) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val isSelected = day.dayEpochStartMillis == uiState.selectedDayStartMillis
                        Surface(
                            onClick = { onSelectDay(day.dayEpochStartMillis) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                day.hasHighPriority -> MaterialTheme.colorScheme.errorContainer
                                day.taskCount > 0 -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = day.dayNumber.toString(), style = MaterialTheme.typography.labelLarge)
                                    if (day.taskCount > 0) {
                                        Text(
                                            text = "${day.taskCount}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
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
}

@Composable
private fun DayAgendaDetailPane(
    uiState: CalendarTaskUiState,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onAddTask: (String, String, TaskPriority, Int, Int, Boolean) -> Unit,
    onToggleCompleted: (String, Boolean) -> Unit,
    onDeleteTask: (String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var priority by rememberSaveable { mutableStateOf(TaskPriority.MEDIUM) }
    var hourText by rememberSaveable { mutableStateOf("09") }
    var minuteText by rememberSaveable { mutableStateOf("00") }
    var enableReminder by rememberSaveable { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                        )
                    }
                }
                Text(
                    text = uiState.selectedDayLabel.ifBlank {
                        stringResource(R.string.calendar_day_agenda_fallback)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
        }
        if (!uiState.errorMessage.isNullOrBlank()) {
            item { ErrorBannerCard(message = uiState.errorMessage, onDismiss = onClearError) }
        }
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.calendar_new_task_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(stringResource(R.string.calendar_task_title_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(stringResource(R.string.calendar_task_notes_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hourText,
                            onValueChange = { if (it.length <= 2) hourText = it },
                            label = { Text(stringResource(R.string.calendar_hour_label)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = minuteText,
                            onValueChange = { if (it.length <= 2) minuteText = it },
                            label = { Text(stringResource(R.string.calendar_minute_label)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TaskPriority.entries.forEach { itemPriority ->
                            val priorityLabel = when (itemPriority) {
                                TaskPriority.LOW -> stringResource(R.string.calendar_priority_low)
                                TaskPriority.MEDIUM -> stringResource(R.string.calendar_priority_medium)
                                TaskPriority.HIGH -> stringResource(R.string.calendar_priority_high)
                            }
                            FilterChip(
                                selected = priority == itemPriority,
                                onClick = { priority = itemPriority },
                                label = { Text(priorityLabel) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.calendar_reminder_label),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Switch(checked = enableReminder, onCheckedChange = { enableReminder = it })
                    }
                    Button(
                        onClick = {
                            val hour = hourText.toIntOrNull() ?: 9
                            val minute = minuteText.toIntOrNull() ?: 0
                            onAddTask(
                                title,
                                description,
                                priority,
                                hour,
                                minute,
                                enableReminder,
                            )
                            if (title.isNotBlank()) {
                                title = ""
                                description = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(stringResource(R.string.calendar_add_task_button))
                    }
                }
            }
        }
        items(uiState.selectedDayTasks, key = { it.id }) { task ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = task.isCompleted,
                        onCheckedChange = { checked -> onToggleCompleted(task.id, checked) },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            textDecoration = if (task.isCompleted) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            },
                        )
                        if (task.description.isNotBlank()) {
                            Text(
                                text = task.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(
                        onClick = { onDeleteTask(task.id) },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.calendar_delete_task),
                        )
                    }
                }
            }
        }
    }
}
