package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import de.thm.mse.wise2627.skinsentry.ui.quality.QualityCheckScreen
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.ui.camera.CameraScreen
import de.thm.mse.wise2627.skinsentry.ui.home.HomeScreen
import de.thm.mse.wise2627.skinsentry.ui.placeholder.PlaceholderScreen

/**
 * ViewModel des Prüfablaufs auf Ebene des [CheckGraph]: in jedem Schritt aufrufbar, dieselbe
 * Instanz bis der Graph vom Back-Stack entfernt wird.
 */
@Composable
fun checkFlowViewModel(
    navController: NavHostController,
    entry: NavBackStackEntry,
): CheckFlowViewModel {
    val graphEntry = remember(entry) { navController.getBackStackEntry<CheckGraph>() }
    return viewModel(graphEntry)
}

/**
 * Führt [block] nur aus, solange dieser Eintrag oben und aktiv ist. Ein zweiter Tipp während des
 * Seitenwechsels (Doppeltipp) wird verworfen; so landet kein Ziel doppelt auf dem Back-Stack und
 * der Zurück-Pfeil entfernt nie die Startseite.
 */
private fun NavBackStackEntry.ifResumed(block: () -> Unit) {
    if (lifecycle.currentState == Lifecycle.State.RESUMED) block()
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = Home, modifier = modifier) {
        composable<Home> { entry ->
            HomeScreen(
                onStartCheck = {
                    entry.ifResumed {
                        navController.navigate(CheckGraph) { launchSingleTop = true }
                    }
                },
            )
        }
        navigation<CheckGraph>(startDestination = CheckEligibility) {
            composable<CheckEligibility> { entry ->
                PlaceholderScreen(
                    title = stringResource(R.string.check_eligibility_title),
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                    actionLabel = stringResource(R.string.action_next),
                    onAction = { entry.ifResumed { navController.navigate(CheckCamera) } },
                )
            }
            composable<CheckCamera> { entry ->
                val checkFlowViewModel = checkFlowViewModel(navController, entry)

                CameraScreen(
                    onBack = {
                        entry.ifResumed {
                            navController.popBackStack()
                        }
                    },
                    onPhotoCaptured = { photoFile ->
                        if (
                            navController.currentBackStackEntry == entry &&
                            entry.lifecycle.currentState == Lifecycle.State.RESUMED
                        ) {
                            checkFlowViewModel.setCapturedPhoto(photoFile)
                            navController.navigate(CheckQuality)
                        } else {
                            photoFile.delete()
                        }
                    },
                )
            }
            composable<CheckQuality> { entry ->
                val checkFlowViewModel = checkFlowViewModel(navController, entry)
                val capturedPhoto by checkFlowViewModel.capturedPhoto.collectAsState()

                QualityCheckScreen(
                    photoFile = capturedPhoto,
                    onRetry = {
                        entry.ifResumed {
                            navController.popBackStack()
                        }
                    },
                    onContinue = {
                        entry.ifResumed {
                            navController.navigate(CheckResult)
                        }
                    },
                )
            }
            composable<CheckResult> { entry ->
                PlaceholderScreen(
                    title = stringResource(R.string.check_result_title),
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                    actionLabel = stringResource(R.string.action_done),
                    onAction = {
                        entry.ifResumed {
                            navController.popBackStack(route = CheckGraph, inclusive = true)
                        }
                    },
                )
            }
        }
        composable<SkinSpots> {
            PlaceholderScreen(title = stringResource(R.string.skin_spots_title))
        }
    }
}
