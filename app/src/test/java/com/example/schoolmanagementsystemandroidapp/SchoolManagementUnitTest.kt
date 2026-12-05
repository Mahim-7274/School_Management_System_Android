package com.example.schoolmanagementsystemandroidapp

import com.example.schoolmanagementsystemandroidapp.data.local.MockDataProvider
import com.example.schoolmanagementsystemandroidapp.data.model.AttendanceRecord
import com.example.schoolmanagementsystemandroidapp.data.model.AttendanceStatus
import com.example.schoolmanagementsystemandroidapp.data.repository.AcademicsRepository
import com.example.schoolmanagementsystemandroidapp.data.repository.ParentStudentRepository
import com.example.schoolmanagementsystemandroidapp.data.repository.Result
import com.example.schoolmanagementsystemandroidapp.data.repository.TeacherRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SchoolManagementUnitTest {

    @Test
    fun testAdminBulkEnrollmentAutoRollNumbers() = runBlocking {
        val repo = AcademicsRepository()
        val result = repo.bulkEnroll(sectionId = 2, studentIds = listOf(4, 5))

        assertTrue(result is Result.Success)
        val response = (result as Result.Success).data
        assertEquals(2, response.enrolledCount)

        val enrolledStudent4 = MockDataProvider.students.find { it.id == 4 }
        assertNotNull(enrolledStudent4)
        assertEquals(2, enrolledStudent4?.sectionId)
        assertNotNull(enrolledStudent4?.rollNo)
    }

    @Test
    fun testTeacherAttendanceAbsentTriggersParentAlert() = runBlocking {
        val teacherRepo = TeacherRepository()
        val parentStudentRepo = ParentStudentRepository()

        val initialNotifs = (parentStudentRepo.getNotificationsForUser(4) as Result.Success).data.size

        val record = AttendanceRecord(
            id = 99,
            enrollmentId = 101,
            studentId = 1, // Aisha Sharma
            studentName = "Aisha Sharma",
            admissionNo = "ADM2025001",
            rollNo = 101,
            day = "2025-11-05",
            status = AttendanceStatus.ABSENT
        )

        val submitResult = teacherRepo.submitAttendance(sectionId = 2, date = "2025-11-05", records = listOf(record), teacherId = 2)
        assertTrue(submitResult is Result.Success)

        val updatedNotifs = (parentStudentRepo.getNotificationsForUser(4) as Result.Success).data
        assertTrue(updatedNotifs.size > initialNotifs)
        assertTrue(updatedNotifs.any { it.type == "ALERT" && it.title.contains("Absent") })
    }

    @Test
    fun testSendCircularBroadcastsToTarget() = runBlocking {
        val repo = ParentStudentRepository()

        val result = repo.sendCircular(
            targetType = "ALL",
            targetId = null,
            title = "Test School Event",
            body = "This is a broadcast announcement for all users.",
            senderName = "System Admin"
        )

        assertTrue(result is Result.Success)
        val userNotifs = (repo.getNotificationsForUser(4) as Result.Success).data
        assertTrue(userNotifs.any { it.title.contains("Test School Event") })
    }
}
