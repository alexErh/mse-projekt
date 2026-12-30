package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import de.thm.mse.wise2627.skinsentry.domain.quality.ImageQualityResult
import de.thm.mse.wise2627.skinsentry.ui.quality.QualityCheckScreen
import de.thm.mse.wise2627.skinsentry.ui.quality.QualityCheckUiState
import de.thm.mse.wise2627.skinsentry.ui.quality.QualityCheckViewModel
import de.thm.mse.wise2627.skinsentry.ui.quality.RiskAssessmentUiState
import de.thm.mse.wise2627.skinsentry.ui.quality.RiskAssessmentViewModel
import de.thm.mse.wise2627.skinsentry.domain.EligibilityRules
import de.thm.mse.wise2627.skinsentry.domain.RiskAssessor
import de.thm.mse.wise2627.skinsentry.domain.SaveNewSkinSpot
import de.thm.mse.wise2627.skinsentry.domain.SkinSpotRepository
import de.thm.mse.wise2627.skinsentry.ui.camera.CameraScreen
import de.thm.mse.wise2627.skinsentry.ui.check.AgeStep
import de.thm.mse.wise2627.skinsentry.ui.check.ExcludedScreen
import de.thm.mse.wise2627.skinsentry.ui.check.RegionStep
import de.thm.mse.wise2627.skinsentry.ui.check.SkinAreaStep
import de.thm.mse.wise2627.skinsentry.ui.check.SkinTypeStep
import de.thm.mse.wise2627.skinsentry.ui.home.HomeScreen
import de.thm.mse.wise2627.skinsentry.ui.result.ResultScreen
import de.thm.mse.wise2627.skinsentry.ui.save.SaveSpotDialog
import de.thm.mse.wise2627.skinsentry.ui.save.SaveSpotUiState
import de.thm.mse.wise2627.skinsentry.ui.save.SaveSpotViewModel
import de.thm.mse.wise2627.skinsentry.ui.spots.SkinSpotsScreen
import de.thm.mse.wise2627.skinsentry.ui.spots.SkinSpotsViewModel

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
    skinSpotRepository: SkinSpotRepository,
    saveNewSkinSpot: SaveNewSkinSpot,
    riskAssessor: RiskAssessor,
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
                onOpenSkinSpots = { entry.ifResumed { navController.navigate(SkinSpots) } },
            )
        }
        navigation<CheckGraph>(startDestination = CheckRegion) {
            composable<CheckRegion> { entry ->
                RegionStep(
                    viewModel = checkFlowViewModel(navController, entry),
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                    onNext = { entry.ifResumed { navController.navigate(CheckAge) } },
                )
            }
            composable<CheckAge> { entry ->
                val viewModel = checkFlowViewModel(navController, entry)
                AgeStep(
                    viewModel = viewModel,
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                    onNext = {
                        entry.ifResumed {
                            val reason = viewModel.age.value?.let(EligibilityRules::ageReason)
                            navController.navigate(
                                if (reason == null) CheckSkinType else CheckExcluded(reason),
                            )
                        }
                    },
                )
            }
            composable<CheckSkinType> { entry ->
                val viewModel = checkFlowViewModel(navController, entry)
                SkinTypeStep(
                    viewModel = viewModel,
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                    onNext = {
                        entry.ifResumed {
                            val reason = viewModel.skinType.value?.let(EligibilityRules::skinTypeReason)
                            navController.navigate(
                                if (reason == null) CheckSkinArea else CheckExcluded(reason),
                            )
                        }
                    },
                )
            }
            composable<CheckSkinArea> { entry ->
                val viewModel = checkFlowViewModel(navController, entry)
                SkinAreaStep(
                    viewModel = viewModel,
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                    onNext = {
                        entry.ifResumed {
                            val reason = viewModel.skinArea.value?.let(EligibilityRules::skinAreaReason)
                            navController.navigate(
                                if (reason == null) CheckCamera else CheckExcluded(reason),
                            )
                        }
                    },
                )
            }
            composable<CheckExcluded> { entry ->
                val viewModel = checkFlowViewModel(navController, entry)
                // Nach der Rückkehr von der Kamera kann schon ein Foto vorliegen.
                LaunchedEffect(viewModel) { viewModel.discardPhoto() }
                ExcludedScreen(
                    reason = entry.toRoute<CheckExcluded>().reason,
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                    onBackHome = {
                        entry.ifResumed {
                            navController.popBackStack(route = CheckGraph, inclusive = true)
                        }
                    },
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
                val qualityViewModel: QualityCheckViewModel = viewModel()
                val quality by qualityViewModel.uiState.collectAsState()
                val assessmentViewModel = viewModel { RiskAssessmentViewModel(riskAssessor) }
                val assessment by assessmentViewModel.uiState.collectAsState()

                // Nur ein Foto, das die Qualitätsprüfung bestanden hat, wird eingestuft.
                fun startAssessment() {
                    if ((quality as? QualityCheckUiState.Checked)?.result != ImageQualityResult.OK) return
                    assessmentViewModel.assess(
                        age = checkFlowViewModel.age.value ?: return,
                        skinType = checkFlowViewModel.skinType.value ?: return,
                        skinArea = checkFlowViewModel.skinArea.value ?: return,
                        photo = capturedPhoto ?: return,
                    )
                }
                LaunchedEffect(quality) { startAssessment() }

                // Nicht über ifResumed: Die Stufe kann schon vor dem Ende des Seitenwechsels vorliegen.
                LaunchedEffect(assessment) {
                    if (navController.currentBackStackEntry != entry) return@LaunchedEffect
                    when (val state = assessment) {
                        is RiskAssessmentUiState.Assessed -> {
                            checkFlowViewModel.setRiskLevel(state.level)
                            // Zurück vom Ergebnis führt zur Kamera, nicht erneut in die Prüfung.
                            navController.navigate(CheckResult) {
                                popUpTo<CheckQuality> { inclusive = true }
                            }
                        }
                        is RiskAssessmentUiState.Unsuitable ->
                            navController.navigate(CheckExcluded(state.reason)) {
                                popUpTo<CheckQuality> { inclusive = true }
                            }
                        else -> Unit
                    }
                }

                QualityCheckScreen(
                    photoFile = capturedPhoto,
                    onRetry = {
                        entry.ifResumed {
                            navController.popBackStack()
                        }
                    },
                    assessment = assessment,
                    onRetryAssessment = { entry.ifResumed { startAssessment() } },
                    qualityViewModel = qualityViewModel,
                )
            }
            composable<CheckResult> { entry ->
                val viewModel = checkFlowViewModel(navController, entry)
                val riskLevel by viewModel.riskLevel.collectAsState()
                var showSaveDialog by rememberSaveable { mutableStateOf(false) }
                val canSave = riskLevel != null

                val region by viewModel.region.collectAsState()
                val photo by viewModel.capturedPhoto.collectAsState()

                // Ohne Einstufung gibt es nichts zu speichern.
                ResultScreen(
                    riskLevel = riskLevel,
                    region = region,
                    takenAt = viewModel.capturedAt,
                    photoFile = photo,
                    onBack = { entry.ifResumed { navController.popBackStack() } },
                    onPrimary = {
                        entry.ifResumed {
                            if (canSave) {
                                showSaveDialog = true
                            } else {
                                navController.popBackStack(route = CheckGraph, inclusive = true)
                            }
                        }
                    },
                    onFinishWithoutSaving = {
                        entry.ifResumed {
                            // Das Cache-Foto löscht CheckFlowViewModel.onCleared mit dem Graphen.
                            navController.popBackStack(route = CheckGraph, inclusive = true)
                        }
                    },
                )
                if (showSaveDialog) {
                    SaveSpotDialogHost(
                        checkFlow = viewModel,
                        saveNewSkinSpot = saveNewSkinSpot,
                        onDismiss = { showSaveDialog = false },
                        onSaved = {
                            navController.navigate(SkinSpots) {
                                popUpTo<CheckGraph> { inclusive = true }
                            }
                        },
                    )
                }
            }
        }
        composable<SkinSpots> { entry ->
            val viewModel = viewModel { SkinSpotsViewModel(skinSpotRepository) }
            val uiState by viewModel.uiState.collectAsState()
            SkinSpotsScreen(
                uiState = uiState,
                onBack = { entry.ifResumed { navController.popBackStack() } },
            )
        }
    }
}

/**
 * Verbindet den Speicherdialog mit den Eingaben des Prüfablaufs. Fehlen Eingaben, etwa nach einem
 * Neustart der App, erscheint er nicht.
 */
@Composable
private fun SaveSpotDialogHost(
    checkFlow: CheckFlowViewModel,
    saveNewSkinSpot: SaveNewSkinSpot,
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
) {
    val viewModel = viewModel { SaveSpotViewModel(saveNewSkinSpot) }
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(state) { if (state == SaveSpotUiState.SAVED) onSaved() }

    val region = checkFlow.region.collectAsState().value ?: return
    val riskLevel = checkFlow.riskLevel.collectAsState().value ?: return
    val photo = checkFlow.capturedPhoto.collectAsState().value ?: return
    val takenAt = checkFlow.capturedAt ?: return
    if (state == SaveSpotUiState.SAVED) return

    SaveSpotDialog(
        initialRegion = region,
        state = state,
        onSave = { chosen, name -> viewModel.save(chosen, name, riskLevel, photo, takenAt) },
        onDismiss = {
            viewModel.clearError()
            onDismiss()
        },
    )
}
