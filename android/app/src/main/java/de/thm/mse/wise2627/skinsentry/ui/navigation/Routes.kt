package de.thm.mse.wise2627.skinsentry.ui.navigation

import kotlinx.serialization.Serializable

/** Typsichere Routen. Der Prüfablauf ist ein eigener verschachtelter Graph ([CheckGraph]). */
@Serializable
data object Home

@Serializable
data object CheckGraph

@Serializable
data object CheckEligibility

@Serializable
data object CheckCamera

@Serializable
data object CheckQuality

@Serializable
data object CheckResult

/** Nur als Route vorhanden; Einstieg über die Oberfläche folgt mit #23 bzw. M3. */
@Serializable
data object SkinSpots
