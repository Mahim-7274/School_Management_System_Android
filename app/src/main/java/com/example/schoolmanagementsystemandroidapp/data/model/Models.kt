package com.example.schoolmanagementsystemandroidapp.data.model

import com.google.gson.annotations.SerializedName

enum class Role {
    @SerializedName("ADMIN") ADMIN,
    @SerializedName("TEACHER") TEACHER,
    @SerializedName("PARENT") PARENT;

    fun toDisplayName(): String = when (this) {
        ADMIN -> "Admin"
        TEACHER -> "Teacher"
        PARENT -> "Parent"
    }
}

data class User(
    val id: Int,
    val email: String,
    val role: Role
)

data class AuthResponse(
    val token: String,
    val user: User,
    val profileId: Int,
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val admissionNo: String? = null,
    val sectionId: Int? = null,
    val sectionName: String? = null,
    val rollNo: Int? = null,
    val children: List<Student> = emptyList()
)

data class LoginRequest(
    val email: String,
    val password_hash: String,
    val role: Role
)

data class ForgotPasswordRequest(
    val email: String
)

data class ResetPasswordRequest(
    val email: String,
    val code: String,
    val newPassword: String
)

data class ParentInfo(
    val id: Int,
    val name: String,
    val phone: String,
    val relation: String
)

data class Student(
    val id: Int,
    val userId: Int = 0,
    val admissionNo: String,
    val name: String,
    val dob: String,
    val parents: List<ParentInfo> = emptyList(),
    val sectionId: Int? = null,
    val sectionName: String? = null,
    val rollNo: Int? = null,
    val attendancePercentage: Float = 100.0f
)

data class Parent(
    val id: Int,
    val userId: Int = 0,
    val name: String,
    val phone: String,
    val email: String,
    val children: List<Student> = emptyList()
)

data class Teacher(
    val id: Int,
    val userId: Int = 0,
    val name: String,
    val phone: String,
    val email: String,
    val assignedSectionId: Int? = null,
    val assignedSectionName: String? = null,
    val allocatedSubjectId: Int? = null,
    val allocatedSubjectName: String? = null
)

data class AcademicYear(
    val id: Int,
    val label: String,
    val startsOn: String,
    val endsOn: String,
    val isCurrent: Boolean
)

data class SchoolClass(
    val id: Int,
    val yearId: Int,
    val name: String,
    val sections: List<Section> = emptyList()
)

data class Section(
    val id: Int,
    val classId: Int,
    val className: String = "",
    val teacherId: Int? = null,
    val teacherName: String? = null,
    val name: String
) {
    val fullDisplayName: String
        get() = if (className.isNotBlank()) "$className-$name" else name
}

data class Enrollment(
    val id: Int,
    val studentId: Int,
    val studentName: String,
    val admissionNo: String,
    val sectionId: Int,
    val sectionName: String,
    val rollNo: Int
)

data class Subject(
    val id: Int,
    val name: String,
    val code: String
)

data class Exam(
    val id: Int,
    val name: String,
    val heldOn: String
)

enum class AttendanceStatus {
    PRESENT, ABSENT, LATE
}

data class AttendanceRecord(
    val id: Int = 0,
    val enrollmentId: Int,
    val studentId: Int,
    val studentName: String,
    val admissionNo: String,
    val rollNo: Int,
    val day: String,
    var status: AttendanceStatus = AttendanceStatus.PRESENT,
    val markedBy: Int? = null
)

data class AttendanceRecordInput(
    val studentId: Int,
    val enrollmentId: Int,
    val status: AttendanceStatus
)

data class AttendanceSubmitRequest(
    val sectionId: Int,
    val date: String,
    val records: List<AttendanceRecordInput>
)

data class DiaryEntry(
    val id: Int = 0,
    val sectionId: Int,
    val sectionName: String = "",
    val subjectId: Int,
    val subjectName: String = "",
    val teacherId: Int,
    val teacherName: String = "",
    val body: String,
    val forDate: String
)

data class MarkRecord(
    val id: Int = 0,
    val enrollmentId: Int,
    val studentId: Int,
    val studentName: String = "",
    val examId: Int,
    val examName: String = "",
    val subjectId: Int,
    val subjectName: String = "",
    val score: Float
)

data class ReportCard(
    val examId: Int,
    val examName: String,
    val studentId: Int,
    val studentName: String,
    val rollNo: Int,
    val sectionName: String,
    val marks: List<MarkRecord>,
    val totalScore: Float,
    val maxScore: Float,
    val percentage: Float,
    val grade: String
)

data class NotificationItem(
    val id: Int,
    val userId: Int,
    val type: String, // "ALERT", "CIRCULAR"
    val title: String,
    val body: String,
    val isRead: Boolean = false,
    val createdAt: String
)

data class SchoolSettings(
    val schoolName: String = "Greenwood High School",
    val schoolPhone: String = "+1-800-555-0199"
)

data class SingleEnrollmentRequest(
    val studentId: Int,
    val sectionId: Int,
    val rollNo: Int
)

data class BulkEnrollmentRequest(
    val sectionId: Int,
    val studentIds: List<Int>
)

data class BulkEnrollmentResponse(
    val enrolledCount: Int,
    val skippedCount: Int,
    val message: String
)

data class CircularSendRequest(
    val targetType: String, // "ALL", "CLASS", "SECTION"
    val targetId: Int? = null,
    val title: String,
    val body: String
)

data class AdminDashboardStats(
    val totalStudents: Int,
    val totalTeachers: Int,
    val presentTodayPercentage: Float
)
