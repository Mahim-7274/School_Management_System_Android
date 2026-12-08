package com.example.schoolmanagementsystemandroidapp.ui.screens.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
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
fun AdminRegistrationScreen(
    viewModel: AdminViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: Parent, 1: Teacher

    LaunchedEffect(Unit) {
        viewModel.loadDirectory()
        viewModel.loadReferenceData()
    }

    Scaffold(
        topBar = {
            StandardTopBar(
                title = "User Registration",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Register Parent", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Register Teacher", fontWeight = FontWeight.Bold) }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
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

                if (selectedTab == 0) {
                    ParentRegistrationForm(state, viewModel)
                } else {
                    TeacherRegistrationForm(state, viewModel)
                }
            }
        }
    }
}

@Composable
private fun ParentRegistrationForm(state: AdminUiState, viewModel: AdminViewModel) {
    var studentSearchQuery by remember { mutableStateOf("") }

    Text("Parent Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    OutlinedTextField(
        value = state.regParentName,
        onValueChange = { viewModel.updateRegParentForm(it, state.regParentPhone, state.regParentEmail, state.regParentPassword, state.regParentStudentIds, state.regParentRelation) },
        label = { Text("Parent Full Name *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regParentPhone,
        onValueChange = { viewModel.updateRegParentForm(state.regParentName, it, state.regParentEmail, state.regParentPassword, state.regParentStudentIds, state.regParentRelation) },
        label = { Text("Phone Number *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regParentEmail,
        onValueChange = { viewModel.updateRegParentForm(state.regParentName, state.regParentPhone, it, state.regParentPassword, state.regParentStudentIds, state.regParentRelation) },
        label = { Text("Email Address *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regParentPassword,
        onValueChange = { viewModel.updateRegParentForm(state.regParentName, state.regParentPhone, state.regParentEmail, it, state.regParentStudentIds, state.regParentRelation) },
        label = { Text("Starting Password *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regParentRelation,
        onValueChange = { viewModel.updateRegParentForm(state.regParentName, state.regParentPhone, state.regParentEmail, state.regParentPassword, state.regParentStudentIds, it) },
        label = { Text("Relation (Father / Mother / Guardian)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    HorizontalDivider()

    // Student Selection Search Section
    Text("Link Student(s) from Directory", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    OutlinedTextField(
        value = studentSearchQuery,
        onValueChange = { studentSearchQuery = it },
        placeholder = { Text("Search student by name or admission no...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    val filteredStudents = if (studentSearchQuery.isBlank()) {
        state.directoryStudents
    } else {
        val q = studentSearchQuery.trim().lowercase()
        state.directoryStudents.filter {
            it.name.lowercase().contains(q) || it.admissionNo.lowercase().contains(q)
        }
    }

    // Display Selected Students Chips
    if (state.regParentStudentIds.isNotEmpty()) {
        val selectedStudents = state.directoryStudents.filter { state.regParentStudentIds.contains(it.id) }
        Text("Selected Student(s) (${selectedStudents.size}):", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            selectedStudents.forEach { st ->
                FilterChip(
                    selected = true,
                    onClick = { viewModel.toggleRegParentStudentSelection(st.id) },
                    label = { Text("${st.name} (${st.admissionNo})") },
                    leadingIcon = { Icon(Icons.Default.Check, contentDescription = null) }
                )
            }
        }
    }

    // Student Directory List
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filteredStudents.isEmpty()) {
                Text("No matching students found.", modifier = Modifier.padding(12.dp))
            } else {
                filteredStudents.forEach { st ->
                    val isSelected = state.regParentStudentIds.contains(st.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleRegParentStudentSelection(st.id) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { viewModel.toggleRegParentStudentSelection(st.id) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(st.name, fontWeight = FontWeight.Bold)
                            Text("Admission No: ${st.admissionNo} • Section: ${st.sectionName ?: "Unenrolled"}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Button(
        onClick = { viewModel.registerParent() },
        enabled = !state.isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D2D))
    ) {
        Text("Create Parent Account", fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeacherRegistrationForm(state: AdminUiState, viewModel: AdminViewModel) {
    var sectionExpanded by remember { mutableStateOf(false) }
    var subjectExpanded by remember { mutableStateOf(false) }

    val selectedSection = state.sections.find { it.id == state.regTeacherSectionId }
    val selectedSubject = state.subjects.find { it.id == state.regTeacherSubjectId }

    Text("Teacher Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    OutlinedTextField(
        value = state.regTeacherName,
        onValueChange = { viewModel.updateRegTeacherForm(it, state.regTeacherPhone, state.regTeacherEmail, state.regTeacherPassword, state.regTeacherSectionId, state.regTeacherSubjectId) },
        label = { Text("Teacher Full Name *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regTeacherPhone,
        onValueChange = { viewModel.updateRegTeacherForm(state.regTeacherName, it, state.regTeacherEmail, state.regTeacherPassword, state.regTeacherSectionId, state.regTeacherSubjectId) },
        label = { Text("Phone Number *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regTeacherEmail,
        onValueChange = { viewModel.updateRegTeacherForm(state.regTeacherName, state.regTeacherPhone, it, state.regTeacherPassword, state.regTeacherSectionId, state.regTeacherSubjectId) },
        label = { Text("Email Address *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regTeacherPassword,
        onValueChange = { viewModel.updateRegTeacherForm(state.regTeacherName, state.regTeacherPhone, state.regTeacherEmail, it, state.regTeacherSectionId, state.regTeacherSubjectId) },
        label = { Text("Starting Password *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    // Allocated Subject Dropdown (Mathematics, Science, English)
    ExposedDropdownMenuBox(
        expanded = subjectExpanded,
        onExpandedChange = { subjectExpanded = !subjectExpanded }
    ) {
        OutlinedTextField(
            value = selectedSubject?.name ?: "Allocated Subject * (Math, Science, English)",
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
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
                        viewModel.updateRegTeacherForm(state.regTeacherName, state.regTeacherPhone, state.regTeacherEmail, state.regTeacherPassword, state.regTeacherSectionId, sub.id)
                        subjectExpanded = false
                    }
                )
            }
        }
    }

    // Class Teacher Of Section Dropdown
    ExposedDropdownMenuBox(
        expanded = sectionExpanded,
        onExpandedChange = { sectionExpanded = !sectionExpanded }
    ) {
        OutlinedTextField(
            value = selectedSection?.fullDisplayName ?: "Class Teacher Of (Optional Dropdown)",
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sectionExpanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(
            expanded = sectionExpanded,
            onDismissRequest = { sectionExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("None") },
                onClick = {
                    viewModel.updateRegTeacherForm(state.regTeacherName, state.regTeacherPhone, state.regTeacherEmail, state.regTeacherPassword, null, state.regTeacherSubjectId)
                    sectionExpanded = false
                }
            )
            state.sections.forEach { sec ->
                DropdownMenuItem(
                    text = { Text(sec.fullDisplayName) },
                    onClick = {
                        viewModel.updateRegTeacherForm(state.regTeacherName, state.regTeacherPhone, state.regTeacherEmail, state.regTeacherPassword, sec.id, state.regTeacherSubjectId)
                        sectionExpanded = false
                    }
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Button(
        onClick = { viewModel.registerTeacher() },
        enabled = !state.isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D2D))
    ) {
        Text("Create Teacher Account", fontWeight = FontWeight.Bold)
    }
}
