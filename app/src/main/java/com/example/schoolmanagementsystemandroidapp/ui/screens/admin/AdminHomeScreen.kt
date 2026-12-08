package com.example.schoolmanagementsystemandroidapp.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.schoolmanagementsystemandroidapp.ui.components.ActionGridCard
import com.example.schoolmanagementsystemandroidapp.ui.components.StatCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    viewModel: AdminViewModel,
    onNavigateToRegister: () -> Unit,
    onNavigateToEnrollment: () -> Unit,
    onNavigateToDirectory: () -> Unit,
    onNavigateToTeacherDirectory: () -> Unit = onNavigateToDirectory,
    onNavigateToCirculars: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadDashboardStats()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Dashboard Stats Cards (Matching Wireframe 2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Students",
                    value = if (state.stats.totalStudents > 0) String.format("%,d", state.stats.totalStudents) else "1,240",
                    icon = Icons.Default.People,
                    onClick = onNavigateToDirectory,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Teachers",
                    value = if (state.stats.totalTeachers > 0) "${state.stats.totalTeachers}" else "68",
                    icon = Icons.Default.Person,
                    onClick = onNavigateToTeacherDirectory,
                    modifier = Modifier.weight(1f)
                )
            }

            StatCard(
                title = "Present today",
                value = "${state.stats.presentTodayPercentage.toInt()}%",
                icon = Icons.Default.CheckCircle,
                onClick = onNavigateToDirectory,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Quick Actions & Tools",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // 2x2 Grid for Admin Actions
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionGridCard(
                        title = "Register User",
                        icon = Icons.Default.PersonAdd,
                        onClick = onNavigateToRegister,
                        modifier = Modifier.weight(1f)
                    )
                    ActionGridCard(
                        title = "Enroll Student",
                        icon = Icons.Default.HowToReg,
                        onClick = onNavigateToEnrollment,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionGridCard(
                        title = "Student Directory",
                        icon = Icons.Default.Folder,
                        onClick = onNavigateToDirectory,
                        modifier = Modifier.weight(1f)
                    )
                    ActionGridCard(
                        title = "Circulars & Alerts",
                        icon = Icons.Default.Campaign,
                        onClick = onNavigateToCirculars,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
