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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.schoolmanagementsystemandroidapp.ui.components.ActionGridCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentHomeScreen(
    viewModel: ParentStudentViewModel,
    onNavigateToAttendance: () -> Unit,
    onNavigateToEDiary: () -> Unit,
    onNavigateToMarks: () -> Unit,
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

            // Child Selector Dropdown Chip (Matching Wireframe 4)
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
            }

            // 4 Grid Action Cards (Attendance, E-diary, Marks, Report card, Circulars)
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
                        title = "Marks",
                        icon = Icons.Default.FormatListNumbered,
                        onClick = onNavigateToMarks,
                        modifier = Modifier.weight(1f)
                    )
                    ActionGridCard(
                        title = "Report card",
                        icon = Icons.Default.Grade,
                        onClick = onNavigateToReportCard,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionGridCard(
                        title = "Circulars & Alerts",
                        icon = Icons.Default.Campaign,
                        onClick = onNavigateToCirculars,
                        badgeCount = state.unreadCount,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
