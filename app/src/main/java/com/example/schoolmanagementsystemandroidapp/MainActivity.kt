package com.example.schoolmanagementsystemandroidapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.schoolmanagementsystemandroidapp.data.local.TokenManager
import com.example.schoolmanagementsystemandroidapp.data.repository.AuthRepository
import com.example.schoolmanagementsystemandroidapp.ui.navigation.AppNavigation
import com.example.schoolmanagementsystemandroidapp.ui.screens.admin.AdminViewModel
import com.example.schoolmanagementsystemandroidapp.ui.screens.auth.AuthViewModel
import com.example.schoolmanagementsystemandroidapp.ui.screens.parent.ParentStudentViewModel
import com.example.schoolmanagementsystemandroidapp.ui.screens.teacher.TeacherViewModel
import com.example.schoolmanagementsystemandroidapp.ui.theme.SchoolManagementSystemAndroidAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = TokenManager(applicationContext)
        val authRepository = AuthRepository(tokenManager)
        val authViewModel = AuthViewModel(authRepository, tokenManager)
        val adminViewModel = AdminViewModel()
        val teacherViewModel = TeacherViewModel()
        val parentStudentViewModel = ParentStudentViewModel()

        setContent {
            SchoolManagementSystemAndroidAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        tokenManager = tokenManager,
                        authViewModel = authViewModel,
                        adminViewModel = adminViewModel,
                        teacherViewModel = teacherViewModel,
                        parentStudentViewModel = parentStudentViewModel
                    )
                }
            }
        }
    }
}