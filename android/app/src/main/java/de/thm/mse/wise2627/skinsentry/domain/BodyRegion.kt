package de.thm.mse.wise2627.skinsentry.domain

import kotlinx.serialization.Serializable

/**
 * Körperregion der Hautstelle. Einmal hier festgelegt; wird vom Prüfablauf (#16), von der
 * Hautstelle (#14) und der Vorauswahl (#23) gemeinsam verwendet. Reihenfolge = Anzeigereihenfolge.
 */
@Serializable
enum class BodyRegion {
    HEAD_FACE,
    NECK,
    CHEST,
    ABDOMEN,
    UPPER_BACK,
    LOWER_BACK,
    BUTTOCKS,
    LEFT_UPPER_ARM,
    RIGHT_UPPER_ARM,
    LEFT_FOREARM,
    RIGHT_FOREARM,
    LEFT_HAND,
    RIGHT_HAND,
    LEFT_THIGH,
    RIGHT_THIGH,
    LEFT_LOWER_LEG,
    RIGHT_LOWER_LEG,
    LEFT_FOOT,
    RIGHT_FOOT,
}
