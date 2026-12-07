package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import de.thm.mse.wise2627.skinsentry.R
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

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = Home, modifier = modifier) {
        composable<Home> {
            HomeScreen(
                onStartCheck = {
                    navController.navigate(CheckGraph) { launchSingleTop = true }
                },
            )
        }
        navigation<CheckGraph>(startDestination = CheckEligibility) {
            composable<CheckEligibility> {
                PlaceholderScreen(
                    title = stringResource(R.string.check_eligibility_title),
                    onBack = { navController.popBackStack() },
                    actionLabel = stringResource(R.string.action_next),
                    onAction = { navController.navigate(CheckCamera) },
                )
            }
            composable<CheckCamera> {
                PlaceholderScreen(
                    title = stringResource(R.string.check_camera_title),
                    onBack = { navController.popBackStack() },
                    actionLabel = stringResource(R.string.action_next),
                    onAction = { navController.navigate(CheckResult) },
                )
            }
            composable<CheckResult> {
                PlaceholderScreen(
                    title = stringResource(R.string.check_result_title),
                    onBack = { navController.popBackStack() },
                    actionLabel = stringResource(R.string.action_done),
                    onAction = {
                        navController.popBackStack(route = CheckGraph, inclusive = true)
                    },
                )
            }
        }
        composable<SkinSpots> {
            PlaceholderScreen(title = stringResource(R.string.skin_spots_title))
        }
    }
}
