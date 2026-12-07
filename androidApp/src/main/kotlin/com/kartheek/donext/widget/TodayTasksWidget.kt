package com.kartheek.donext.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import com.kartheek.donext.MainActivity
import com.kartheek.donext.domain.MyDayTaskFilter
import com.kartheek.donext.model.Task
import com.kartheek.donext.repository.TaskRepository
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class TodayTasksWidget : GlanceAppWidget(), KoinComponent {

    companion object {
        const val EXTRA_TASK_ID = "EXTRA_TASK_ID"
        const val EXTRA_ROUTE = "EXTRA_ROUTE"

        val TaskIdKey = ActionParameters.Key<String>("extra_task_id")
        val RouteKey = ActionParameters.Key<String>("extra_route")

        private val SMALL_SQUARE = DpSize(100.dp, 100.dp)
        private val MEDIUM_HORIZONTAL = DpSize(220.dp, 100.dp)
        private val LARGE_SQUARE = DpSize(220.dp, 200.dp)
        
        // Key generator to store local widget checkbox states instantly
        fun getTaskCheckedKey(taskId: String) = booleanPreferencesKey("checked_$taskId")
    }

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(SMALL_SQUARE, MEDIUM_HORIZONTAL, LARGE_SQUARE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val taskRepository: TaskRepository = get()
        val allTasks = try {
            taskRepository.getAllTasks().first()
        } catch (_: Exception) {
            emptyList()
        }

        val todayDate = LocalDate.now()
        val todayIso = todayDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val todayFormatted = todayDate.format(DateTimeFormatter.ofPattern("EEE, MMM d"))

        val eligibleTasks = allTasks.filter { MyDayTaskFilter.isTaskEligibleForMyDay(it, todayIso) }

        val totalCount = eligibleTasks.size
        val completedCount = eligibleTasks.count { it.isCompleted }

        provideContent {
            GlanceTheme {
                val size = LocalSize.current
                val isSmall = size.width < 200.dp || size.height < 140.dp
                val isMedium = !isSmall && size.height < 200.dp

                WidgetContent(
                    tasks = eligibleTasks,
                    totalCount = totalCount,
                    completedCount = completedCount,
                    todayFormatted = todayFormatted,
                    todayIso = todayIso,
                    isSmall = isSmall,
                    isMedium = isMedium
                )
            }
        }
    }
}

@Composable
private fun WidgetContent(
    tasks: List<Task>,
    totalCount: Int,
    completedCount: Int,
    todayFormatted: String,
    todayIso: String,
    isSmall: Boolean,
    isMedium: Boolean
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.surface)
            .cornerRadius(16.dp)
            .padding(12.dp)
    ) {
        if (tasks.isEmpty()) {
            EmptyWidgetState()
        } else {
            Column(modifier = GlanceModifier.fillMaxSize()) {
                WidgetHeader(
                    totalCount = totalCount,
                    completedCount = completedCount,
                    todayFormatted = todayFormatted,
                    isSmall = isSmall
                )

                Spacer(modifier = GlanceModifier.height(8.dp))

                if (isSmall || isMedium) {
                    val maxItems = if (isSmall) 2 else 3
                    val displayedTasks = tasks.take(maxItems)
                    Column(modifier = GlanceModifier.fillMaxWidth()) {
                        displayedTasks.forEach { task ->
                            TaskRowItem(
                                task = task,
                                todayIso = todayIso,
                                showBadges = !isSmall
                            )
                            Spacer(modifier = GlanceModifier.height(4.dp))
                        }
                    }
                } else {
                    val maxPreviewItems = 6
                    LazyColumn(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                        items(tasks) { task ->
                            TaskRowItem(
                                task = task,
                                todayIso = todayIso,
                                showBadges = true
                            )
                            Spacer(modifier = GlanceModifier.height(6.dp))
                        }
                    }

                    if (tasks.size > maxPreviewItems) {
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .clickable(
                                    actionStartActivity<MainActivity>(
                                        actionParametersOf(TodayTasksWidget.RouteKey to "my_day")
                                    )
                                ),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "View All (${tasks.size}) →",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GlanceTheme.colors.primary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetHeader(
    totalCount: Int,
    completedCount: Int,
    todayFormatted: String,
    isSmall: Boolean
) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .clickable(
                actionStartActivity<MainActivity>(
                    actionParametersOf(TodayTasksWidget.RouteKey to "my_day")
                )
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = "Today's Tasks",
                style = TextStyle(
                    fontSize = if (isSmall) 14.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GlanceTheme.colors.onSurface
                )
            )
            if (!isSmall) {
                Text(
                    text = todayFormatted,
                    style = TextStyle(
                        fontSize = 11.sp,
                        color = GlanceTheme.colors.secondary
                    )
                )
            }
        }

        Text(
            text = if (isSmall) "$completedCount/$totalCount" else "$completedCount of $totalCount completed",
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = GlanceTheme.colors.primary
            )
        )
    }
}

@Composable
private fun TaskRowItem(
    task: Task,
    todayIso: String,
    showBadges: Boolean
) {
    val overdueText = MyDayTaskFilter.calculateOverdueText(task, todayIso)
    val isOverdue = !task.isCompleted && overdueText != null
    val priority = task.priority

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(GlanceTheme.colors.surfaceVariant)
            .cornerRadius(8.dp)
            .padding(vertical = 6.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val prefs = currentState<Preferences>()
        val localCheckedState = prefs[TodayTasksWidget.getTaskCheckedKey(task.id)]
        
        // IMPORTANT: We must explicitly handle the exact states. 
        // If localCheckedState is null, it means there is NO local override, so strictly use the DB state.
        val isActuallyChecked = if (localCheckedState != null) localCheckedState else task.isCompleted

        CheckBox(
            checked = isActuallyChecked,
            onCheckedChange = actionRunCallback<ToggleTaskActionCallback>(
                actionParametersOf(
                    ActionParameters.Key<String>("task_id_${task.id}") to task.id,
                    ToggleTaskActionCallback.TaskIdKey to task.id
                )
            ),
            modifier = GlanceModifier.padding(end = 8.dp)
        )

        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .clickable(
                    actionStartActivity<MainActivity>(
                        actionParametersOf(TodayTasksWidget.TaskIdKey to task.id)
                    )
                )
        ) {
            Text(
                text = task.title,
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.isCompleted) GlanceTheme.colors.secondary else GlanceTheme.colors.onSurface
                ),
                maxLines = 1
            )

            if (showBadges && (isOverdue || priority != null)) {
                Spacer(modifier = GlanceModifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isOverdue) {
                        Text(
                            text = overdueText,
                            style = TextStyle(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlanceTheme.colors.error
                            )
                        )
                    }

                    if (priority != null) {
                        if (isOverdue) {
                            Spacer(modifier = GlanceModifier.width(6.dp))
                        }
                        val pName = priority.name.lowercase().replaceFirstChar { it.uppercase() }
                        Text(
                            text = pName,
                            style = TextStyle(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = GlanceTheme.colors.secondary
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyWidgetState() {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .clickable(
                actionStartActivity<MainActivity>(
                    actionParametersOf(TodayTasksWidget.RouteKey to "add_task")
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Today's Tasks",
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GlanceTheme.colors.primary
            )
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        Text(
            text = "Nothing planned for today",
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GlanceTheme.colors.onSurface
            )
        )

        Spacer(modifier = GlanceModifier.height(4.dp))

        Text(
            text = "Add a Task to start planning your day.",
            style = TextStyle(
                fontSize = 11.sp,
                color = GlanceTheme.colors.secondary
            )
        )
    }
}
