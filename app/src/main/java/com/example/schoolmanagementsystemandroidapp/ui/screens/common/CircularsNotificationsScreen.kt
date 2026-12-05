package com.example.schoolmanagementsystemandroidapp.ui.screens.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.schoolmanagementsystemandroidapp.data.model.Role
import com.example.schoolmanagementsystemandroidapp.ui.components.EmptyView
import com.example.schoolmanagementsystemandroidapp.ui.components.StandardTopBar
import com.example.schoolmanagementsystemandroidapp.ui.screens.parent.ParentStudentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CircularsNotificationsScreen(
    viewModel: ParentStudentViewModel,
    userRole: Role,
    onNavigateToCompose: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadNotifications()
    }

    Scaffold(
        topBar = {
            StandardTopBar(
                title = "Circulars & Alerts",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (userRole == Role.ADMIN || userRole == Role.TEACHER) {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToCompose,
                    icon = { Icon(Icons.Default.Add, contentDescription = "Publish Circular") },
                    text = { Text("Compose Circular") },
                    containerColor = Color(0xFF2D2D2D),
                    contentColor = Color.White
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.notifications.isEmpty()) {
                EmptyView("No circulars or alerts at this time.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.notifications) { item ->
                        Card(
                            onClick = { viewModel.markNotificationRead(item.id) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (!item.isRead) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (item.type == "ALERT") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (item.type == "ALERT") Icons.Default.Notifications else Icons.Default.Campaign,
                                        contentDescription = null,
                                        tint = if (item.type == "ALERT") MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        if (!item.isRead) {
                                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                                Text("New", modifier = Modifier.padding(horizontal = 4.dp))
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(item.body, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(item.createdAt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeCircularScreen(
    viewModel: ParentStudentViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var targetExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            StandardTopBar(
                title = "Publish Circular",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Recipient Target", fontWeight = FontWeight.Bold)

            ExposedDropdownMenuBox(
                expanded = targetExpanded,
                onExpandedChange = { targetExpanded = !targetExpanded }
            ) {
                OutlinedTextField(
                    value = when (state.circularTargetType) {
                        "ALL" -> "All Users (Whole School)"
                        "CLASS" -> "Class 5"
                        "SECTION" -> "Section 5-B"
                        else -> "All Users"
                    },
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = targetExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = targetExpanded,
                    onDismissRequest = { targetExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All Users (Whole School)") },
                        onClick = {
                            viewModel.updateCircularForm(state.circularTitle, state.circularBody, "ALL", null)
                            targetExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Class 5") },
                        onClick = {
                            viewModel.updateCircularForm(state.circularTitle, state.circularBody, "CLASS", 1)
                            targetExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Section 5-B") },
                        onClick = {
                            viewModel.updateCircularForm(state.circularTitle, state.circularBody, "SECTION", 2)
                            targetExpanded = false
                        }
                    )
                }
            }

            OutlinedTextField(
                value = state.circularTitle,
                onValueChange = { viewModel.updateCircularForm(it, state.circularBody, state.circularTargetType, state.circularTargetId) },
                label = { Text("Circular Title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = state.circularBody,
                onValueChange = { viewModel.updateCircularForm(state.circularTitle, it, state.circularTargetType, state.circularTargetId) },
                label = { Text("Circular Message Body *") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (state.successMessage != null) {
                Text(state.successMessage!!, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            if (state.errorMessage != null) {
                Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    viewModel.sendCircular()
                },
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D2D))
            ) {
                Text("Publish & Broadcast", fontWeight = FontWeight.Bold)
            }
        }
    }
}
