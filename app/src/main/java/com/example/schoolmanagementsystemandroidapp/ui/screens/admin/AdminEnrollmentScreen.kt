package com.example.schoolmanagementsystemandroidapp.ui.screens.admin

import androidx.compose.foundation.clickable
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
import com.example.schoolmanagementsystemandroidapp.ui.components.StandardTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEnrollmentScreen(
    viewModel: AdminViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: Single, 1: Bulk

    Scaffold(
        topBar = {
            StandardTopBar(
                title = "Student Enrollment",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Single Enrollment") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Bulk Enrollment") }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (state.successMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = state.successMessage!!,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(16.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                if (state.errorMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = state.errorMessage!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                when (selectedTab) {
                    0 -> SingleEnrollmentView(state, viewModel)
                    1 -> BulkEnrollmentView(state, viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SingleEnrollmentView(state: AdminUiState, viewModel: AdminViewModel) {
    var studentExpanded by remember { mutableStateOf(false) }
    var sectionExpanded by remember { mutableStateOf(false) }

    val selectedStudent = state.directoryStudents.find { it.id == state.enrollStudentId }
    val selectedSection = state.sections.find { it.id == state.enrollSectionId }

    Text("Single Student Enrollment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    // Pick Student Dropdown
    ExposedDropdownMenuBox(
        expanded = studentExpanded,
        onExpandedChange = { studentExpanded = !studentExpanded }
    ) {
        OutlinedTextField(
            value = selectedStudent?.let { "${it.name} (${it.admissionNo})" } ?: "Select Student *",
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = studentExpanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(
            expanded = studentExpanded,
            onDismissRequest = { studentExpanded = false }
        ) {
            state.directoryStudents.forEach { st ->
                DropdownMenuItem(
                    text = { Text("${st.name} (${st.admissionNo})") },
                    onClick = {
                        viewModel.updateSingleEnrollForm(st.id, state.enrollSectionId, state.enrollRollNo)
                        studentExpanded = false
                    }
                )
            }
        }
    }

    // Pick Section Dropdown
    ExposedDropdownMenuBox(
        expanded = sectionExpanded,
        onExpandedChange = { sectionExpanded = !sectionExpanded }
    ) {
        OutlinedTextField(
            value = selectedSection?.fullDisplayName ?: "Select Section *",
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sectionExpanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(
            expanded = sectionExpanded,
            onDismissRequest = { sectionExpanded = false }
        ) {
            state.sections.forEach { sec ->
                DropdownMenuItem(
                    text = { Text(sec.fullDisplayName) },
                    onClick = {
                        viewModel.updateSingleEnrollForm(state.enrollStudentId, sec.id, state.enrollRollNo)
                        sectionExpanded = false
                    }
                )
            }
        }
    }

    // Roll Number Input
    OutlinedTextField(
        value = state.enrollRollNo,
        onValueChange = { viewModel.updateSingleEnrollForm(state.enrollStudentId, state.enrollSectionId, it) },
        label = { Text("Roll Number (e.g. 101) *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    Spacer(modifier = Modifier.height(16.dp))

    Button(
        onClick = { viewModel.submitSingleEnrollment() },
        enabled = !state.isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D2D))
    ) {
        Text("Enroll Student", fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BulkEnrollmentView(state: AdminUiState, viewModel: AdminViewModel) {
    var classExpanded by remember { mutableStateOf(false) }
    var sectionExpanded by remember { mutableStateOf(false) }

    val selectedClass = state.classes.find { it.id == state.bulkClassId }
    val selectedSection = state.sections.find { it.id == state.bulkSectionId }

    Text("Bulk Student Enrollment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Select Class
        ExposedDropdownMenuBox(
            expanded = classExpanded,
            onExpandedChange = { classExpanded = !classExpanded },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = selectedClass?.name ?: "Class *",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(
                expanded = classExpanded,
                onDismissRequest = { classExpanded = false }
            ) {
                state.classes.forEach { cls ->
                    DropdownMenuItem(
                        text = { Text(cls.name) },
                        onClick = {
                            viewModel.onBulkClassSelected(cls.id)
                            classExpanded = false
                        }
                    )
                }
            }
        }

        // Select Section
        ExposedDropdownMenuBox(
            expanded = sectionExpanded,
            onExpandedChange = { sectionExpanded = !sectionExpanded },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = selectedSection?.fullDisplayName ?: "Section *",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sectionExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(
                expanded = sectionExpanded,
                onDismissRequest = { sectionExpanded = false }
            ) {
                state.sections.filter { state.bulkClassId == null || it.classId == state.bulkClassId }.forEach { sec ->
                    DropdownMenuItem(
                        text = { Text(sec.fullDisplayName) },
                        onClick = {
                            viewModel.onBulkSectionSelected(sec.id)
                            sectionExpanded = false
                        }
                    )
                }
            }
        }
    }

    if (state.bulkSectionId != null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Unenrolled Students (${state.unenrolledStudents.size})",
                fontWeight = FontWeight.Bold
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { viewModel.toggleSelectAllBulkStudents() }
            ) {
                Checkbox(
                    checked = state.unenrolledStudents.isNotEmpty() && state.selectedBulkStudentIds.size == state.unenrolledStudents.size,
                    onCheckedChange = { viewModel.toggleSelectAllBulkStudents() }
                )
                Text("Select All", fontSize = 14.sp)
            }
        }

        LazyColumn(
            modifier = Modifier
                .heightIn(max = 320.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.unenrolledStudents) { st ->
                val isSelected = state.selectedBulkStudentIds.contains(st.id)
                Card(
                    onClick = { viewModel.toggleBulkStudentSelection(st.id) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { viewModel.toggleBulkStudentSelection(st.id) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(st.name, fontWeight = FontWeight.Bold)
                            Text("Admission: ${st.admissionNo}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.submitBulkEnrollment() },
            enabled = !state.isLoading && state.selectedBulkStudentIds.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D2D))
        ) {
            Text("Enroll Selected (${state.selectedBulkStudentIds.size})", fontWeight = FontWeight.Bold)
        }
    }
}
