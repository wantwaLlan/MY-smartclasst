package com.example.smartclasst

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartclasst.ui.theme.SMARTCLASSTTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter

fun hasEnded(endTime: String): Boolean {
    if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.O) {
        return false
    }
    return try {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        val end = LocalTime.parse(endTime, formatter)
        LocalTime.now().isAfter(end)
    } catch (_: Exception) {
        false
    }
}

enum class Screen {
    HOME, ADD_CLASS, WEEKLY, SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createNotificationChannel(this)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val launcher = registerForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) { }
            launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            SMARTCLASSTTheme {
                SmartClassApp()
            }
        }
    }
}

@Composable
fun SmartClassApp(
    viewModel: ClassViewModel? = if (LocalInspectionMode.current) null else androidx.lifecycle.viewmodel.compose.viewModel()
) {
    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    when (currentScreen) {
        Screen.HOME -> SmartClassHomeScreen(
            viewModel = viewModel,
            onAddClass = { currentScreen = Screen.ADD_CLASS },
            onOpenWeekly = { currentScreen = Screen.WEEKLY },
            onOpenSettings = { currentScreen = Screen.SETTINGS }
        )
        Screen.ADD_CLASS -> {
            AddClassScreen(
                viewModel = viewModel,
                onBack = { currentScreen = Screen.HOME }
            )
        }
        Screen.WEEKLY -> WeeklyViewScreen(
            onBack = { currentScreen = Screen.HOME }
        )
        Screen.SETTINGS -> SettingsScreen(
            onBack = { currentScreen = Screen.HOME }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartClassHomeScreen(
    viewModel: ClassViewModel? = null,
    onAddClass: () -> Unit,
    onOpenWeekly: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current

    val fullSchedule = listOf(
        ClassEntry("COM411", "Mobile Application Development", "Chikowi 1", "08:30", "9:30", "Today"),
        ClassEntry("COM412", "Project Management", "Mwambo 2", "10:30", "12:30", "Today"),
        ClassEntry("EDF 412", "Special Needs", "Lecture One", "14:30", "15:30", "Today"),
        ClassEntry("COM411", "Mobile Application Development", "Chikowi 1", "09:30", "10:30", "Tomorrow"),
        ClassEntry("COM412", "Project Management", "Mwambo 2", "12:30", "13:30", "Tomorrow"),
        ClassEntry("EDF 412", "Special Needs", "Lecture One", "14:30", "15:30", "Tomorrow")
    )
    val savedClasses by viewModel?.allClasses?.collectAsState(initial = emptyList())
        ?: remember { mutableStateOf(emptyList()) }

    val combinedClasses = fullSchedule + savedClasses

    val todayClasses = combinedClasses.filter { entry ->
        entry.day.equals("Today", ignoreCase = true) || entry.day.equals("Monday", ignoreCase = true)
    }
    val tomorrowClasses = combinedClasses.filter { entry ->
        !entry.day.equals("Today", ignoreCase = true) && !entry.day.equals("Monday", ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SmartClassT") },
                navigationIcon = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClass,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Class") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
        ) {
            item {
                Text(
                    text = "SmartClassT",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Monday, 6 October 2025",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            todayClasses.firstOrNull()?.let { nextClass ->
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    NextClassBanner(nextClass = nextClass, minutesUntil = 15)
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        NotificationHelper.showClassReminder(
                            context = context,
                            courseCode = "COM411",
                            courseName = "Mobile Application Development",
                            venue = "Chikowi 1",
                            time = "08:00"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🔔  Test Reminder Notification")
                }
            }

            item {
                OutlinedButton(
                    onClick = onOpenWeekly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Weekly Schedule")
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                Text("Today's Classes", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (todayClasses.isEmpty()) {
                item {
                    Text(
                        text = "No more classes today. Enjoy your evening! 🎉",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(todayClasses) { entry -> ClassCard(entry) }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }

            item {
                Text("Tomorrow's Classes", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(tomorrowClasses) { entry -> ClassCard(entry) }
        }
    }
}

@Composable
fun NextClassBanner(nextClass: ClassEntry, minutesUntil: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Reminder",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Next class in $minutesUntil minutes",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${nextClass.courseCode} - ${nextClass.venue} at ${nextClass.startTime}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun ClassCard(entry: ClassEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.width(70.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = entry.startTime,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = entry.endTime,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.courseCode,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = entry.courseName,
                    fontSize = 13.sp
                )
                Text(
                    text = "📍 ${entry.venue}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SmartClassHomePreview() {
    SMARTCLASSTTheme {
        SmartClassApp()
    }
}