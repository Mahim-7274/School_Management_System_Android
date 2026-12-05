package com.example.schoolmanagementsystemandroidapp.data.repository

import com.example.schoolmanagementsystemandroidapp.data.local.MockDataProvider
import com.example.schoolmanagementsystemandroidapp.data.model.*
import com.example.schoolmanagementsystemandroidapp.data.remote.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AcademicsRepository {

    suspend fun getAdminDashboardStats(): Result<AdminDashboardStats> = withContext(Dispatchers.IO) {
        try {
            val res = ApiClient.apiService.getAdminStats()
            if (res.isSuccessful && res.body() != null) {
                return@withContext Result.Success(res.body()!!)
            }
        } catch (e: Exception) {
            // Fallback
        }

        val totalStudents = MockDataProvider.students.size
        val totalTeachers = MockDataProvider.teachers.size
        val presentToday = 94.0f
        Result.Success(AdminDashboardStats(totalStudents, totalTeachers, presentToday))
    }

    suspend fun getSchoolSettings(): Result<SchoolSettings> = withContext(Dispatchers.IO) {
        try {
            val res = ApiClient.apiService.getSchoolSettings()
            if (res.isSuccessful && res.body() != null) {
                return@withContext Result.Success(res.body()!!)
            }
        } catch (e: Exception) {
            // Fallback
        }
        Result.Success(MockDataProvider.settings)
    }

    suspend fun getClasses(): Result<List<SchoolClass>> = withContext(Dispatchers.IO) {
        try {
            val res = ApiClient.apiService.getClasses()
            if (res.isSuccessful && res.body() != null) {
                return@withContext Result.Success(res.body()!!)
            }
        } catch (e: Exception) {
            // Fallback
        }
        Result.Success(MockDataProvider.classes)
    }

    suspend fun getSections(): Result<List<Section>> = withContext(Dispatchers.IO) {
        try {
            val res = ApiClient.apiService.getSections()
            if (res.isSuccessful && res.body() != null) {
                return@withContext Result.Success(res.body()!!)
            }
        } catch (e: Exception) {
            // Fallback
        }
        Result.Success(MockDataProvider.sections)
    }

    suspend fun getSubjects(): Result<List<Subject>> = withContext(Dispatchers.IO) {
        try {
            val res = ApiClient.apiService.getSubjects()
            if (res.isSuccessful && res.body() != null) {
                return@withContext Result.Success(res.body()!!)
            }
        } catch (e: Exception) {
            // Fallback
        }
        Result.Success(MockDataProvider.subjects)
    }

    suspend fun getExams(): Result<List<Exam>> = withContext(Dispatchers.IO) {
        try {
            val res = ApiClient.apiService.getExams()
            if (res.isSuccessful && res.body() != null) {
                return@withContext Result.Success(res.body()!!)
            }
        } catch (e: Exception) {
            // Fallback
        }
        Result.Success(MockDataProvider.exams)
    }

    suspend fun registerTeacher(name: String, phone: String, email: String, startingPassword: String, assignedSectionId: Int?): Result<Teacher> = withContext(Dispatchers.IO) {
        if (name.isBlank() || phone.isBlank() || email.isBlank() || startingPassword.isBlank()) {
            return@withContext Result.Error("All fields are required.")
        }

        if (MockDataProvider.accounts.any { it.email.equals(email, ignoreCase = true) }) {
            return@withContext Result.Error("Email address already registered.")
        }

        val section = MockDataProvider.sections.find { it.id == assignedSectionId }
        val newUserId = (MockDataProvider.accounts.maxOfOrNull { it.userId } ?: 0) + 1
        val newTeacherId = (MockDataProvider.teachers.maxOfOrNull { it.id } ?: 0) + 1

        val teacher = Teacher(
            id = newTeacherId,
            userId = newUserId,
            name = name,
            phone = phone,
            email = email,
            assignedSectionId = assignedSectionId,
            assignedSectionName = section?.name
        )

        MockDataProvider.teachers.add(teacher)
        MockDataProvider.accounts.add(
            MockDataProvider.MockAccount(
                userId = newUserId,
                email = email,
                passwordHash = startingPassword,
                role = Role.TEACHER,
                profileId = newTeacherId,
                name = name,
                phone = phone,
                sectionId = assignedSectionId,
                sectionName = section?.name
            )
        )

        Result.Success(teacher)
    }

    suspend fun registerStudent(name: String, dob: String, admissionNo: String, parentIds: List<Int>, relation: String): Result<Student> = withContext(Dispatchers.IO) {
        if (name.isBlank() || dob.isBlank() || admissionNo.isBlank()) {
            return@withContext Result.Error("Name, DOB, and Admission number are required.")
        }

        if (MockDataProvider.students.any { it.admissionNo.equals(admissionNo, ignoreCase = true) }) {
            return@withContext Result.Error("Admission number must be unique.")
        }

        val linkedParents = MockDataProvider.parents.filter { parentIds.contains(it.id) }.map {
            ParentInfo(id = it.id, name = it.name, phone = it.phone, relation = relation)
        }

        val newUserId = (MockDataProvider.accounts.maxOfOrNull { it.userId } ?: 0) + 1
        val newStudentId = (MockDataProvider.students.maxOfOrNull { it.id } ?: 0) + 1
        val generatedEmail = "student.$newStudentId@school.com"

        val student = Student(
            id = newStudentId,
            userId = newUserId,
            admissionNo = admissionNo,
            name = name,
            dob = dob,
            parents = linkedParents,
            sectionId = null,
            sectionName = null,
            rollNo = null,
            attendancePercentage = 100.0f
        )

        MockDataProvider.students.add(student)
        MockDataProvider.accounts.add(
            MockDataProvider.MockAccount(
                userId = newUserId,
                email = generatedEmail,
                passwordHash = "student123",
                role = Role.STUDENT,
                profileId = newStudentId,
                name = name,
                admissionNo = admissionNo
            )
        )

        Result.Success(student)
    }

    suspend fun registerParent(name: String, phone: String, email: String, linkedStudentIds: List<Int>, relation: String): Result<Parent> = withContext(Dispatchers.IO) {
        if (name.isBlank() || phone.isBlank() || email.isBlank()) {
            return@withContext Result.Error("Name, Phone, and Email are required.")
        }

        if (MockDataProvider.accounts.any { it.email.equals(email, ignoreCase = true) }) {
            return@withContext Result.Error("Email address already registered.")
        }

        val newUserId = (MockDataProvider.accounts.maxOfOrNull { it.userId } ?: 0) + 1
        val newParentId = (MockDataProvider.parents.maxOfOrNull { it.id } ?: 0) + 1

        val linkedStudents = MockDataProvider.students.filter { linkedStudentIds.contains(it.id) }

        val parent = Parent(
            id = newParentId,
            userId = newUserId,
            name = name,
            phone = phone,
            email = email,
            children = linkedStudents
        )

        MockDataProvider.parents.add(parent)
        MockDataProvider.accounts.add(
            MockDataProvider.MockAccount(
                userId = newUserId,
                email = email,
                passwordHash = "parent123",
                role = Role.PARENT,
                profileId = newParentId,
                name = name,
                phone = phone
            )
        )

        // Update students with parent info
        val parentInfo = ParentInfo(newParentId, name, phone, relation)
        linkedStudentIds.forEach { sId ->
            val sIdx = MockDataProvider.students.indexOfFirst { it.id == sId }
            if (sIdx != -1) {
                val st = MockDataProvider.students[sIdx]
                val currentParents = st.parents.toMutableList()
                if (!currentParents.any { it.id == newParentId }) {
                    currentParents.add(parentInfo)
                    MockDataProvider.students[sIdx] = st.copy(parents = currentParents)
                }
            }
        }

        Result.Success(parent)
    }

    suspend fun singleEnroll(studentId: Int, sectionId: Int, rollNo: Int): Result<Student> = withContext(Dispatchers.IO) {
        val studentIdx = MockDataProvider.students.indexOfFirst { it.id == studentId }
        if (studentIdx == -1) return@withContext Result.Error("Student not found.")

        val section = MockDataProvider.sections.find { it.id == sectionId }
            ?: return@withContext Result.Error("Section not found.")

        // Check roll no collision
        if (MockDataProvider.students.any { it.sectionId == sectionId && it.rollNo == rollNo && it.id != studentId }) {
            return@withContext Result.Error("Roll number $rollNo is already assigned in section ${section.name}.")
        }

        val updated = MockDataProvider.students[studentIdx].copy(
            sectionId = section.id,
            sectionName = section.fullDisplayName,
            rollNo = rollNo
        )
        MockDataProvider.students[studentIdx] = updated

        Result.Success(updated)
    }

    suspend fun bulkEnroll(sectionId: Int, studentIds: List<Int>): Result<BulkEnrollmentResponse> = withContext(Dispatchers.IO) {
        val section = MockDataProvider.sections.find { it.id == sectionId }
            ?: return@withContext Result.Error("Section not found.")

        if (studentIds.isEmpty()) {
            return@withContext Result.Error("No students selected for enrollment.")
        }

        // Find current max roll number in section
        var lastRoll = MockDataProvider.students
            .filter { it.sectionId == sectionId }
            .mapNotNull { it.rollNo }
            .maxOrNull() ?: 100

        var enrolled = 0
        var skipped = 0

        studentIds.forEach { sId ->
            val idx = MockDataProvider.students.indexOfFirst { it.id == sId }
            if (idx != -1) {
                val st = MockDataProvider.students[idx]
                if (st.sectionId == sectionId) {
                    skipped++
                } else {
                    lastRoll++
                    MockDataProvider.students[idx] = st.copy(
                        sectionId = section.id,
                        sectionName = section.fullDisplayName,
                        rollNo = lastRoll
                    )
                    enrolled++
                }
            }
        }

        Result.Success(
            BulkEnrollmentResponse(
                enrolledCount = enrolled,
                skippedCount = skipped,
                message = "Enrolled $enrolled student(s) into section ${section.name}. $skipped skipped."
            )
        )
    }

    suspend fun getStudents(searchQuery: String? = null, sectionId: Int? = null): Result<List<Student>> = withContext(Dispatchers.IO) {
        var list = MockDataProvider.students.toList()

        if (sectionId != null) {
            list = list.filter { it.sectionId == sectionId }
        }

        if (!searchQuery.isNullOrBlank()) {
            val q = searchQuery.trim().lowercase()
            list = list.filter {
                it.name.lowercase().contains(q) || it.admissionNo.lowercase().contains(q)
            }
        }

        Result.Success(list)
    }

    suspend fun getParents(): Result<List<Parent>> = withContext(Dispatchers.IO) {
        Result.Success(MockDataProvider.parents.toList())
    }

    suspend fun getTeachers(): Result<List<Teacher>> = withContext(Dispatchers.IO) {
        Result.Success(MockDataProvider.teachers.toList())
    }

    private fun String?.isNullBlink(): Boolean = this.isNullOrBlank()
}
