package de.thm.mse.wise2627.skinsentry.domain

import java.time.Instant

/** Beobachtete Hautstelle. [id] 0 steht für „noch nicht gespeichert“. */
data class SkinSpot(
    val id: Long = 0,
    val name: String?,
    val region: BodyRegion,
    val createdAt: Instant,
)
