package com.example.schoolmanagementsystemandroidapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.schoolmanagementsystemandroidapp.data.local.TokenManager
import com.example.schoolmanagementsystemandroidapp.data.model.Role
import com.example.schoolmanagementsystemandroidapp.data.model.Student
import com.example.schoolmanagementsystemandroidapp.data.repository.AuthRepository
import com.example.schoolmanagementsystemandroidapp.ui.screens.admin.*
import com.example.schoolmanagementsystemandroidapp.ui.screens.auth.AuthViewModel
import com.example.schoolmanagementsystemandroidapp.ui.screens.auth.ForgotPasswordScreen
import com.example.schoolmanagementsystemandroidapp.ui.screens.auth.LoginScreen
import com.example.schoolmanagementsystemandroidapp.ui.screens.common.CircularsNotificationsScreen
import com.example.schoolmanagementsystemandroidapp.ui.screens.common.ComposeCircularScreen
import com.example.schoolmanagementsystemandroidapp.ui.screens.common.ProfileScreen
import com.example.schoolmanagementsystemandroidapp.ui.screens.parent.ParentCallScreen
import com.example.schoolmanagementsystemandroidapp.ui.screens.parent.ParentHomeScreen
import com.example.schoolmanagementsystemandroidapp.ui.screens.parent.ParentStudentViewModel
import com.example.schoolmanagementsystemandroidapp.ui.screens.student.StudentHomeScreen
import com.example.schoolmanagementsystemandroidapp.ui.screens.teacher.*

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Login : Screen("login", "Login")
    object ForgotPassword : Screen("forgot_password", "Forgot Password")

    // Admin Routes
    object AdminHome : Screen("admin_home", "Home", Icons.Default.Home)
    object AdminAcademics : Screen("admin_academics", "Academics", Icons.Default.School)
    object AdminMore : Screen("admin_more", "More", Icons.Default.MoreHoriz)
    object AdminRegister : Screen("admin_register", "Register User")
    object AdminEnrollment : Screen("admin_enrollment", "Enrollment")
    object AdminDirectory : Screen("admin_directory", "Student Directory")

    // Teacher Routes
    object TeacherHome : Screen("teacher_home", "Home", Icons.Default.Home)
    object TeacherClasses : Screen("teacher_classes", "Classes", Icons.Default.Class)
    object TeacherAttendance : Screen("teacher_attendance", "Attendance")
    object TeacherEDiary : Screen("teacher_ediary", "E-diary")
    object TeacherMarks : Screen("teacher_marks", "Marks")
    object TeacherReportCard : Screen("teacher_report_card", "Report Card")

    // Parent Routes
    object ParentHome : Screen("parent_home", "Home", Icons.Default.Home)
    object ParentCall : Screen("parent_call", "Call", Icons.Default.Call)

    // Student Routes
    object StudentHome : Screen("student_home", "Home", Icons.Default.Home)

    // Common Routes
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Circulars : Screen("circulars", "Circulars")
    object ComposeCircular : Screen("compose_circular", "Compose Circular")
    object StudentDetail : Screen("student_detail", "Student Detail")
}

@Composable
fun AppNavigation(
    tokenManager: TokenManager,
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel,
    teacherViewModel: TeacherViewModel,
    parentStudentViewModel: ParentStudentViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var currentRole by remember { mutableStateOf(tokenManager.getRole()) }
    var selectedDirectoryStudent by remember { mutableStateOf<Student?>(null) }
    var adminDirectoryInitialTab by remember { mutableStateOf(0) }

    // Check if token exists on open
    val startDestination = remember {
        val savedRole = tokenManager.getRole()
        if (tokenManager.getToken() != null && savedRole != null) {
            when (savedRole) {
                Role.ADMIN -> Screen.AdminHome.route
                Role.TEACHER -> Screen.TeacherHome.route
                Role.PARENT -> Screen.ParentHome.route
                Role.STUDENT -> Screen.StudentHome.route
            }
        } else {
            Screen.Login.route
        }
    }

    LaunchedEffect(currentRole) {
        if (currentRole != null) {
            val user = tokenManager.getUser()
            val name = tokenManager.getName()
            val profileId = tokenManager.getProfileId()
            if (user != null) {
                parentStudentViewModel.initializeUser(
                    role = user.role,
                    userId = user.id,
                    userName = name
                )
                if (user.role == Role.TEACHER) {
                    teacherViewModel.setTeacherProfile(name, profileId, 1, "5-A")
                }
            }
        }
    }

    val bottomNavItems = remember(currentRole) {
        when (currentRole) {
            Role.ADMIN -> listOf(Screen.AdminHome, Screen.AdminAcademics, Screen.AdminMore)
            Role.TEACHER -> listOf(Screen.TeacherHome, Screen.TeacherClasses, Screen.Profile)
            Role.PARENT -> listOf(Screen.ParentHome, Screen.ParentCall, Screen.Profile)
            Role.STUDENT -> listOf(Screen.StudentHome, Screen.Profile)
            null -> emptyList()
        }
    }

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar && bottomNavItems.isNotEmpty()) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon ?: Icons.Default.Circle, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (screen == Screen.AdminAcademics) {
                                    adminDirectoryInitialTab = 0
                                }
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = modifier.padding(innerPadding)
        ) {
            // Auth Routes
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { role ->
                        currentRole = role
                        val targetRoute = when (role) {
                            Role.ADMIN -> Screen.AdminHome.route
                            Role.TEACHER -> Screen.TeacherHome.route
                            Role.PARENT -> Screen.ParentHome.route
                            Role.STUDENT -> Screen.StudentHome.route
                        }
                        navController.navigate(targetRoute) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onForgotPasswordClick = {
                        navController.navigate(Screen.ForgotPassword.route)
                    }
                )
            }

            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    viewModel = authViewModel,
                    onBackToLogin = { navController.popBackStack() }
                )
            }

            // Admin Screens
            composable(Screen.AdminHome.route) {
                AdminHomeScreen(
                    viewModel = adminViewModel,
                    onNavigateToRegister = { navController.navigate(Screen.AdminRegister.route) },
                    onNavigateToEnrollment = { navController.navigate(Screen.AdminEnrollment.route) },
                    onNavigateToDirectory = {
                        adminDirectoryInitialTab = 0
                        navController.navigate(Screen.AdminDirectory.route)
                    },
                    onNavigateToTeacherDirectory = {
                        adminDirectoryInitialTab = 1
                        navController.navigate(Screen.AdminDirectory.route)
                    },
                    onNavigateToCirculars = { navController.navigate(Screen.Circulars.route) }
                )
            }

            composable(Screen.AdminAcademics.route) {
                AdminDirectoryScreen(
                    viewModel = adminViewModel,
                    initialTab = adminDirectoryInitialTab,
                    onStudentClick = { student ->
                        selectedDirectoryStudent = student
                        navController.navigate(Screen.StudentDetail.route)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AdminMore.route) {
                ProfileScreen(
                    name = tokenManager.getName(),
                    email = tokenManager.getEmail() ?: "admin@school.com",
                    role = Role.ADMIN,
                    onLogout = {
                        authViewModel.logout {
                            currentRole = null
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Screen.AdminRegister.route) {
                AdminRegistrationScreen(
                    viewModel = adminViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AdminEnrollment.route) {
                AdminEnrollmentScreen(
                    viewModel = adminViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AdminDirectory.route) {
                AdminDirectoryScreen(
                    viewModel = adminViewModel,
                    initialTab = adminDirectoryInitialTab,
                    onStudentClick = { student ->
                        selectedDirectoryStudent = student
                        navController.navigate(Screen.StudentDetail.route)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.StudentDetail.route) {
                val st = selectedDirectoryStudent
                if (st != null) {
                    StudentDetailScreen(
                        student = st,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            // Teacher Screens
            composable(Screen.TeacherHome.route) {
                TeacherHomeScreen(
                    viewModel = teacherViewModel,
                    onNavigateToAttendance = { navController.navigate(Screen.TeacherAttendance.route) },
                    onNavigateToEDiary = { navController.navigate(Screen.TeacherEDiary.route) },
                    onNavigateToMarks = { navController.navigate(Screen.TeacherMarks.route) },
                    onNavigateToReportCard = { navController.navigate(Screen.TeacherReportCard.route) },
                    onNavigateToCirculars = { navController.navigate(Screen.Circulars.route) }
                )
            }

            composable(Screen.TeacherClasses.route) {
                TeacherHomeScreen(
                    viewModel = teacherViewModel,
                    onNavigateToAttendance = { navController.navigate(Screen.TeacherAttendance.route) },
                    onNavigateToEDiary = { navController.navigate(Screen.TeacherEDiary.route) },
                    onNavigateToMarks = { navController.navigate(Screen.TeacherMarks.route) },
                    onNavigateToReportCard = { navController.navigate(Screen.TeacherReportCard.route) },
                    onNavigateToCirculars = { navController.navigate(Screen.Circulars.route) }
                )
            }

            composable(Screen.TeacherAttendance.route) {
                TeacherAttendanceScreen(
                    viewModel = teacherViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.TeacherEDiary.route) {
                TeacherEDiaryScreen(
                    viewModel = teacherViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.TeacherMarks.route) {
                TeacherMarksScreen(
                    viewModel = teacherViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.TeacherReportCard.route) {
                TeacherReportCardScreen(
                    viewModel = teacherViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // Parent Screens
            composable(Screen.ParentHome.route) {
                ParentHomeScreen(
                    viewModel = parentStudentViewModel,
                    onNavigateToAttendance = { navController.navigate(Screen.TeacherAttendance.route) },
                    onNavigateToEDiary = { navController.navigate(Screen.TeacherEDiary.route) },
                    onNavigateToMarks = { navController.navigate(Screen.TeacherMarks.route) },
                    onNavigateToReportCard = { navController.navigate(Screen.TeacherReportCard.route) },
                    onNavigateToCirculars = { navController.navigate(Screen.Circulars.route) }
                )
            }

            composable(Screen.ParentCall.route) {
                ParentCallScreen(
                    viewModel = parentStudentViewModel
                )
            }

            // Student Screens
            composable(Screen.StudentHome.route) {
                StudentHomeScreen(
                    viewModel = parentStudentViewModel,
                    onNavigateToReportCard = { navController.navigate(Screen.TeacherReportCard.route) },
                    onNavigateToCirculars = { navController.navigate(Screen.Circulars.route) }
                )
            }

            // Common Screens
            composable(Screen.Profile.route) {
                ProfileScreen(
                    name = tokenManager.getName(),
                    email = tokenManager.getEmail() ?: "user@school.com",
                    role = currentRole ?: Role.PARENT,
                    onLogout = {
                        authViewModel.logout {
                            currentRole = null
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Screen.Circulars.route) {
                CircularsNotificationsScreen(
                    viewModel = parentStudentViewModel,
                    userRole = currentRole ?: Role.PARENT,
                    onNavigateToCompose = { navController.navigate(Screen.ComposeCircular.route) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ComposeCircular.route) {
                ComposeCircularScreen(
                    viewModel = parentStudentViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
