package edu.iau.cshj.csc402.studyplanner

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun TodayRoute(viewModel: TodayViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFocusMode = rememberAirplaneModeOn()

    TodayScreen(
        uiState = uiState,
        isFocusMode = isFocusMode,
        onAddTask = { title -> viewModel.onAddTask(title) },
        onTaskCheckedChange = { task, done ->
            viewModel.onTaskCheckedChange(task, done)
        },
        onDeleteTask = { task -> viewModel.onDeleteTask(task) },
        onRemindMe = { viewModel.onRemindMe() },
        onMessageShown = { viewModel.onMessageShown() }
    )
}

@Composable
fun TodayScreen(
    uiState: TodayUiState,
    isFocusMode: Boolean,
    onAddTask: (String) -> Unit,
    onTaskCheckedChange: (StudyTask, Boolean) -> Unit,
    onDeleteTask: (StudyTask) -> Unit,
    onRemindMe: () -> Unit,
    onMessageShown: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    AskNotificationPermission()

    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Today",
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineMedium
                )
                OutlinedButton(onClick = onRemindMe) {
                    Text("Remind me")
                }
                TextButton(onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Tick a task when you finish it")
                    }
                }) { Text("Help") }
            }

            if (isFocusMode) {
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        "Focus mode — airplane mode is on",
                        Modifier.padding(12.dp)
                    )
                }
            }

            // حقل إدخال المهمة الجديدة وزر Add
            AddTransientTaskRow(onAddTask)

            // عرض المهام حسب الحالة
            when {
                uiState.isLoading -> CircularProgressIndicator()
                uiState.tasks.isEmpty() -> {
                    Text("No tasks yet. Add your first one above.")
                }
                else -> {
                    Column {
                        uiState.tasks.forEach { task ->
                            TaskRow(
                                task = task,
                                onTaskCheckedChange = onTaskCheckedChange,
                                onDeleteTask = onDeleteTask
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddTransientTaskRow(onAddTask: (String) -> Unit) {
    val taskTitle = remember { mutableStateOf("") }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = taskTitle.value,
            onValueChange = { taskTitle.value = it },
            label = { Text("New task") },
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Button(onClick = {
            onAddTask(taskTitle.value)
            taskTitle.value = ""
        }) {
            Text("Add")
        }
    }
}

@Composable
fun TaskRow(
    task: StudyTask,
    onTaskCheckedChange: (StudyTask, Boolean) -> Unit,
    onDeleteTask: (StudyTask) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.isDone,
            onCheckedChange = { isChecked -> onTaskCheckedChange(task, isChecked) }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
            )
            Text(
                text = task.course,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // أيقونة سلة المهملات للحذف
        IconButton(onClick = { onDeleteTask(task) }) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete task"
            )
        }
    }
}
