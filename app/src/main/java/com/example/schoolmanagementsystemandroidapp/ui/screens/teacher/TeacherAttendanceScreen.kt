package com.example.schoolmanagementsystemandroidapp.ui.screens.teacher

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.schoolmanagementsystemandroidapp.data.model.AttendanceStatus
import com.example.schoolmanagementsystemandroidapp.ui.components.StandardTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherAttendanceScreen(
    viewModel: TeacherViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadAttendance()
    }

    Scaffold(
        topBar = {
            StandardTopBar(
                title = "Mark Attendance",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Info Card (Section & Date)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Section: Class ${state.assignedSectionName}", fontWeight = FontWeight.Bold)
                        Text("Date: ${state.selectedDate}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = { viewModel.submitAttendance() },
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D2D))
                    ) {
                        Text("Submit")
                    }
                }
            }

            if (state.successMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = state.successMessage!!,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Text("Students (${state.attendanceRecords.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            // Student Attendance List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.attendanceRecords) { rec ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(rec.studentName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Roll No: ${rec.rollNo} • Adm: ${rec.admissionNo}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            // Status Toggle Buttons (Present, Absent, Late)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusChip(
                                    label = "Present",
                                    isSelected = rec.status == AttendanceStatus.PRESENT,
                                    selectedColor = Color(0xFF4CAF50),
                                    onClick = { viewModel.updateAttendanceStatus(rec.studentId, AttendanceStatus.PRESENT) },
                                    modifier = Modifier.weight(1f)
                                )
                                StatusChip(
                                    label = "Absent",
                                    isSelected = rec.status == AttendanceStatus.ABSENT,
                                    selectedColor = Color(0xFFE53935),
                                    onClick = { viewModel.updateAttendanceStatus(rec.studentId, AttendanceStatus.ABSENT) },
                                    modifier = Modifier.weight(1f)
                                )
                                StatusChip(
                                    label = "Late",
                                    isSelected = rec.status == AttendanceStatus.LATE,
                                    selectedColor = Color(0xFFFF9800),
                                    onClick = { viewModel.updateAttendanceStatus(rec.studentId, AttendanceStatus.LATE) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) selectedColor else Color.Transparent,
            contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
        ),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (isSelected) selectedColor else MaterialTheme.colorScheme.outline
            )
        )
    ) {
        Text(label, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
    }
}
