package com.example.schoolmanagementsystemandroidapp.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
    var selectedTab by remember { mutableStateOf(0) } // 0: Teacher, 1: Student, 2: Parent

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
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Teacher") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Student") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Parent") }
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

                when (selectedTab) {
                    0 -> TeacherRegistrationForm(state, viewModel)
                    1 -> StudentRegistrationForm(state, viewModel)
                    2 -> ParentRegistrationForm(state, viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeacherRegistrationForm(state: AdminUiState, viewModel: AdminViewModel) {
    var expanded by remember { mutableStateOf(false) }
    val selectedSection = state.sections.find { it.id == state.regTeacherSectionId }

    Text("Register Teacher", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    OutlinedTextField(
        value = state.regTeacherName,
        onValueChange = { viewModel.updateRegTeacherForm(it, state.regTeacherPhone, state.regTeacherEmail, state.regTeacherPassword, state.regTeacherSectionId) },
        label = { Text("Full Name *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regTeacherPhone,
        onValueChange = { viewModel.updateRegTeacherForm(state.regTeacherName, it, state.regTeacherEmail, state.regTeacherPassword, state.regTeacherSectionId) },
        label = { Text("Phone Number *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regTeacherEmail,
        onValueChange = { viewModel.updateRegTeacherForm(state.regTeacherName, state.regTeacherPhone, it, state.regTeacherPassword, state.regTeacherSectionId) },
        label = { Text("Email Address *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regTeacherPassword,
        onValueChange = { viewModel.updateRegTeacherForm(state.regTeacherName, state.regTeacherPhone, state.regTeacherEmail, it, state.regTeacherSectionId) },
        label = { Text("Starting Password *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedSection?.fullDisplayName ?: "Class Teacher Of (Optional)",
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("None") },
                onClick = {
                    viewModel.updateRegTeacherForm(state.regTeacherName, state.regTeacherPhone, state.regTeacherEmail, state.regTeacherPassword, null)
                    expanded = false
                }
            )
            state.sections.forEach { sec ->
                DropdownMenuItem(
                    text = { Text(sec.fullDisplayName) },
                    onClick = {
                        viewModel.updateRegTeacherForm(state.regTeacherName, state.regTeacherPhone, state.regTeacherEmail, state.regTeacherPassword, sec.id)
                        expanded = false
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
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D2D))
    ) {
        Text("Create Teacher Account", fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StudentRegistrationForm(state: AdminUiState, viewModel: AdminViewModel) {
    Text("Register Student", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    OutlinedTextField(
        value = state.regStudentName,
        onValueChange = { viewModel.updateRegStudentForm(it, state.regStudentDob, state.regStudentAdmissionNo, state.regStudentParentIds, state.regStudentRelation) },
        label = { Text("Student Full Name *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regStudentDob,
        onValueChange = { viewModel.updateRegStudentForm(state.regStudentName, it, state.regStudentAdmissionNo, state.regStudentParentIds, state.regStudentRelation) },
        label = { Text("Date of Birth (YYYY-MM-DD) *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regStudentAdmissionNo,
        onValueChange = { viewModel.updateRegStudentForm(state.regStudentName, state.regStudentDob, it, state.regStudentParentIds, state.regStudentRelation) },
        label = { Text("Unique Admission No (e.g. ADM2025009) *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regStudentRelation,
        onValueChange = { viewModel.updateRegStudentForm(state.regStudentName, state.regStudentDob, state.regStudentAdmissionNo, state.regStudentParentIds, it) },
        label = { Text("Parent Relation (Father / Mother / Guardian)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    Spacer(modifier = Modifier.height(12.dp))

    Button(
        onClick = { viewModel.registerStudent() },
        enabled = !state.isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D2D))
    ) {
        Text("Create Student Account", fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ParentRegistrationForm(state: AdminUiState, viewModel: AdminViewModel) {
    Text("Register Parent", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    OutlinedTextField(
        value = state.regParentName,
        onValueChange = { viewModel.updateRegParentForm(it, state.regParentPhone, state.regParentEmail, state.regParentStudentIds, state.regParentRelation) },
        label = { Text("Parent Full Name *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regParentPhone,
        onValueChange = { viewModel.updateRegParentForm(state.regParentName, it, state.regParentEmail, state.regParentStudentIds, state.regParentRelation) },
        label = { Text("Phone Number *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regParentEmail,
        onValueChange = { viewModel.updateRegParentForm(state.regParentName, state.regParentPhone, it, state.regParentStudentIds, state.regParentRelation) },
        label = { Text("Email Address *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedTextField(
        value = state.regParentRelation,
        onValueChange = { viewModel.updateRegParentForm(state.regParentName, state.regParentPhone, state.regParentEmail, state.regParentStudentIds, it) },
        label = { Text("Relation (Father / Mother / Guardian)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )

    Spacer(modifier = Modifier.height(12.dp))

    Button(
        onClick = { viewModel.registerParent() },
        enabled = !state.isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D2D2D))
    ) {
        Text("Create Parent Account", fontWeight = FontWeight.Bold)
    }
}
