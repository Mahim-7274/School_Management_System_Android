package com.example.schoolmanagementsystemandroidapp.data.repository

import com.example.schoolmanagementsystemandroidapp.data.local.MockDataProvider
import com.example.schoolmanagementsystemandroidapp.data.model.*
import com.example.schoolmanagementsystemandroidapp.data.remote.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TeacherRepository {

    suspend fun getAttendanceForSection(sectionId: Int, date: String): Result<List<AttendanceRecord>> = withContext(Dispatchers.IO) {
        val enrolledStudents = MockDataProvider.students.filter { it.sectionId == sectionId }
        val records = enrolledStudents.map { student ->
            val existing = MockDataProvider.attendanceRecords.find {
                it.studentId == student.id && it.day == date
            }
            existing ?: AttendanceRecord(
                id = 0,
                enrollmentId = student.rollNo ?: student.id,
                studentId = student.id,
                studentName = student.name,
                admissionNo = student.admissionNo,
                rollNo = student.rollNo ?: 0,
                day = date,
                status = AttendanceStatus.PRESENT
            )
        }
        Result.Success(records)
    }

    suspend fun submitAttendance(sectionId: Int, date: String, records: List<AttendanceRecord>, teacherId: Int): Result<String> = withContext(Dispatchers.IO) {
        records.forEach { record ->
            val idx = MockDataProvider.attendanceRecords.indexOfFirst {
                it.studentId == record.studentId && it.day == date
            }
            if (idx != -1) {
                MockDataProvider.attendanceRecords[idx] = record.copy(markedBy = teacherId)
            } else {
                val newId = (MockDataProvider.attendanceRecords.maxOfOrNull { it.id } ?: 0) + 1
                MockDataProvider.attendanceRecords.add(record.copy(id = newId, markedBy = teacherId))
            }

            // Automatic Parent Alert on ABSENT per Rule 7.1 & 8.2
            if (record.status == AttendanceStatus.ABSENT) {
                val student = MockDataProvider.students.find { it.id == record.studentId }
                student?.parents?.forEach { parentInfo ->
                    val parentAccount = MockDataProvider.accounts.find { it.role == Role.PARENT && (it.profileId == parentInfo.id || it.name.equals(parentInfo.name, ignoreCase = true)) }
                    if (parentAccount != null) {
                        val newNotifId = (MockDataProvider.notifications.maxOfOrNull { it.id } ?: 0) + 1
                        MockDataProvider.notifications.add(
                            NotificationItem(
                                id = newNotifId,
                                userId = parentAccount.userId,
                                type = "ALERT",
                                title = "Student Absent Alert",
                                body = "Your child ${student.name} was marked ABSENT on $date.",
                                isRead = false,
                                createdAt = "$date 09:00 AM"
                            )
                        )
                    }
                }
            }
        }
        Result.Success("Attendance submitted successfully for ${records.size} student(s).")
    }

    // E-Diary
    suspend fun getDiaryEntries(sectionId: Int, date: String? = null): Result<List<DiaryEntry>> = withContext(Dispatchers.IO) {
        var list = MockDataProvider.diaryEntries.filter { it.sectionId == sectionId }
        if (!date.isNullOrBlank()) {
            list = list.filter { it.forDate == date }
        }
        // Newest first
        list = list.sortedByDescending { it.id }
        Result.Success(list)
    }

    suspend fun createDiaryEntry(sectionId: Int, subjectId: Int, teacherId: Int, body: String, date: String): Result<DiaryEntry> = withContext(Dispatchers.IO) {
        if (body.isBlank()) return@withContext Result.Error("Diary entry text cannot be empty.")

        val section = MockDataProvider.sections.find { it.id == sectionId }
        val subject = MockDataProvider.subjects.find { it.id == subjectId }
        val teacher = MockDataProvider.teachers.find { it.id == teacherId }

        val newId = (MockDataProvider.diaryEntries.maxOfOrNull { it.id } ?: 0) + 1
        val entry = DiaryEntry(
            id = newId,
            sectionId = sectionId,
            sectionName = section?.name ?: "Section $sectionId",
            subjectId = subjectId,
            subjectName = subject?.name ?: "Subject",
            teacherId = teacherId,
            teacherName = teacher?.name ?: "Teacher",
            body = body,
            forDate = date
        )
        MockDataProvider.diaryEntries.add(entry)
        Result.Success(entry)
    }

    suspend fun updateDiaryEntry(id: Int, body: String): Result<DiaryEntry> = withContext(Dispatchers.IO) {
        val idx = MockDataProvider.diaryEntries.indexOfFirst { it.id == id }
        if (idx == -1) return@withContext Result.Error("Diary entry not found.")
        val updated = MockDataProvider.diaryEntries[idx].copy(body = body)
        MockDataProvider.diaryEntries[idx] = updated
        Result.Success(updated)
    }

    suspend fun deleteDiaryEntry(id: Int): Result<String> = withContext(Dispatchers.IO) {
        val removed = MockDataProvider.diaryEntries.removeAll { it.id == id }
        if (removed) Result.Success("Diary entry deleted.")
        else Result.Error("Diary entry not found.")
    }

    // Marks Management
    suspend fun getMarks(sectionId: Int, examId: Int, subjectId: Int): Result<List<MarkRecord>> = withContext(Dispatchers.IO) {
        val enrolledStudents = MockDataProvider.students.filter { it.sectionId == sectionId }
        val exam = MockDataProvider.exams.find { it.id == examId }
        val subject = MockDataProvider.subjects.find { it.id == subjectId }

        val list = enrolledStudents.map { student ->
            val existing = MockDataProvider.markRecords.find {
                it.studentId == student.id && it.examId == examId && it.subjectId == subjectId
            }
            existing ?: MarkRecord(
                id = 0,
                enrollmentId = student.rollNo ?: student.id,
                studentId = student.id,
                studentName = student.name,
                examId = examId,
                examName = exam?.name ?: "",
                subjectId = subjectId,
                subjectName = subject?.name ?: "",
                score = 0.0f
            )
        }
        Result.Success(list)
    }

    suspend fun saveMarks(marks: List<MarkRecord>): Result<String> = withContext(Dispatchers.IO) {
        marks.forEach { record ->
            if (record.score < 0 || record.score > 100) {
                return@withContext Result.Error("Score for ${record.studentName} must be between 0 and 100.")
            }
        }

        marks.forEach { record ->
            val idx = MockDataProvider.markRecords.indexOfFirst {
                it.studentId == record.studentId && it.examId == record.examId && it.subjectId == record.subjectId
            }
            if (idx != -1) {
                MockDataProvider.markRecords[idx] = record
            } else {
                val newId = (MockDataProvider.markRecords.maxOfOrNull { it.id } ?: 0) + 1
                MockDataProvider.markRecords.add(record.copy(id = newId))
            }
        }
        Result.Success("Marks saved successfully for ${marks.size} student(s).")
    }

    suspend fun getReportCardForStudent(studentId: Int, examId: Int): Result<ReportCard> = withContext(Dispatchers.IO) {
        val student = MockDataProvider.students.find { it.id == studentId }
            ?: return@withContext Result.Error("Student not found.")
        val exam = MockDataProvider.exams.find { it.id == examId }
            ?: return@withContext Result.Error("Exam not found.")

        val marks = MockDataProvider.markRecords.filter {
            it.studentId == studentId && it.examId == examId
        }

        val totalScore = marks.sumOf { it.score.toDouble() }.toFloat()
        val maxScore = (marks.size * 100).toFloat().coerceAtLeast(100.0f)
        val percentage = if (maxScore > 0) (totalScore / maxScore) * 100f else 0.0f

        val grade = when {
            percentage >= 90 -> "A+"
            percentage >= 80 -> "A"
            percentage >= 70 -> "B"
            percentage >= 60 -> "C"
            percentage >= 50 -> "D"
            else -> "F"
        }

        val reportCard = ReportCard(
            examId = examId,
            examName = exam.name,
            studentId = student.id,
            studentName = student.name,
            rollNo = student.rollNo ?: 0,
            sectionName = student.sectionName ?: "",
            marks = marks,
            totalScore = totalScore,
            maxScore = maxScore,
            percentage = percentage,
            grade = grade
        )

        Result.Success(reportCard)
    }
}
