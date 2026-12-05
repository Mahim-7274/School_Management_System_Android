package com.example.schoolmanagementsystemandroidapp.ui.screens.parent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.schoolmanagementsystemandroidapp.data.local.MockDataProvider
import com.example.schoolmanagementsystemandroidapp.data.model.*
import com.example.schoolmanagementsystemandroidapp.data.repository.ParentStudentRepository
import com.example.schoolmanagementsystemandroidapp.data.repository.Result
import com.example.schoolmanagementsystemandroidapp.data.repository.TeacherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ParentStudentUiState(
    val role: Role = Role.PARENT,
    val userName: String = "Parent",
    val userId: Int = 4,
    val children: List<Student> = emptyList(),
    val selectedChildIndex: Int = 0,
    val activeStudent: Student? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    // Data for Active Child / Student
    val attendancePercentage: Float = 94.0f,
    val attendanceRecords: List<AttendanceRecord> = emptyList(),
    val diaryEntries: List<DiaryEntry> = emptyList(),
    val reportCard: ReportCard? = null,
    val availableExams: List<Exam> = emptyList(),
    val selectedExamId: Int = 1,

    // Call Screen Contacts
    val schoolPhone: String = "+1-800-555-0199",
    val teacherName: String = "Sarah Johnson",
    val teacherPhone: String = "+1-555-0101",

    // Notifications & Circulars
    val notifications: List<NotificationItem> = emptyList(),
    val unreadCount: Int = 0,

    // Circular Compose (Admin / Teacher)
    val circularTitle: String = "",
    val circularBody: String = "",
    val circularTargetType: String = "ALL", // "ALL", "CLASS", "SECTION"
    val circularTargetId: Int? = null
)

class ParentStudentViewModel(
    private val parentStudentRepo: ParentStudentRepository = ParentStudentRepository(),
    private val teacherRepo: TeacherRepository = TeacherRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ParentStudentUiState())
    val uiState: StateFlow<ParentStudentUiState> = _uiState.asStateFlow()

    fun initializeUser(role: Role, userId: Int, userName: String, children: List<Student> = emptyList(), studentProfile: Student? = null) {
        val activeChildren = if (children.isNotEmpty()) children else {
            MockDataProvider.students.filter { st -> st.parents.any { it.name == userName || it.id == userId } }
                .ifEmpty { listOf(MockDataProvider.students[0]) }
        }

        val activeStudent = if (role == Role.STUDENT) {
            studentProfile ?: MockDataProvider.students.find { it.userId == userId || it.name == userName } ?: MockDataProvider.students[0]
        } else {
            activeChildren.getOrNull(0)
        }

        _uiState.value = _uiState.value.copy(
            role = role,
            userId = userId,
            userName = userName,
            children = activeChildren,
            selectedChildIndex = 0,
            activeStudent = activeStudent,
            availableExams = MockDataProvider.exams
        )

        loadActiveStudentData()
        loadNotifications()
    }

    fun selectChild(index: Int) {
        val children = _uiState.value.children
        if (index in children.indices) {
            val child = children[index]
            _uiState.value = _uiState.value.copy(
                selectedChildIndex = index,
                activeStudent = child
            )
            loadActiveStudentData()
        }
    }

    fun loadActiveStudentData() {
        val student = _uiState.value.activeStudent ?: return
        val sectionId = student.sectionId ?: 2
        val examId = _uiState.value.selectedExamId

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // Diary
            val diaryRes = teacherRepo.getDiaryEntries(sectionId)
            val diaryList = if (diaryRes is Result.Success) diaryRes.data else emptyList()

            // Attendance
            val attRes = teacherRepo.getAttendanceForSection(sectionId, "2025-11-04")
            val attList = if (attRes is Result.Success) attRes.data.filter { it.studentId == student.id } else emptyList()

            // Report Card
            val rcRes = teacherRepo.getReportCardForStudent(student.id, examId)
            val reportCard = if (rcRes is Result.Success) rcRes.data else null

            // Teacher Call Info
            val callRes = parentStudentRepo.getTeacherPhoneForStudent(student.id)
            val (schoolPh, teacherPair) = if (callRes is Result.Success) callRes.data else Pair("+1-800-555-0199", "Class Teacher (+1-555-0101)")

            val teacherParts = teacherPair.split(" (")
            val tName = teacherParts.getOrNull(0) ?: "Class Teacher"
            val tPhone = teacherParts.getOrNull(1)?.replace(")", "") ?: "+1-555-0101"

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                diaryEntries = diaryList,
                attendanceRecords = attList,
                attendancePercentage = student.attendancePercentage,
                reportCard = reportCard,
                schoolPhone = schoolPh,
                teacherName = tName,
                teacherPhone = tPhone
            )
        }
    }

    fun onExamSelected(examId: Int) {
        _uiState.value = _uiState.value.copy(selectedExamId = examId)
        loadActiveStudentData()
    }

    fun loadNotifications() {
        val uId = _uiState.value.userId
        viewModelScope.launch {
            when (val res = parentStudentRepo.getNotificationsForUser(uId)) {
                is Result.Success -> {
                    val notifs = res.data
                    val unread = notifs.count { !it.isRead }
                    _uiState.value = _uiState.value.copy(
                        notifications = notifs,
                        unreadCount = unread
                    )
                }
                is Result.Error -> {}
                Result.Loading -> {}
            }
        }
    }

    fun markNotificationRead(id: Int) {
        viewModelScope.launch {
            parentStudentRepo.markNotificationAsRead(id)
            loadNotifications()
        }
    }

    // Circular publishing
    fun updateCircularForm(title: String, body: String, targetType: String, targetId: Int?) {
        _uiState.value = _uiState.value.copy(
            circularTitle = title,
            circularBody = body,
            circularTargetType = targetType,
            circularTargetId = targetId,
            errorMessage = null,
            successMessage = null
        )
    }

    fun sendCircular() {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.value = s.copy(isLoading = true)
            when (val res = parentStudentRepo.sendCircular(s.circularTargetType, s.circularTargetId, s.circularTitle, s.circularBody, s.userName)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = res.data,
                        circularTitle = "",
                        circularBody = ""
                    )
                    loadNotifications()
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
