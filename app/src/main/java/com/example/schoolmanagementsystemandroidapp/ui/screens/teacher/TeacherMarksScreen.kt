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
import com.example.schoolmanagementsystemandroidapp.data.model.ReportCard
import com.example.schoolmanagementsystemandroidapp.ui.components.StandardTopBar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherMarksScreen(
    viewModel: TeacherViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var examExpanded by remember { mutableStateOf(false) }
    var subjectExpanded by remember { mutableStateOf(false) }

    val selectedExam = state.exams.find { it.id == state.selectedExamId }
    val selectedSubject = state.subjects.find { it.id == state.selectedSubjectId }

    LaunchedEffect(Unit) {
        viewModel.loadMarks()
    }

    Scaffold(
        topBar = {
            StandardTopBar(
                title = "Marks & Grades Entry",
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
            // Select Exam & Subject Dropdowns Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = examExpanded,
                    onExpandedChange = { examExpanded = !examExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedExam?.name ?: "Exam *",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = examExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = examExpanded,
                        onDismissRequest = { examExpanded = false }
                    ) {
                        state.exams.forEach { ex ->
                            DropdownMenuItem(
                                text = { Text(ex.name) },
                                onClick = {
                                    viewModel.onExamChanged(ex.id)
                                    examExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = subjectExpanded,
                    onExpandedChange = { subjectExpanded = !subjectExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedSubject?.name ?: "Subject *",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = subjectExpanded,
                        onDismissRequest = { subjectExpanded = false }
                    ) {
                        state.subjects.forEach { sub ->
                            DropdownMenuItem(
                                text = { Text(sub.name) },
                                onClick = {
                                    viewModel.onSubjectChanged(sub.id)
                                    subjectExpanded = false
                                }
                            )
                        }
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Scores (Section ${state.assignedSectionName})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Button(
                    onClick = { viewModel.saveMarks() },
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D2D))
                ) {
                    Text("Save Marks", fontWeight = FontWeight.Bold)
                }
            }

            // Student Scores Table/List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.markRecords) { mark ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mark.studentName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Roll No: ${mark.enrollmentId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedTextField(
                                value = if (mark.score > 0) mark.score.toInt().toString() else "",
                                onValueChange = { viewModel.updateStudentScore(mark.studentId, it) },
                                label = { Text("Score") },
                                singleLine = true,
                                modifier = Modifier.width(90.dp),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherReportCardScreen(
    viewModel: TeacherViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var selectedStudentId by remember { mutableStateOf(state.attendanceRecords.firstOrNull()?.studentId ?: 1) }

    LaunchedEffect(selectedStudentId) {
        viewModel.loadReportCardForStudent(selectedStudentId)
    }

    Scaffold(
        topBar = {
            StandardTopBar(
                title = "Student Report Cards & Marks",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Select Student to View Results", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            // Select Student row/chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val studentsList = state.attendanceRecords.ifEmpty {
                    listOf(com.example.schoolmanagementsystemandroidapp.data.model.AttendanceRecord(1, 101, 1, "Aisha Sharma", "ADM2025001", 101, "2025-11-04"))
                }

                studentsList.forEach { st ->
                    FilterChip(
                        selected = selectedStudentId == st.studentId,
                        onClick = { selectedStudentId = st.studentId },
                        label = { Text(st.studentName) }
                    )
                }
            }

            if (state.reportCard != null) {
                ReportCardView(reportCard = state.reportCard!!)
            }
        }
    }
}

@Composable
fun ReportCardView(reportCard: ReportCard, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(reportCard.studentName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Class ${reportCard.sectionName} • Roll No: ${reportCard.rollNo}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Grade: ${reportCard.grade}",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            HorizontalDivider()

            Text("Exam: ${reportCard.examName}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

            Text("Individual Subject Markings:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)

            // Individual Subject Marks List
            reportCard.marks.forEach { mark ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(mark.subjectName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text("${mark.score.toInt()} / 100", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (mark.score / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            HorizontalDivider()

            // Overall Result Summary
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Overall Result Summary", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Score:", fontWeight = FontWeight.Medium)
                        Text("${reportCard.totalScore.toInt()} / ${reportCard.maxScore.toInt()}", fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Overall Percentage:", fontWeight = FontWeight.Medium)
                        Text("${String.format(Locale.getDefault(), "%.1f", reportCard.percentage)}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Final Grade:", fontWeight = FontWeight.Medium)
                        Text(reportCard.grade, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
