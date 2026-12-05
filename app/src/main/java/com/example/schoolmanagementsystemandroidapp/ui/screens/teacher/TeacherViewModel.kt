package com.example.schoolmanagementsystemandroidapp.ui.screens.teacher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.schoolmanagementsystemandroidapp.data.model.*
import com.example.schoolmanagementsystemandroidapp.data.repository.AcademicsRepository
import com.example.schoolmanagementsystemandroidapp.data.repository.Result
import com.example.schoolmanagementsystemandroidapp.data.repository.TeacherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TeacherUiState(
    val teacherName: String = "Sarah Johnson",
    val teacherId: Int = 1,
    val assignedSectionId: Int = 1,
    val assignedSectionName: String = "5-A",
    val selectedSectionId: Int = 1,
    val selectedDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    // Attendance
    val attendanceRecords: List<AttendanceRecord> = emptyList(),
    // E-Diary
    val diaryEntries: List<DiaryEntry> = emptyList(),
    val diarySubjectId: Int = 1,
    val diaryBody: String = "",
    val editingDiaryEntryId: Int? = null,
    // Marks
    val selectedExamId: Int = 1,
    val selectedSubjectId: Int = 1,
    val markRecords: List<MarkRecord> = emptyList(),
    // Report Card
    val reportCardStudentId: Int? = null,
    val reportCard: ReportCard? = null,
    // Lists for dropdowns
    val sections: List<Section> = emptyList(),
    val subjects: List<Subject> = emptyList(),
    val exams: List<Exam> = emptyList()
)

class TeacherViewModel(
    private val teacherRepo: TeacherRepository = TeacherRepository(),
    private val academicsRepo: AcademicsRepository = AcademicsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeacherUiState())
    val uiState: StateFlow<TeacherUiState> = _uiState.asStateFlow()

    init {
        loadDropdownData()
    }

    fun setTeacherProfile(name: String, teacherId: Int, sectionId: Int?, sectionName: String?) {
        val activeSection = sectionId ?: 1
        val activeSecName = sectionName ?: "5-A"
        _uiState.value = _uiState.value.copy(
            teacherName = name,
            teacherId = teacherId,
            assignedSectionId = activeSection,
            assignedSectionName = activeSecName,
            selectedSectionId = activeSection
        )
        loadAttendance()
        loadDiaryEntries()
        loadMarks()
    }

    fun loadDropdownData() {
        viewModelScope.launch {
            val secRes = academicsRepo.getSections()
            val subRes = academicsRepo.getSubjects()
            val exRes = academicsRepo.getExams()

            val secs = if (secRes is Result.Success) secRes.data else emptyList()
            val subs = if (subRes is Result.Success) subRes.data else emptyList()
            val exs = if (exRes is Result.Success) exRes.data else emptyList()

            _uiState.value = _uiState.value.copy(
                sections = secs,
                subjects = subs,
                exams = exs
            )
        }
    }

    // Attendance Actions
    fun onSectionChanged(sectionId: Int) {
        _uiState.value = _uiState.value.copy(selectedSectionId = sectionId)
        loadAttendance()
        loadDiaryEntries()
        loadMarks()
    }

    fun onDateChanged(date: String) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
        loadAttendance()
        loadDiaryEntries()
    }

    fun loadAttendance() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val s = _uiState.value
            when (val res = teacherRepo.getAttendanceForSection(s.selectedSectionId, s.selectedDate)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, attendanceRecords = res.data)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    fun updateAttendanceStatus(studentId: Int, newStatus: AttendanceStatus) {
        val list = _uiState.value.attendanceRecords.map { rec ->
            if (rec.studentId == studentId) rec.copy(status = newStatus) else rec
        }
        _uiState.value = _uiState.value.copy(attendanceRecords = list)
    }

    fun submitAttendance() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val s = _uiState.value
            when (val res = teacherRepo.submitAttendance(s.selectedSectionId, s.selectedDate, s.attendanceRecords, s.teacherId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = res.data
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    // E-Diary Actions
    fun loadDiaryEntries() {
        viewModelScope.launch {
            val s = _uiState.value
            when (val res = teacherRepo.getDiaryEntries(s.selectedSectionId, s.selectedDate)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(diaryEntries = res.data)
                }
                is Result.Error -> {}
                Result.Loading -> {}
            }
        }
    }

    fun onDiarySubjectChanged(subjectId: Int) {
        _uiState.value = _uiState.value.copy(diarySubjectId = subjectId)
    }

    fun onDiaryBodyChanged(text: String) {
        _uiState.value = _uiState.value.copy(diaryBody = text)
    }

    fun saveDiaryEntry() {
        val s = _uiState.value
        if (s.diaryBody.isBlank()) {
            _uiState.value = s.copy(errorMessage = "Diary content cannot be empty.")
            return
        }

        viewModelScope.launch {
            _uiState.value = s.copy(isLoading = true)
            val editId = s.editingDiaryEntryId
            val res = if (editId != null) {
                teacherRepo.updateDiaryEntry(editId, s.diaryBody)
            } else {
                teacherRepo.createDiaryEntry(s.selectedSectionId, s.diarySubjectId, s.teacherId, s.diaryBody, s.selectedDate)
            }

            when (res) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        diaryBody = "",
                        editingDiaryEntryId = null,
                        successMessage = "E-diary entry saved successfully!"
                    )
                    loadDiaryEntries()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    fun startEditDiaryEntry(entry: DiaryEntry) {
        _uiState.value = _uiState.value.copy(
            editingDiaryEntryId = entry.id,
            diarySubjectId = entry.subjectId,
            diaryBody = entry.body
        )
    }

    fun deleteDiaryEntry(entryId: Int) {
        viewModelScope.launch {
            when (val res = teacherRepo.deleteDiaryEntry(entryId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(successMessage = res.data)
                    loadDiaryEntries()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    // Marks Actions
    fun onExamChanged(examId: Int) {
        _uiState.value = _uiState.value.copy(selectedExamId = examId)
        loadMarks()
    }

    fun onSubjectChanged(subjectId: Int) {
        _uiState.value = _uiState.value.copy(selectedSubjectId = subjectId)
        loadMarks()
    }

    fun loadMarks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val s = _uiState.value
            when (val res = teacherRepo.getMarks(s.selectedSectionId, s.selectedExamId, s.selectedSubjectId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, markRecords = res.data)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    fun updateStudentScore(studentId: Int, scoreStr: String) {
        val score = scoreStr.toFloatOrNull() ?: 0.0f
        val list = _uiState.value.markRecords.map { rec ->
            if (rec.studentId == studentId) rec.copy(score = score) else rec
        }
        _uiState.value = _uiState.value.copy(markRecords = list)
    }

    fun saveMarks() {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.value = s.copy(isLoading = true)
            when (val res = teacherRepo.saveMarks(s.markRecords)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = res.data
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    fun loadReportCardForStudent(studentId: Int) {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.value = s.copy(isLoading = true, reportCardStudentId = studentId)
            when (val res = teacherRepo.getReportCardForStudent(studentId, s.selectedExamId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, reportCard = res.data)
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = res.message)
                }
                Result.Loading -> {}
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
