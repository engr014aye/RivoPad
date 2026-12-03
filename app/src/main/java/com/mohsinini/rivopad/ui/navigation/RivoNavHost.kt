package com.mohsinini.rivopad.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mohsinini.rivopad.AppContainer
import com.mohsinini.rivopad.ui.components.RivoMotion
import com.mohsinini.rivopad.ui.editor.EditorScreen
import com.mohsinini.rivopad.ui.editor.EditorViewModel
import com.mohsinini.rivopad.ui.home.HomeScreen
import com.mohsinini.rivopad.ui.home.HomeViewModel
import com.mohsinini.rivopad.ui.settings.SettingsScreen
import com.mohsinini.rivopad.ui.settings.SettingsViewModel
import com.mohsinini.rivopad.ui.trash.TrashScreen
import com.mohsinini.rivopad.ui.trash.TrashViewModel

object RivoRoutes {
    const val HOME = "home"
    const val EDITOR = "editor?noteId={noteId}&checklist={checklist}"
    const val TRASH = "trash"
    const val SETTINGS = "settings"

    fun editor(noteId: Long = 0L, startAsChecklist: Boolean = false): String =
        "editor?noteId=$noteId&checklist=$startAsChecklist"
}

@Composable
fun RivoNavHost(appContainer: AppContainer) {
    val navController = rememberNavController()

    fun NavBackStackEntry?.isResumed(): Boolean =
        this?.lifecycle?.currentState == Lifecycle.State.RESUMED

    NavHost(
        navController = navController,
        startDestination = RivoRoutes.HOME,
        enterTransition = {
            slideInHorizontally(animationSpec = RivoMotion.offsetBouncySpring) { it / 5 } +
                fadeIn(animationSpec = RivoMotion.floatBouncySpring) +
                scaleIn(initialScale = 0.96f, animationSpec = RivoMotion.floatBouncySpring)
        },
        exitTransition = {
            fadeOut(animationSpec = RivoMotion.floatBouncySpring) +
                scaleOut(targetScale = 0.97f, animationSpec = RivoMotion.floatBouncySpring)
        },
        popEnterTransition = {
            fadeIn(animationSpec = RivoMotion.floatBouncySpring) +
                scaleIn(initialScale = 0.97f, animationSpec = RivoMotion.floatBouncySpring)
        },
        popExitTransition = {
            slideOutHorizontally(animationSpec = RivoMotion.offsetBouncySpring) { it / 5 } +
                fadeOut(animationSpec = RivoMotion.floatBouncySpring)
        }
    ) {
        composable(RivoRoutes.HOME) { backStackEntry ->
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(
                    noteRepository = appContainer.noteRepository,
                    preferencesRepository = appContainer.preferencesRepository
                )
            )
            HomeScreen(
                viewModel = viewModel,
                onOpenNote = { noteId ->
                    if (backStackEntry.isResumed()) {
                        navController.navigate(RivoRoutes.editor(noteId = noteId))
                    }
                },
                onCreateNote = { asChecklist ->
                    if (backStackEntry.isResumed()) {
                        navController.navigate(RivoRoutes.editor(noteId = 0L, startAsChecklist = asChecklist))
                    }
                },
                onOpenTrash = {
                    if (backStackEntry.isResumed()) {
                        navController.navigate(RivoRoutes.TRASH)
                    }
                },
                onOpenSettings = {
                    if (backStackEntry.isResumed()) {
                        navController.navigate(RivoRoutes.SETTINGS)
                    }
                }
            )
        }

        composable(
            route = RivoRoutes.EDITOR,
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
                navArgument("checklist") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: 0L
            val startAsChecklist = backStackEntry.arguments?.getBoolean("checklist") ?: false
            val viewModel: EditorViewModel = viewModel(
                factory = EditorViewModel.Factory(
                    noteId = noteId,
                    startAsChecklist = startAsChecklist,
                    noteRepository = appContainer.noteRepository
                )
            )
            EditorScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    if (backStackEntry.isResumed()) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(RivoRoutes.TRASH) { backStackEntry ->
            val viewModel: TrashViewModel = viewModel(
                factory = TrashViewModel.Factory(appContainer.noteRepository)
            )
            TrashScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    if (backStackEntry.isResumed()) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(RivoRoutes.SETTINGS) { backStackEntry ->
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.Factory(
                    noteRepository = appContainer.noteRepository,
                    preferencesRepository = appContainer.preferencesRepository
                )
            )
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    if (backStackEntry.isResumed()) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}
