package com.example.schoolmanagementsystemandroidapp.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.schoolmanagementsystemandroidapp.data.model.*
import com.example.schoolmanagementsystemandroidapp.data.repository.AcademicsRepository
import com.example.schoolmanagementsystemandroidapp.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminUiState(
    val stats: AdminDashboardStats = AdminDashboardStats(0, 0, 0f),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    // Dropdowns
    val classes: List<SchoolClass> = emptyList(),
    val sections: List<Section> = emptyList(),
    val subjects: List<Subject> = emptyList(),
    val teachers: List<Teacher> = emptyList(),
    val parents: List<Parent> = emptyList(),
    val unenrolledStudents: List<Student> = emptyList(),
    val directoryStudents: List<Student> = emptyList(),
    val searchQuery: String = "",
    val selectedSectionIdFilter: Int? = null,
    // Registration form state
    val regTeacherName: String = "",
    val regTeacherPhone: String = "",
    val regTeacherEmail: String = "",
    val regTeacherPassword: String = "teacher123",
    val regTeacherSectionId: Int? = null,
    val regTeacherSubjectId: Int? = null,

    val regStudentName: String = "",
    val regStudentDob: String = "",
    val regStudentAdmissionNo: String = "",
    val regStudentParentIds: List<Int> = emptyList(),
    val regStudentRelation: String = "Father",

    val regParentName: String = "",
    val regParentPhone: String = "",
    val regParentEmail: String = "",
    val regParentPassword: String = "parent123",
    val regParentStudentIds: List<Int> = emptyList(),
    val regParentRelation: String = "Mother",

    // Single Enrollment Form
    val enrollStudentId: Int? = null,
    val enrollSectionId: Int? = null,
    val enrollRollNo: String = "",

    // Bulk Enrollment Form
    val bulkClassId: Int? = null,
    val bulkSectionId: Int? = null,
    val selectedBulkStudentIds: Set<Int> = emptySet()
)

class AdminViewModel(
    private val repository: AcademicsRepository = AcademicsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        loadDashboardStats()
        loadReferenceData()
    }

    fun loadDashboardStats() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val res = repository.getAdminDashboardStats()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, stats = res.data)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    fun loadReferenceData() {
        viewModelScope.launch {
            val classesRes = repository.getClasses()
            val sectionsRes = repository.getSections()
            val subjectsRes = repository.getSubjects()
            val teachersRes = repository.getTeachers()
            val parentsRes = repository.getParents()
            val directoryRes = repository.getStudents(searchQuery = _uiState.value.searchQuery, sectionId = _uiState.value.selectedSectionIdFilter)

            val classes = if (classesRes is Result.Success) classesRes.data else emptyList()
            val sections = if (sectionsRes is Result.Success) sectionsRes.data else emptyList()
            val subjects = if (subjectsRes is Result.Success) subjectsRes.data else emptyList()
            val teachers = if (teachersRes is Result.Success) teachersRes.data else emptyList()
            val parents = if (parentsRes is Result.Success) parentsRes.data else emptyList()
            val directory = if (directoryRes is Result.Success) directoryRes.data else emptyList()

            _uiState.value = _uiState.value.copy(
                classes = classes,
                sections = sections,
                subjects = subjects,
                teachers = teachers,
                parents = parents,
                directoryStudents = directory
            )
        }
    }

    fun searchStudents(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        loadDirectory()
    }

    fun filterBySection(sectionId: Int?) {
        _uiState.value = _uiState.value.copy(selectedSectionIdFilter = sectionId)
        loadDirectory()
    }

    fun loadDirectory() {
        viewModelScope.launch {
            when (val res = repository.getStudents(_uiState.value.searchQuery, _uiState.value.selectedSectionIdFilter)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(directoryStudents = res.data)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    // Teacher Registration
    fun updateRegTeacherForm(name: String, phone: String, email: String, password: String, sectionId: Int?, subjectId: Int?) {
        _uiState.value = _uiState.value.copy(
            regTeacherName = name,
            regTeacherPhone = phone,
            regTeacherEmail = email,
            regTeacherPassword = password,
            regTeacherSectionId = sectionId,
            regTeacherSubjectId = subjectId,
            errorMessage = null,
            successMessage = null
        )
    }

    fun registerTeacher() {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.value = s.copy(isLoading = true)
            when (val res = repository.registerTeacher(s.regTeacherName, s.regTeacherPhone, s.regTeacherEmail, s.regTeacherPassword, s.regTeacherSectionId, s.regTeacherSubjectId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Teacher ${res.data.name} registered successfully!",
                        regTeacherName = "",
                        regTeacherPhone = "",
                        regTeacherEmail = ""
                    )
                    loadReferenceData()
                    loadDashboardStats()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    // Student Registration
    fun updateRegStudentForm(name: String, dob: String, admissionNo: String, parentIds: List<Int>, relation: String) {
        _uiState.value = _uiState.value.copy(
            regStudentName = name,
            regStudentDob = dob,
            regStudentAdmissionNo = admissionNo,
            regStudentParentIds = parentIds,
            regStudentRelation = relation,
            errorMessage = null,
            successMessage = null
        )
    }

    fun registerStudent() {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.value = s.copy(isLoading = true)
            when (val res = repository.registerStudent(s.regStudentName, s.regStudentDob, s.regStudentAdmissionNo, s.regStudentParentIds, s.regStudentRelation)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Student ${res.data.name} registered successfully!",
                        regStudentName = "",
                        regStudentDob = "",
                        regStudentAdmissionNo = ""
                    )
                    loadReferenceData()
                    loadDashboardStats()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    // Parent Registration
    fun updateRegParentForm(name: String, phone: String, email: String, password: String, studentIds: List<Int>, relation: String) {
        _uiState.value = _uiState.value.copy(
            regParentName = name,
            regParentPhone = phone,
            regParentEmail = email,
            regParentPassword = password,
            regParentStudentIds = studentIds,
            regParentRelation = relation,
            errorMessage = null,
            successMessage = null
        )
    }

    fun toggleRegParentStudentSelection(studentId: Int) {
        val current = _uiState.value.regParentStudentIds.toMutableList()
        if (current.contains(studentId)) {
            current.remove(studentId)
        } else {
            current.add(studentId)
        }
        _uiState.value = _uiState.value.copy(regParentStudentIds = current)
    }

    fun registerParent() {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.value = s.copy(isLoading = true)
            when (val res = repository.registerParent(s.regParentName, s.regParentPhone, s.regParentEmail, s.regParentPassword, s.regParentStudentIds, s.regParentRelation)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Parent ${res.data.name} registered successfully! Login password: ${s.regParentPassword}",
                        regParentName = "",
                        regParentPhone = "",
                        regParentEmail = ""
                    )
                    loadReferenceData()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    // Single Enrollment
    fun updateSingleEnrollForm(studentId: Int?, sectionId: Int?, rollNo: String) {
        _uiState.value = _uiState.value.copy(
            enrollStudentId = studentId,
            enrollSectionId = sectionId,
            enrollRollNo = rollNo,
            errorMessage = null,
            successMessage = null
        )
    }

    fun submitSingleEnrollment() {
        val s = _uiState.value
        val stId = s.enrollStudentId ?: return setErrorMessage("Please select a student.")
        val secId = s.enrollSectionId ?: return setErrorMessage("Please select a section.")
        val rNo = s.enrollRollNo.toIntOrNull() ?: return setErrorMessage("Please enter a valid numeric roll number.")

        viewModelScope.launch {
            _uiState.value = s.copy(isLoading = true)
            when (val res = repository.singleEnroll(stId, secId, rNo)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Student ${res.data.name} enrolled in section ${res.data.sectionName} with Roll No ${res.data.rollNo}."
                    )
                    loadDirectory()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    // Bulk Enrollment
    fun onBulkClassSelected(classId: Int) {
        _uiState.value = _uiState.value.copy(
            bulkClassId = classId,
            bulkSectionId = null,
            selectedBulkStudentIds = emptySet()
        )
    }

    fun onBulkSectionSelected(sectionId: Int) {
        _uiState.value = _uiState.value.copy(bulkSectionId = sectionId)
        loadUnenrolledStudentsForSection(sectionId)
    }

    fun loadUnenrolledStudentsForSection(sectionId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val res = repository.getStudents()) {
                is Result.Success -> {
                    val unenrolled = res.data.filter { it.sectionId != sectionId }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        unenrolledStudents = unenrolled,
                        selectedBulkStudentIds = emptySet()
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    fun toggleBulkStudentSelection(studentId: Int) {
        val current = _uiState.value.selectedBulkStudentIds.toMutableSet()
        if (current.contains(studentId)) current.remove(studentId)
        else current.add(studentId)
        _uiState.value = _uiState.value.copy(selectedBulkStudentIds = current)
    }

    fun toggleSelectAllBulkStudents() {
        val allIds = _uiState.value.unenrolledStudents.map { it.id }.toSet()
        val current = _uiState.value.selectedBulkStudentIds
        if (current.size == allIds.size) {
            _uiState.value = _uiState.value.copy(selectedBulkStudentIds = emptySet())
        } else {
            _uiState.value = _uiState.value.copy(selectedBulkStudentIds = allIds)
        }
    }

    fun submitBulkEnrollment() {
        val s = _uiState.value
        val secId = s.bulkSectionId ?: return setErrorMessage("Please select a section.")
        if (s.selectedBulkStudentIds.isEmpty()) return setErrorMessage("Please select at least one student to enroll.")

        viewModelScope.launch {
            _uiState.value = s.copy(isLoading = true)
            when (val res = repository.bulkEnroll(secId, s.selectedBulkStudentIds.toList())) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = res.data.message,
                        selectedBulkStudentIds = emptySet()
                    )
                    loadUnenrolledStudentsForSection(secId)
                    loadDirectory()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    private fun setErrorMessage(msg: String) {
        _uiState.value = _uiState.value.copy(errorMessage = msg)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
