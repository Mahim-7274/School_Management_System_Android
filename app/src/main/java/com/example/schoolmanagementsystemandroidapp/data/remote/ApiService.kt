package com.example.schoolmanagementsystemandroidapp.data.remote

import com.example.schoolmanagementsystemandroidapp.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Auth
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<Map<String, String>>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<Map<String, String>>

    // Admin Dashboard & Seed Data
    @GET("admin/stats")
    suspend fun getAdminStats(): Response<AdminDashboardStats>

    @GET("settings")
    suspend fun getSchoolSettings(): Response<SchoolSettings>

    @GET("academic-years/current")
    suspend fun getCurrentAcademicYear(): Response<AcademicYear>

    @GET("classes")
    suspend fun getClasses(): Response<List<SchoolClass>>

    @GET("sections")
    suspend fun getSections(): Response<List<Section>>

    @GET("subjects")
    suspend fun getSubjects(): Response<List<Subject>>

    @GET("exams")
    suspend fun getExams(): Response<List<Exam>>

    // Registration (Admin)
    @POST("users/register/teacher")
    suspend fun registerTeacher(@Body teacher: Teacher): Response<Teacher>

    @POST("users/register/student")
    suspend fun registerStudent(@Body student: Student): Response<Student>

    @POST("users/register/parent")
    suspend fun registerParent(@Body parent: Parent): Response<Parent>

    @PUT("parents/{id}")
    suspend fun updateParent(@Path("id") parentId: Int, @Body parent: Parent): Response<Parent>

    @POST("parents/{parentId}/link-child/{studentId}")
    suspend fun linkChildToParent(
        @Path("parentId") parentId: Int,
        @Path("studentId") studentId: Int,
        @Query("relation") relation: String
    ): Response<Map<String, String>>

    @DELETE("parents/{parentId}/unlink-child/{studentId}")
    suspend fun unlinkChildFromParent(
        @Path("parentId") parentId: Int,
        @Path("studentId") studentId: Int
    ): Response<Map<String, String>>

    // Enrollment (Admin)
    @POST("enrollments/single")
    suspend fun singleEnroll(@Body request: SingleEnrollmentRequest): Response<Enrollment>

    @POST("enrollments/bulk")
    suspend fun bulkEnroll(@Body request: BulkEnrollmentRequest): Response<BulkEnrollmentResponse>

    @GET("students/unenrolled")
    suspend fun getUnenrolledStudents(@Query("sectionId") sectionId: Int? = null): Response<List<Student>>

    // Directory (Admin & Teacher)
    @GET("students")
    suspend fun getStudents(
        @Query("query") query: String? = null,
        @Query("sectionId") sectionId: Int? = null
    ): Response<List<Student>>

    @GET("students/{id}")
    suspend fun getStudentDetail(@Path("id") studentId: Int): Response<Student>

    @GET("parents")
    suspend fun getParents(@Query("query") query: String? = null): Response<List<Parent>>

    @GET("teachers")
    suspend fun getTeachers(): Response<List<Teacher>>

    // Attendance (Teacher)
    @GET("attendance")
    suspend fun getAttendance(
        @Query("sectionId") sectionId: Int,
        @Query("date") date: String
    ): Response<List<AttendanceRecord>>

    @POST("attendance/submit")
    suspend fun submitAttendance(@Body request: AttendanceSubmitRequest): Response<Map<String, String>>

    // E-Diary (Teacher, Parent, Student)
    @GET("diary")
    suspend fun getDiaryEntries(
        @Query("sectionId") sectionId: Int,
        @Query("date") date: String? = null
    ): Response<List<DiaryEntry>>

    @POST("diary")
    suspend fun createDiaryEntry(@Body entry: DiaryEntry): Response<DiaryEntry>

    @PUT("diary/{id}")
    suspend fun updateDiaryEntry(@Path("id") id: Int, @Body entry: DiaryEntry): Response<DiaryEntry>

    @DELETE("diary/{id}")
    suspend fun deleteDiaryEntry(@Path("id") id: Int): Response<Map<String, String>>

    // Marks & Report Card (Teacher, Parent, Student)
    @GET("marks")
    suspend fun getMarks(
        @Query("sectionId") sectionId: Int,
        @Query("examId") examId: Int,
        @Query("subjectId") subjectId: Int
    ): Response<List<MarkRecord>>

    @POST("marks/save")
    suspend fun saveMarks(@Body marks: List<MarkRecord>): Response<Map<String, String>>

    @GET("marks/history/{studentId}")
    suspend fun getStudentMarksHistory(@Path("studentId") studentId: Int): Response<List<MarkRecord>>

    @GET("report-card/{studentId}")
    suspend fun getReportCard(
        @Path("studentId") studentId: Int,
        @Query("examId") examId: Int? = null
    ): Response<List<ReportCard>>

    // Notifications & Circulars
    @GET("notifications")
    suspend fun getNotifications(@Query("userId") userId: Int): Response<List<NotificationItem>>

    @POST("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: Int): Response<Map<String, String>>

    @POST("circulars/send")
    suspend fun sendCircular(@Body request: CircularSendRequest): Response<Map<String, String>>
}
