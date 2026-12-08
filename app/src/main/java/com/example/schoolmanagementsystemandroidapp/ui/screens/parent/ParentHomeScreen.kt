package com.example.schoolmanagementsystemandroidapp.ui.screens.parent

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
import com.example.schoolmanagementsystemandroidapp.data.model.AttendanceStatus
import com.example.schoolmanagementsystemandroidapp.ui.components.ActionGridCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentHomeScreen(
    viewModel: ParentStudentViewModel,
    onNavigateToAttendance: () -> Unit,
    onNavigateToEDiary: () -> Unit,
    onNavigateToReportCard: () -> Unit,
    onNavigateToCirculars: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var childDropdownExpanded by remember { mutableStateOf(false) }

    val activeChild = state.activeStudent ?: state.children.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Hi, ${state.userName.split(" ").firstOrNull() ?: "parent"}",
                        fontWeight = FontWeight.Bold
                    )
                },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(2.dp))

            // Child Selector Dropdown Chip
            if (activeChild != null) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { childDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ChildCare, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${activeChild.name}, class ${activeChild.sectionName ?: "5-B"}",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Switch Child")
                        }
                    }

                    DropdownMenu(
                        expanded = childDropdownExpanded,
                        onDismissRequest = { childDropdownExpanded = false }
                    ) {
                        state.children.forEachIndexed { idx, child ->
                            DropdownMenuItem(
                                text = { Text("${child.name} (${child.sectionName ?: "Class 5-B"})") },
                                onClick = {
                                    viewModel.selectChild(idx)
                                    childDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Today's Attendance Status Card for Active Child (Marked by Class Teacher)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Today's Attendance (Class Teacher)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = activeChild.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        val (statusText, statusBgColor, statusTextColor) = when (state.todayAttendanceStatus) {
                            AttendanceStatus.PRESENT -> Triple("PRESENT TODAY", Color(0xFF4CAF50), Color.White)
                            AttendanceStatus.ABSENT -> Triple("ABSENT TODAY", Color(0xFFE53935), Color.White)
                            AttendanceStatus.LATE -> Triple("LATE TODAY", Color(0xFFFF9800), Color.White)
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = statusBgColor
                        ) {
                            Text(
                                text = statusText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = statusTextColor
                            )
                        }
                    }
                }
            }

            // Grid Action Cards (Attendance, E-diary, Unified Report Card, Circulars)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionGridCard(
                        title = "Attendance",
                        icon = Icons.Default.CheckCircle,
                        onClick = onNavigateToAttendance,
                        modifier = Modifier.weight(1f)
                    )
                    ActionGridCard(
                        title = "E-diary",
                        icon = Icons.Default.Book,
                        onClick = onNavigateToEDiary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionGridCard(
                        title = "Report Card & Marks",
                        icon = Icons.Default.Grade,
                        onClick = onNavigateToReportCard,
                        modifier = Modifier.weight(1f)
                    )
                    ActionGridCard(
                        title = "Circulars & Alerts",
                        icon = Icons.Default.Campaign,
                        onClick = onNavigateToCirculars,
                        badgeCount = state.unreadCount,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
