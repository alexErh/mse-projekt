package de.thm.mse.wise2627.skinsentry.domain

import java.time.Instant

/**
 * Aufnahme einer Hautstelle. [photoPath] kommt aus dem [PhotoStore]; [id] und [spotId] 0 stehen
 * für „noch nicht gespeichert“.
 */
data class Capture(
    val id: Long = 0,
    val spotId: Long = 0,
    val takenAt: Instant,
    val riskLevel: RiskLevel,
    val photoPath: String,
)
