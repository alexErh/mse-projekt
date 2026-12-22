package de.thm.mse.wise2627.skinsentry.ui.navigation

import de.thm.mse.wise2627.skinsentry.domain.ExclusionReason
import kotlinx.serialization.Serializable

/** Typsichere Routen. Der Prüfablauf ist ein eigener verschachtelter Graph ([CheckGraph]). */
@Serializable
data object Home

@Serializable
data object CheckGraph

/** Schritt 1: Körperstelle. */
@Serializable
data object CheckRegion

/** Schritt 2a: Alter. */
@Serializable
data object CheckAge

/** Schritt 2b: Hauttyp. */
@Serializable
data object CheckSkinType

/** Schritt 2c: Hautbereich. */
@Serializable
data object CheckSkinArea

/** Ungeeignet: vorläufig Platzhalter „Ärztliche Abklärung“; #17 ersetzt den Inhalt. */
@Serializable
data class CheckExcluded(val reason: ExclusionReason)

@Serializable
data object CheckCamera

@Serializable
data object CheckQuality

@Serializable
data object CheckResult

/** Gespeicherte Hautstellen; erreichbar von der Startseite und nach dem Speichern. */
@Serializable
data object SkinSpots
