package com.example.schoolmanagementsystemandroidapp.data.local

import com.example.schoolmanagementsystemandroidapp.data.model.*

object MockDataProvider {
    val settings = SchoolSettings(
        schoolName = "Bracu Rural High School",
        schoolPhone = "+1-800-555-0199"
    )

    val currentAcademicYear = AcademicYear(
        id = 1,
        label = "2025-2026",
        startsOn = "2025-04-01",
        endsOn = "2026-03-31",
        isCurrent = true
    )

    val classes = mutableListOf(
        SchoolClass(id = 1, yearId = 1, name = "Class 1"),
        SchoolClass(id = 2, yearId = 1, name = "Class 2"),
        SchoolClass(id = 3, yearId = 1, name = "Class 3"),
        SchoolClass(id = 4, yearId = 1, name = "Class 4"),
        SchoolClass(id = 5, yearId = 1, name = "Class 5")
    )

    val sections = mutableListOf(
        Section(id = 1, classId = 1, className = "Class 1", teacherId = null, teacherName = null, name = "1-A"),
        Section(id = 2, classId = 2, className = "Class 2", teacherId = null, teacherName = null, name = "2-A"),
        Section(id = 3, classId = 3, className = "Class 3", teacherId = null, teacherName = null, name = "3-A"),
        Section(id = 4, classId = 4, className = "Class 4", teacherId = null, teacherName = null, name = "4-A"),
        Section(id = 5, classId = 5, className = "Class 5", teacherId = 1, teacherName = "Sarah Johnson", name = "5-A"),
        Section(id = 6, classId = 5, className = "Class 5", teacherId = 2, teacherName = "Robert Smith", name = "5-B")
    )

    val subjects = mutableListOf(
        Subject(id = 1, name = "Mathematics", code = "MATH101"),
        Subject(id = 2, name = "Science", code = "SCI101"),
        Subject(id = 3, name = "English", code = "ENG101")
    )

    val exams = mutableListOf(
        Exam(id = 1, name = "Midterm Exam", heldOn = "2025-10-15"),
        Exam(id = 2, name = "Final Exam", heldOn = "2026-03-10")
    )

    val teachers = mutableListOf(
        Teacher(
            id = 1,
            userId = 2,
            name = "Sarah Johnson",
            phone = "+1-555-0101",
            email = "sarah.johnson@school.com",
            assignedSectionId = 5,
            assignedSectionName = "5-A",
            allocatedSubjectId = 2,
            allocatedSubjectName = "Science"
        ),
        Teacher(
            id = 2,
            userId = 3,
            name = "Robert Smith",
            phone = "+1-555-0102",
            email = "robert.smith@school.com",
            assignedSectionId = 6,
            assignedSectionName = "5-B",
            allocatedSubjectId = 1,
            allocatedSubjectName = "Mathematics"
        )
    )

    val parents = mutableListOf(
        Parent(
            id = 1,
            userId = 4,
            name = "Rajesh Sharma",
            phone = "+1-555-0144",
            email = "parent.sharma@example.com"
        )
    )

    val parentInfos = listOf(
        ParentInfo(id = 1, name = "Rajesh Sharma", phone = "+1-555-0144", relation = "Father")
    )

    val students = mutableListOf(
        Student(
            id = 1,
            userId = 5,
            admissionNo = "ADM2025001",
            name = "Aisha Sharma",
            dob = "2014-05-12",
            parents = parentInfos,
            sectionId = 6,
            sectionName = "5-B",
            rollNo = 101,
            attendancePercentage = 94.0f
        ),
        Student(
            id = 2,
            userId = 6,
            admissionNo = "ADM2025002",
            name = "Rahul Verma",
            dob = "2014-08-20",
            parents = emptyList(),
            sectionId = 6,
            sectionName = "5-B",
            rollNo = 102,
            attendancePercentage = 88.0f
        ),
        Student(
            id = 3,
            userId = 7,
            admissionNo = "ADM2025003",
            name = "Priya Patel",
            dob = "2014-11-03",
            parents = emptyList(),
            sectionId = 5,
            sectionName = "5-A",
            rollNo = 201,
            attendancePercentage = 98.0f
        ),
        Student(
            id = 4,
            userId = 8,
            admissionNo = "ADM2025004",
            name = "Karan Malhotra",
            dob = "2014-03-15",
            parents = emptyList(),
            sectionId = null,
            sectionName = null,
            rollNo = null,
            attendancePercentage = 0.0f
        ),
        Student(
            id = 5,
            userId = 9,
            admissionNo = "ADM2025005",
            name = "Sneha Gupta",
            dob = "2014-09-09",
            parents = emptyList(),
            sectionId = null,
            sectionName = null,
            rollNo = null,
            attendancePercentage = 0.0f
        )
    )

    val attendanceRecords = mutableListOf(
        AttendanceRecord(id = 1, enrollmentId = 101, studentId = 1, studentName = "Aisha Sharma", admissionNo = "ADM2025001", rollNo = 101, day = "2025-11-01", status = AttendanceStatus.PRESENT, markedBy = 2),
        AttendanceRecord(id = 2, enrollmentId = 101, studentId = 1, studentName = "Aisha Sharma", admissionNo = "ADM2025001", rollNo = 101, day = "2025-11-02", status = AttendanceStatus.PRESENT, markedBy = 2),
        AttendanceRecord(id = 3, enrollmentId = 101, studentId = 1, studentName = "Aisha Sharma", admissionNo = "ADM2025001", rollNo = 101, day = "2025-11-03", status = AttendanceStatus.ABSENT, markedBy = 2),
        AttendanceRecord(id = 4, enrollmentId = 101, studentId = 1, studentName = "Aisha Sharma", admissionNo = "ADM2025001", rollNo = 101, day = "2025-11-04", status = AttendanceStatus.PRESENT, markedBy = 2),
        AttendanceRecord(id = 5, enrollmentId = 102, studentId = 2, studentName = "Rahul Verma", admissionNo = "ADM2025002", rollNo = 102, day = "2025-11-04", status = AttendanceStatus.PRESENT, markedBy = 2),
        AttendanceRecord(id = 6, enrollmentId = 201, studentId = 3, studentName = "Priya Patel", admissionNo = "ADM2025003", rollNo = 201, day = "2025-11-04", status = AttendanceStatus.LATE, markedBy = 1)
    )

    val diaryEntries = mutableListOf(
        DiaryEntry(
            id = 1,
            sectionId = 2,
            sectionName = "5-B",
            subjectId = 1,
            subjectName = "Mathematics",
            teacherId = 2,
            teacherName = "Robert Smith",
            body = "Complete Exercise 4.2 questions 1 to 5 from chapter fractions in your workbook.",
            forDate = "2025-11-04"
        ),
        DiaryEntry(
            id = 2,
            sectionId = 2,
            sectionName = "5-B",
            subjectId = 2,
            subjectName = "Science",
            teacherId = 2,
            teacherName = "Robert Smith",
            body = "Read Chapter 3: Photosynthesis and prepare short notes for class discussion.",
            forDate = "2025-11-04"
        )
    )

    val markRecords = mutableListOf(
        MarkRecord(id = 1, enrollmentId = 101, studentId = 1, studentName = "Aisha Sharma", examId = 1, examName = "Midterm Exam", subjectId = 1, subjectName = "Mathematics", score = 95.0f),
        MarkRecord(id = 2, enrollmentId = 101, studentId = 1, studentName = "Aisha Sharma", examId = 1, examName = "Midterm Exam", subjectId = 2, subjectName = "Science", score = 88.0f),
        MarkRecord(id = 3, enrollmentId = 101, studentId = 1, studentName = "Aisha Sharma", examId = 1, examName = "Midterm Exam", subjectId = 3, subjectName = "English Literature", score = 91.0f),
        MarkRecord(id = 4, enrollmentId = 101, studentId = 1, studentName = "Aisha Sharma", examId = 1, examName = "Midterm Exam", subjectId = 4, subjectName = "Social Studies", score = 85.0f),
        MarkRecord(id = 5, enrollmentId = 102, studentId = 2, studentName = "Rahul Verma", examId = 1, examName = "Midterm Exam", subjectId = 1, subjectName = "Mathematics", score = 78.0f),
        MarkRecord(id = 6, enrollmentId = 102, studentId = 2, studentName = "Rahul Verma", examId = 1, examName = "Midterm Exam", subjectId = 2, subjectName = "Science", score = 82.0f)
    )

    val notifications = mutableListOf(
        NotificationItem(
            id = 1,
            userId = 4, // Parent (Rajesh Sharma)
            type = "ALERT",
            title = "Student Absent Alert",
            body = "Your child Aisha Sharma was marked ABSENT on 2025-11-03.",
            isRead = false,
            createdAt = "2025-11-03 09:30 AM"
        ),
        NotificationItem(
            id = 2,
            userId = 4,
            type = "CIRCULAR",
            title = "Annual Sports Day Announcement",
            body = "Annual sports day will be held on December 15. All parents are cordially invited.",
            isRead = false,
            createdAt = "2025-11-01 10:00 AM"
        ),
        NotificationItem(
            id = 3,
            userId = 5, // Student (Aisha Sharma)
            type = "CIRCULAR",
            title = "Annual Sports Day Announcement",
            body = "Annual sports day will be held on December 15. All parents are cordially invited.",
            isRead = false,
            createdAt = "2025-11-01 10:00 AM"
        )
    )

    // Registered users map (email or userId -> User info + password)
    data class MockAccount(
        val userId: Int,
        val email: String,
        val passwordHash: String,
        val role: Role,
        val profileId: Int,
        val name: String,
        val phone: String? = null,
        val admissionNo: String? = null,
        val sectionId: Int? = null,
        val sectionName: String? = null,
        val rollNo: Int? = null
    )

    val accounts = mutableListOf(
        MockAccount(1, "admin@school.com", "admin123", Role.ADMIN, 1, "System Admin"),
        MockAccount(2, "sarah.johnson@school.com", "teacher123", Role.TEACHER, 1, "Sarah Johnson", phone = "+1-555-0101", sectionId = 5, sectionName = "5-A"),
        MockAccount(3, "robert.smith@school.com", "teacher123", Role.TEACHER, 2, "Robert Smith", phone = "+1-555-0102", sectionId = 6, sectionName = "5-B"),
        MockAccount(4, "parent.sharma@example.com", "parent123", Role.PARENT, 1, "Rajesh Sharma", phone = "+1-555-0144")
    )
}
