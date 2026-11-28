package edu.iau.cshj.csc402.lab04attendance


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.iau.cshj.csc402.lab04attendance.ui.theme.Lab04AttendanceTheme

// Task 2.4: UI State
data class AttendanceUiState(
    val sessionTitle: String = "",
    val checkedInCount: Int = 0,
    val isCheckedIn: Boolean = false
)

// Task 3.1: Stateless Screen
@Composable
fun AttendanceScreen(
    uiState: AttendanceUiState,
    onCheckIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(uiState.sessionTitle)
        Text("Checked in: ${uiState.checkedInCount}")
        Button(
            onClick = onCheckIn,
            enabled = !uiState.isCheckedIn
        ) {
            Text("Check in")
        }
    }
}

// Task 4.1: Stateful Route
@Composable
fun AttendanceRoute() {
    var uiState by remember {
        mutableStateOf(AttendanceUiState("CSC 402 - Week 4", 12))
    }

    AttendanceScreen(
        uiState = uiState,
        onCheckIn = {
            uiState = uiState.copy(
                checkedInCount = uiState.checkedInCount + 1,
                isCheckedIn = true
            )
        }
    )
}

// Task 3.2: Preview 1
@Preview(showBackground = true, name = "Not checked in yet")
@Composable
private fun AttendanceScreenPreview() {
    Lab04AttendanceTheme {
        AttendanceScreen(
            uiState = AttendanceUiState("CSC 402 - Week 4", 12, false),
            onCheckIn = {}
        )
    }
}

// Task 3.4: Preview 2
@Preview(showBackground = true, name = "Already checked in")
@Composable
private fun AttendanceScreenCheckedInPreview() {
    Lab04AttendanceTheme {
        AttendanceScreen(
            uiState = AttendanceUiState("CSC 402 - Week 4", 13, true),
            onCheckIn = {}
        )
    }
}
