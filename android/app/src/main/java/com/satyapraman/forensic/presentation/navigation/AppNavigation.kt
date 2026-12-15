package com.satyapraman.forensic.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.satyapraman.forensic.presentation.screens.AuthScreen
import com.satyapraman.forensic.presentation.screens.CameraScannerScreen
import com.satyapraman.forensic.presentation.screens.HistoryScreen
import com.satyapraman.forensic.presentation.screens.ReagentPickerScreen
import com.satyapraman.forensic.presentation.screens.SeizureDossierScreen
import com.satyapraman.forensic.presentation.viewmodel.FieldScannerViewModel

/**
 * Navigation routes for the NarcVerify app flow.
 *
 * Linear progression:
 * Auth → Reagent Selection → Camera Scanner → Dossier Report
 *                                                    ↓
 *                                              History (accessible from Dossier)
 */
object NavRoutes {
    const val AUTH = "auth"
    const val REAGENT_PICKER = "reagent_picker"
    const val CAMERA_SCANNER = "camera_scanner"
    const val SEIZURE_DOSSIER = "seizure_dossier"
    const val HISTORY = "history"
}

/**
 * Main navigation graph composable.
 * Shared ViewModel ensures state flows through the entire testing pipeline.
 */
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    viewModel: FieldScannerViewModel = viewModel()
) {
    val animDuration = 350

    NavHost(
        navController = navController,
        startDestination = NavRoutes.AUTH,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(animDuration)
            ) + fadeIn(animationSpec = tween(animDuration))
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(animDuration)
            ) + fadeOut(animationSpec = tween(animDuration))
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(animDuration)
            ) + fadeIn(animationSpec = tween(animDuration))
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(animDuration)
            ) + fadeOut(animationSpec = tween(animDuration))
        }
    ) {
        composable(NavRoutes.AUTH) {
            AuthScreen(
                viewModel = viewModel,
                onAuthSuccess = {
                    navController.navigate(NavRoutes.REAGENT_PICKER) {
                        popUpTo(NavRoutes.AUTH) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.REAGENT_PICKER) {
            ReagentPickerScreen(
                viewModel = viewModel,
                onReagentSelected = {
                    navController.navigate(NavRoutes.CAMERA_SCANNER)
                },
                onViewHistory = {
                    navController.navigate(NavRoutes.HISTORY)
                }
            )
        }

        composable(NavRoutes.CAMERA_SCANNER) {
            CameraScannerScreen(
                viewModel = viewModel,
                onAnalysisComplete = {
                    navController.navigate(NavRoutes.SEIZURE_DOSSIER) {
                        popUpTo(NavRoutes.CAMERA_SCANNER) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.SEIZURE_DOSSIER) {
            SeizureDossierScreen(
                viewModel = viewModel,
                onExportPdf = { /* handled internally by ViewModel */ },
                onNewTest = {
                    navController.navigate(NavRoutes.REAGENT_PICKER) {
                        popUpTo(NavRoutes.REAGENT_PICKER) { inclusive = true }
                    }
                },
                onViewHistory = {
                    navController.navigate(NavRoutes.HISTORY)
                }
            )
        }

        composable(NavRoutes.HISTORY) {
            HistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
