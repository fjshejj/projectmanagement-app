package com.example.myapplication.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.AppCard
import com.example.myapplication.ui.components.CircularProgressIndicator
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.ProjectViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: ProjectViewModel) {
    val projects by viewModel.projects.collectAsState()
    val tasks by viewModel.tasks.collectAsState() // This would normally be all tasks across all projects

    val totalTasks = tasks.size
    val completedTasksCount = tasks.count { it.isCompleted }
    val progress = if (totalTasks > 0) completedTasksCount.toFloat() / totalTasks else 0f

    LaunchedEffect(Unit) {
        viewModel.fetchProjects()
        // Note: In a real app, you'd have a way to fetch all tasks for the user
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        },
        containerColor = BackgroundColor
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Text(
                    "Overview",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            item {
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            progress = progress,
                            color = BlueChart,
                            size = 120.dp
                        )
                        Spacer(modifier = Modifier.width(24.dp))
                        Column {
                            StatRow("Total Tasks", totalTasks.toString(), DarkBlueChart)
                            Spacer(modifier = Modifier.height(12.dp))
                            StatRow("Completed", completedTasksCount.toString(), BlueChart)
                            Spacer(modifier = Modifier.height(12.dp))
                            StatRow("Progress", "${(progress * 100).toInt()}%", OrangeChart)
                        }
                    }
                }
            }

            item {
                Text(
                    "Your Projects",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            items(projects.take(3)) { project ->
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(project.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(project.description, color = TextSecondary, fontSize = 13.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun StatRow(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, androidx.compose.foundation.shape.CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, fontSize = 14.sp, color = TextSecondary, modifier = Modifier.weight(1f))
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    }
}
