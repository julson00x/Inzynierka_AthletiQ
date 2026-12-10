package com.example.athletiq.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Sports
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.athletiq.feature.auth.presentation.AuthScreenRoot
import com.example.athletiq.feature.auth.presentation.LoginScreenRoot
import com.example.athletiq.feature.exercises.presentation.library.ExerciseLibraryScreenRoot
import com.example.athletiq.feature.mental.presentation.player.MindfulnessPlayerScreenRoot
import com.example.athletiq.feature.onboarding.presentation.OnboardingScreenRoot
import com.example.athletiq.feature.onboarding.presentation.ProfileCreationScreenRoot
import com.example.athletiq.feature.profile.presentation.ProfileScreenRoot
import com.example.athletiq.feature.training.presentation.add_workout.AddWorkoutScreenRoot
import com.example.athletiq.feature.training.presentation.injury.InjuryRegisterScreenRoot
import com.example.athletiq.feature.training.presentation.planner.TrainingPlannerScreenRoot
import com.example.athletiq.feature.training.presentation.statistics.StatisticsScreenRoot
import com.example.athletiq.ui.theme.*

data class TopLevelRoute<T : Any>(val name: String, val route: T, val icon: ImageVector)

@Composable
fun AppNavigation(isOnboardingCompleted: Boolean) {
    val navController = rememberNavController()

    val startDestination: Any = if (isOnboardingCompleted) TrainingPlannerRoute else AuthRoute

    val topLevelRoutes = listOf(
        TopLevelRoute("Trening", TrainingPlannerRoute, Icons.Rounded.CalendarToday),
        TopLevelRoute("Statystyki", StatisticsRoute, Icons.Rounded.BarChart),
        TopLevelRoute("Medytacje", MindfulnessPlayerRoute, Icons.Rounded.SelfImprovement),
        TopLevelRoute("Ćwiczenia", ExerciseLibraryRoute, Icons.Rounded.Sports),
        TopLevelRoute("Profil", ProfileRoute, Icons.Rounded.PersonOutline)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Show bottom bar only for top-level routes
    val showBottomBar = currentDestination?.hierarchy?.any { dest ->
        topLevelRoutes.any { dest.route?.contains(it.route::class.qualifiedName ?: "") == true }
    } ?: false

    Scaffold(
        containerColor = BackgroundLight,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SurfaceLight,
                    contentColor = OnBackgroundLight
                ) {
                    topLevelRoutes.forEach { topLevelRoute ->
                        val isSelected = currentDestination?.hierarchy?.any { it.route?.contains(topLevelRoute.route::class.qualifiedName ?: "") == true } == true
                        NavigationBarItem(
                            icon = { Icon(topLevelRoute.icon, contentDescription = topLevelRoute.name) },
                            label = { Text(topLevelRoute.name) },
                            selected = isSelected,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryBlue,
                                selectedTextColor = PrimaryBlue,
                                indicatorColor = PrimaryContainerBlue,
                                unselectedIconColor = OnSurfaceVariantLight,
                                unselectedTextColor = OnSurfaceVariantLight
                            ),
                            onClick = {
                                navController.navigate(topLevelRoute.route) {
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
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<AuthRoute> {
                AuthScreenRoot(
                    onNavigateToLogin = {
                        navController.navigate(LoginRoute)
                    },
                    onNavigateToCreateAccount = {
                        navController.navigate(ProfileCreationRoute)
                    }
                )
            }
            composable<LoginRoute> {
                LoginScreenRoot(
                    onNavigateToMainApp = {
                        navController.navigate(TrainingPlannerRoute) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable<ProfileCreationRoute> {
                ProfileCreationScreenRoot(
                    onNavigateToOnboarding = { username, email, password, firstName, lastName, dob ->
                        navController.navigate(
                            OnboardingRoute(
                                username = username,
                                email = email,
                                password = password,
                                firstName = firstName,
                                lastName = lastName,
                                dob = dob
                            )
                        )
                    }
                )
            }
            composable<OnboardingRoute> { backStackEntry ->
                val args = backStackEntry.toRoute<OnboardingRoute>()
                OnboardingScreenRoot(
                    username = args.username,
                    email = args.email,
                    password = args.password,
                    firstName = args.firstName,
                    lastName = args.lastName,
                    dob = args.dob,
                    onNavigateToTrainingPlanner = {
                        navController.navigate(TrainingPlannerRoute) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable<TrainingPlannerRoute> {
                TrainingPlannerScreenRoot(
                    onNavigateToAddWorkout = { selectedDate ->
                        navController.navigate(AddWorkoutRoute(selectedDateIso = selectedDate.toString()))
                    }
                )
            }
            composable<StatisticsRoute> {
                StatisticsScreenRoot()
            }
            composable<AddWorkoutRoute> { backStackEntry ->
                val args = backStackEntry.toRoute<AddWorkoutRoute>()
                AddWorkoutScreenRoot(
                    selectedDateIso = args.selectedDateIso,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable<ExerciseLibraryRoute> {
                ExerciseLibraryScreenRoot()
            }
            composable<MindfulnessPlayerRoute> {
                MindfulnessPlayerScreenRoot()
            }
            composable<ProfileRoute> {
                ProfileScreenRoot(
                    onNavigateToInjuryRegister = {
                        navController.navigate(InjuryRegisterRoute)
                    },
                    onLoggedOut = {
                        navController.navigate(AuthRoute) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable<InjuryRegisterRoute> {
                InjuryRegisterScreenRoot(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}