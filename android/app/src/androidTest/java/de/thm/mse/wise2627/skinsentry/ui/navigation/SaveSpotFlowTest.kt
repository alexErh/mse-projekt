package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.thm.mse.wise2627.skinsentry.R
import de.thm.mse.wise2627.skinsentry.SkinSentryApplication
import de.thm.mse.wise2627.skinsentry.data.DummyRiskClassifier
import de.thm.mse.wise2627.skinsentry.data.FilePhotoStore
import de.thm.mse.wise2627.skinsentry.data.PhotoCache
import de.thm.mse.wise2627.skinsentry.data.RoomSkinSpotRepository
import de.thm.mse.wise2627.skinsentry.data.SkinSentryDatabase
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.Capture
import de.thm.mse.wise2627.skinsentry.domain.RiskAssessor
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.domain.SaveNewSkinSpot
import de.thm.mse.wise2627.skinsentry.domain.SkinSpot
import de.thm.mse.wise2627.skinsentry.domain.SkinSpotRepository
import de.thm.mse.wise2627.skinsentry.ui.theme.SkinSentryTheme
import java.io.File
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Speichern am Ende des Prüfablaufs und alle Abbruchwege gegen echte Datenbank und Dateien. Kamera
 * und Einstufung sind übersprungen: Foto und Stufe setzt der Test direkt im [CheckFlowViewModel].
 */
@RunWith(AndroidJUnit4::class)
class SaveSpotFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun str(id: Int) = context.getString(id)

    private val filesDir = File(context.cacheDir, "save-flow-files")
    private val photoBytes = byteArrayOf(1, 2, 3)
    private lateinit var database: SkinSentryDatabase
    private lateinit var repository: SkinSpotRepository
    private lateinit var navController: NavHostController

    @Before
    fun setUp() {
        context.deleteDatabase(DB_NAME)
        PhotoCache.clear(context.cacheDir)
        openDatabase()
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(DB_NAME)
        filesDir.deleteRecursively()
        PhotoCache.clear(context.cacheDir)
    }

    private fun openDatabase() {
        database = SkinSentryDatabase.create(context, DB_NAME)
        repository = RoomSkinSpotRepository(database.skinSpotDao())
    }

    private fun launchApp(repository: SkinSpotRepository = this.repository) {
        composeRule.setContent {
            navController = rememberNavController()
            SkinSentryTheme {
                AppNavHost(
                    skinSpotRepository = repository,
                    saveNewSkinSpot = SaveNewSkinSpot(repository, FilePhotoStore(filesDir)),
                    riskAssessor = RiskAssessor(DummyRiskClassifier()),
                    navController = navController,
                )
            }
        }
    }

    private fun click(textRes: Int) {
        composeRule.onNodeWithText(str(textRes)).performClick()
        composeRule.waitForIdle()
    }

    private fun chooseAndNext(labelRes: Int) {
        composeRule.onNodeWithText(str(labelRes)).performScrollTo().performClick()
        click(R.string.action_next)
    }

    private fun back() {
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()
    }

    /** Legt ein Foto in den Cache und gibt es dem laufenden Prüfablauf. */
    private fun takePhoto(riskLevel: RiskLevel? = null) {
        val photo = PhotoCache.newFile(context.cacheDir).apply { writeBytes(photoBytes) }
        composeRule.runOnUiThread {
            val graph = navController.getBackStackEntry<CheckGraph>()
            val checkFlow = ViewModelProvider(graph)[CheckFlowViewModel::class.java]
            checkFlow.setCapturedPhoto(photo)
            if (riskLevel != null) checkFlow.setRiskLevel(riskLevel)
        }
        assertEquals(1, cachedPhotos().size)
    }

    private fun toResult() {
        click(R.string.home_start_check)
        chooseAndNext(R.string.region_chest)
        takePhoto(RiskLevel.MEDIUM)
        composeRule.runOnUiThread { navController.navigate(CheckResult) }
        composeRule.waitForIdle()
    }

    private fun openDialog() {
        click(R.string.action_save)
        composeRule.onNodeWithText(str(R.string.save_spot_title)).assertIsDisplayed()
    }

    /** „Speichern“ steht auf Seite und Dialog; gemeint ist der Knopf im Dialog. */
    private fun confirmDialog() {
        composeRule.onNode(
            hasText(str(R.string.action_save)) and
                hasAnyAncestor(isDialog()),
        ).performClick()
    }

    private fun waitForText(textRes: Int) = composeRule.waitUntil(5_000) {
        composeRule.onAllNodes(hasText(str(textRes))).fetchSemanticsNodes().isNotEmpty()
    }

    private fun spots() = runBlocking { repository.observeSpots().first() }

    private fun cachedPhotos() =
        context.cacheDir.listFiles { file -> file.name.startsWith("skinsentry_") }!!.toList()

    private fun storedPhotos() =
        File(filesDir, FilePhotoStore.DIRECTORY).listFiles().orEmpty().toList()

    private fun assertNothingLeft() {
        assertEquals(emptyList<SkinSpot>(), spots())
        assertEquals(emptyList<File>(), storedPhotos())
        assertEquals(emptyList<File>(), cachedPhotos())
    }

    @Test
    fun confirmingStoresSpotWithPreselectedRegionAndMovesPhoto() {
        launchApp()
        toResult()
        openDialog()
        composeRule.onNode(hasText(str(R.string.region_chest)) and hasAnyAncestor(isDialog()))
            .assertIsDisplayed()
        composeRule.onNode(hasSetTextAction() and hasText(str(R.string.save_spot_name)))
            .performTextInput("Leberfleck")
        confirmDialog()
        waitForText(R.string.skin_spots_title)

        composeRule.onNodeWithText("Leberfleck", substring = true).assertIsDisplayed()
        val spot = spots().single()
        assertEquals(BodyRegion.CHEST, spot.region)
        assertEquals("Leberfleck", spot.name)
        val capture = runBlocking { repository.observeCaptures(spot.id).first() }.single()
        assertEquals(RiskLevel.MEDIUM, capture.riskLevel)
        assertArrayEquals(photoBytes, File(filesDir, capture.photoPath).readBytes())
        assertEquals(emptyList<File>(), cachedPhotos())

        back()
        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
        composeRule.runOnUiThread {
            assertFalse(navController.currentBackStack.value.any { it.destination.hasRoute<CheckGraph>() })
        }
    }

    @Test
    fun regionCanBeChangedAndNameStaysOptional() {
        launchApp()
        toResult()
        openDialog()
        composeRule.onNode(hasText(str(R.string.region_chest)) and hasAnyAncestor(isDialog()))
            .performClick()
        composeRule.onNodeWithText(str(R.string.region_neck)).performClick()
        confirmDialog()
        waitForText(R.string.skin_spots_title)

        val spot = spots().single()
        assertEquals(BodyRegion.NECK, spot.region)
        assertEquals(null, spot.name)
    }

    @Test
    fun cancellingDialogAndGoingBackLeavesNothing() {
        launchApp()
        toResult()
        openDialog()
        click(R.string.action_cancel)
        assertEquals(emptyList<SkinSpot>(), spots())

        repeat(3) { back() } // Ergebnis, Alter, Region
        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
        assertNothingLeft()
    }

    @Test
    fun finishingWithoutSavingGoesHomeAndLeavesNothing() {
        launchApp()
        toResult()
        click(R.string.action_finish_without_saving)

        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
        composeRule.runOnUiThread {
            assertFalse(navController.currentBackStack.value.any { it.destination.hasRoute<CheckGraph>() })
        }
        assertNothingLeft()
    }

    @Test
    fun closingTheAppOnResultLeavesNothing() {
        launchApp()
        toResult()

        composeRule.activityRule.scenario.close()

        assertNothingLeft()
    }

    /** Nach einem harten Ende räumt erst der nächste App-Start auf. */
    @Test
    fun appStartRemovesPhotoOfKilledProcess() {
        PhotoCache.newFile(context.cacheDir).writeBytes(photoBytes)

        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            (context.applicationContext as SkinSentryApplication).onCreate()
        }

        assertNothingLeft()
    }

    @Test
    fun exclusionAfterPhotoLeavesNothing() {
        launchApp()
        click(R.string.home_start_check)
        chooseAndNext(R.string.region_chest)
        chooseAndNext(R.string.age_adult)
        chooseAndNext(R.string.skin_type_3)
        takePhoto()
        chooseAndNext(R.string.skin_area_nail)

        composeRule.onNodeWithText(str(R.string.check_excluded_title)).assertIsDisplayed()
        assertNothingLeft()
    }

    @Test
    fun saveErrorKeepsDialogForRetryAndLeavesNothingAfterwards() {
        var fail = true
        val real = repository
        launchApp(
            object : SkinSpotRepository by real {
                override suspend fun saveSpotWithCapture(spot: SkinSpot, capture: Capture): Long {
                    if (fail) throw IOException("voll")
                    return real.saveSpotWithCapture(spot, capture)
                }
            },
        )
        toResult()
        openDialog()
        confirmDialog()
        waitForText(R.string.save_spot_error)
        assertEquals(emptyList<SkinSpot>(), spots())
        assertEquals(emptyList<File>(), storedPhotos())

        fail = false
        confirmDialog()
        waitForText(R.string.skin_spots_title)
        assertEquals(1, spots().size)
        assertEquals(emptyList<File>(), cachedPhotos())
    }

    @Test
    fun abortAfterSaveErrorLeavesNothing() {
        val real = repository
        launchApp(
            object : SkinSpotRepository by real {
                override suspend fun saveSpotWithCapture(spot: SkinSpot, capture: Capture): Long =
                    throw IOException("voll")
            },
        )
        toResult()
        openDialog()
        confirmDialog()
        waitForText(R.string.save_spot_error)
        click(R.string.action_cancel)
        repeat(3) { back() }

        composeRule.onNodeWithText(str(R.string.home_title)).assertIsDisplayed()
        assertNothingLeft()
    }

    @Test
    fun savedSpotIsListedAfterRestart() {
        val photo = PhotoCache.newFile(context.cacheDir).apply { writeBytes(photoBytes) }
        runBlocking {
            SaveNewSkinSpot(repository, FilePhotoStore(filesDir))(
                BodyRegion.NECK, "Leberfleck", RiskLevel.LOW, photo, Instant.now(),
            )
        }
        database.close()
        openDatabase()

        launchApp()
        click(R.string.home_skin_spots)
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodes(hasText("Leberfleck", substring = true))
                .fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals("Leberfleck", spots().single().name)
    }

    private companion object {
        const val DB_NAME = "skinsentry-save-flow-test.db"
    }
}
