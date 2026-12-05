package com.example.schoolmanagementsystemandroidapp.data.repository

import com.example.schoolmanagementsystemandroidapp.data.local.MockDataProvider
import com.example.schoolmanagementsystemandroidapp.data.model.NotificationItem
import com.example.schoolmanagementsystemandroidapp.data.model.Role
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ParentStudentRepository {

    suspend fun getNotificationsForUser(userId: Int): Result<List<NotificationItem>> = withContext(Dispatchers.IO) {
        val list = MockDataProvider.notifications.filter { it.userId == userId || it.userId == 0 }
            .sortedByDescending { it.id }
        Result.Success(list)
    }

    suspend fun markNotificationAsRead(id: Int): Result<Boolean> = withContext(Dispatchers.IO) {
        val idx = MockDataProvider.notifications.indexOfFirst { it.id == id }
        if (idx != -1) {
            MockDataProvider.notifications[idx] = MockDataProvider.notifications[idx].copy(isRead = true)
            Result.Success(true)
        } else {
            Result.Error("Notification not found.")
        }
    }

    suspend fun sendCircular(
        targetType: String, // "ALL", "CLASS", "SECTION"
        targetId: Int?,
        title: String,
        body: String,
        senderName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (title.isBlank() || body.isBlank()) {
            return@withContext Result.Error("Title and body are required for sending a circular.")
        }

        val timestamp = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())

        val targetAccounts = when (targetType.uppercase()) {
            "CLASS" -> {
                val sectionsInClass = MockDataProvider.sections.filter { it.classId == targetId }.map { it.id }
                MockDataProvider.accounts.filter { acc ->
                    acc.sectionId != null && sectionsInClass.contains(acc.sectionId)
                }
            }
            "SECTION" -> {
                MockDataProvider.accounts.filter { acc ->
                    acc.sectionId == targetId
                }
            }
            else -> { // ALL
                MockDataProvider.accounts.toList()
            }
        }

        targetAccounts.forEach { acc ->
            val newId = (MockDataProvider.notifications.maxOfOrNull { it.id } ?: 0) + 1
            MockDataProvider.notifications.add(
                NotificationItem(
                    id = newId,
                    userId = acc.userId,
                    type = "CIRCULAR",
                    title = "Circular: $title",
                    body = body,
                    isRead = false,
                    createdAt = timestamp
                )
            )
        }

        Result.Success("Circular published successfully to ${targetAccounts.size} user(s).")
    }

    suspend fun getTeacherPhoneForStudent(studentId: Int): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        val student = MockDataProvider.students.find { it.id == studentId }
        val section = MockDataProvider.sections.find { it.id == student?.sectionId }
        val teacher = MockDataProvider.teachers.find { it.id == section?.teacherId || it.assignedSectionId == section?.id }

        val schoolPhone = MockDataProvider.settings.schoolPhone
        val teacherPhone = teacher?.phone ?: "+1-555-0100"
        val teacherName = teacher?.name ?: "Class Teacher"

        Result.Success(Pair(schoolPhone, "$teacherName ($teacherPhone)"))
    }
}
