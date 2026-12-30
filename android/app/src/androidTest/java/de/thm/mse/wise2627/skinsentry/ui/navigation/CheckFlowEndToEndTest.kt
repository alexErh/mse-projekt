package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.data.DummyRiskClassifier
import de.thm.mse.wise2627.skinsentry.data.FilePhotoStore
import de.thm.mse.wise2627.skinsentry.data.PhotoCache
import de.thm.mse.wise2627.skinsentry.data.RoomSkinSpotRepository
import de.thm.mse.wise2627.skinsentry.data.SkinSentryDatabase
import de.thm.mse.wise2627.skinsentry.domain.ClassificationResult
import de.thm.mse.wise2627.skinsentry.domain.RiskAssessor
import de.thm.mse.wise2627.skinsentry.domain.RiskClassifier
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.domain.SaveNewSkinSpot
import de.thm.mse.wise2627.skinsentry.domain.SkinSpot
import de.thm.mse.wise2627.skinsentry.domain.SkinSpotRepository
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UC-01 mit Dummy-Klassifikator von der Startseite bis zur Datenbank. Nur der Auslöser der Kamera
 * ist ersetzt: Der Test legt ein Testfoto ab und geht weiter wie die Kameraseite.
 */
@RunWith(AndroidJUnit4::class)
class CheckFlowEndToEndTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private fun str(id: Int) = context.getString(id)

    private val filesDir = File(context.cacheDir, "e2e-files")
    private val classifier = CountingClassifier(DummyRiskClassifier())
    private lateinit var database: SkinSentryDatabase
    private lateinit var repository: SkinSpotRepository
    private lateinit var navController: NavHostController

    /** Zählt die Aufrufe, damit sich „nie eingestuft“ prüfen lässt. */
    private class CountingClassifier(val dummy: DummyRiskClassifier) : RiskClassifier {
        var calls = 0
        override suspend fun classify(image: File): ClassificationResult {
            calls++
            return dummy.classify(image)
        }
    }

    @Before
    fun setUp() {
        context.deleteDatabase(DB_NAME)
        PhotoCache.clear(context.cacheDir)
        database = SkinSentryDatabase.create(context, DB_NAME)
        repository = RoomSkinSpotRepository(database.skinSpotDao())
        composeRule.setContent {
            navController = rememberNavController()
            SkinSentryTheme {
                AppNavHost(
                    skinSpotRepository = repository,
                    saveNewSkinSpot = SaveNewSkinSpot(repository, FilePhotoStore(filesDir)),
                    riskAssessor = RiskAssessor(classifier),
                    navController = navController,
                )
            }
        }
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(DB_NAME)
        filesDir.deleteRecursively()
        PhotoCache.clear(context.cacheDir)
    }

    private fun click(textRes: Int) {
        composeRule.onNodeWithText(str(textRes)).performClick()
        composeRule.waitForIdle()
    }

    /** Optionen liegen in einer scrollbaren Liste, „Weiter“ fest darunter. */
    private fun chooseAndNext(labelRes: Int) {
        composeRule.onNodeWithText(str(labelRes)).performScrollTo().performClick()
        click(R.string.action_next)
    }

    private fun waitForText(textRes: Int) = composeRule.waitUntil(TIMEOUT_MS) {
        composeRule.onAllNodes(hasText(str(textRes))).fetchSemanticsNodes().isNotEmpty()
    }

    private fun checkFlow(): CheckFlowViewModel {
        lateinit var viewModel: CheckFlowViewModel
        composeRule.runOnUiThread {
            viewModel = ViewModelProvider(navController.getBackStackEntry<CheckGraph>())[CheckFlowViewModel::class.java]
        }
        return viewModel
    }

    private inline fun <reified T : Any> onBackStack(): Boolean {
        var found = false
        composeRule.runOnUiThread {
            found = navController.currentBackStack.value.any { it.destination.hasRoute<T>() }
        }
        return found
    }

    private fun toCamera() {
        click(R.string.home_start_check)
        chooseAndNext(R.string.region_left_forearm)
        chooseAndNext(R.string.age_adult)
        chooseAndNext(R.string.skin_type_2)
        chooseAndNext(R.string.skin_area_normal)
        composeRule.onNodeWithText(str(R.string.check_camera_title)).assertIsDisplayed()
    }

    /** Wie der Auslöser: Testfoto in den Cache, an den Ablauf übergeben, weiter zur Prüfung. */
    private fun takePhoto(asset: String) {
        val photo = PhotoCache.newFile(context.cacheDir)
        instrumentation.context.assets.open(asset).use { input ->
            photo.outputStream().use { input.copyTo(it) }
        }
        val viewModel = checkFlow()
        composeRule.runOnUiThread {
            viewModel.setCapturedPhoto(photo)
            navController.navigate(CheckQuality)
        }
        composeRule.waitForIdle()
    }

    private fun spots() = runBlocking { repository.observeSpots().first() }

    private fun assertNoResultAndNoEntry() {
        assertEquals(false, onBackStack<CheckResult>())
        assertEquals(emptyList<SkinSpot>(), spots())
    }

    @Test
    fun goodPhotoRunsToSavedSpot() {
        classifier.dummy.result = ClassificationResult.Classified(RiskLevel.MEDIUM)
        toCamera()
        takePhoto(GOOD_PHOTO)

        waitForText(R.string.action_save)
        assertEquals(true, onBackStack<CheckResult>())
        click(R.string.action_save)
        composeRule.onNode(hasText(str(R.string.action_save)) and hasAnyAncestor(isDialog()))
            .performClick()
        waitForText(R.string.skin_spots_title)

        composeRule.onNodeWithText(str(R.string.region_left_forearm)).assertIsDisplayed()
        val spot = spots().single()
        val capture = runBlocking { repository.observeCaptures(spot.id).first() }.single()
        assertEquals(RiskLevel.MEDIUM, capture.riskLevel)
        assertEquals(1, classifier.calls)
    }

    @Test
    fun badPhotoNeverReachesClassifierResultOrDatabase() {
        toCamera()
        takePhoto(DARK_PHOTO)

        waitForText(R.string.quality_check_dark_title)
        assertNoResultAndNoEntry()
        assertEquals(0, classifier.calls)
        assertNull(checkFlow().riskLevel.value)
    }

    @Test
    fun exclusionNeverReachesClassifierResultOrDatabase() {
        click(R.string.home_start_check)
        chooseAndNext(R.string.region_left_forearm)
        chooseAndNext(R.string.age_under_18)

        composeRule.onNodeWithText(str(R.string.check_excluded_title)).assertIsDisplayed()
        assertNoResultAndNoEntry()
        assertEquals(0, classifier.calls)
    }

    @Test
    fun classifierFailureShowsHintAndRetryLeadsToResult() {
        classifier.dummy.result = ClassificationResult.Failed
        toCamera()
        takePhoto(GOOD_PHOTO)

        waitForText(R.string.screening_features_failed_title)
        assertNoResultAndNoEntry()
        assertNull(checkFlow().riskLevel.value)

        classifier.dummy.result = ClassificationResult.Classified(RiskLevel.HIGH)
        click(R.string.quality_check_retry)
        waitForText(R.string.action_save)

        assertEquals(RiskLevel.HIGH, checkFlow().riskLevel.value)
        assertEquals(2, classifier.calls)
    }

    @Test
    fun backFromResultReturnsToCamera() {
        toCamera()
        takePhoto(GOOD_PHOTO)
        waitForText(R.string.action_save)

        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(str(R.string.check_camera_title)).assertIsDisplayed()
        assertEquals(false, onBackStack<CheckQuality>())
    }

    private companion object {
        const val DB_NAME = "skinsentry-e2e-test.db"
        const val GOOD_PHOTO = "quality/ok/1.png"
        const val DARK_PHOTO = "quality/too_dark/1.png"
        const val TIMEOUT_MS = 10_000L
    }
}
