package de.thm.mse.wise2627.skinsentry.data

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import de.thm.mse.wise2627.skinsentry.domain.BodyRegion
import de.thm.mse.wise2627.skinsentry.domain.Capture
import de.thm.mse.wise2627.skinsentry.domain.RiskLevel
import de.thm.mse.wise2627.skinsentry.domain.SkinSpot
import java.time.Instant

/*
 * Tabellen und ihre Übersetzung in die Domain-Typen. Zeitpunkte liegen als Millisekunden seit
 * 1970 vor, Enums unter ihrem Namen: Umbenennen eines Eintrags braucht eine Migration.
 */

@Entity(tableName = "skin_spots")
data class SkinSpotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val name: String?,
    val region: BodyRegion,
    val createdAt: Long,
)

@Entity(
    tableName = "captures",
    foreignKeys = [
        ForeignKey(
            entity = SkinSpotEntity::class,
            parentColumns = ["id"],
            childColumns = ["spotId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("spotId")],
)
data class CaptureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val spotId: Long,
    val takenAt: Long,
    val riskLevel: RiskLevel,
    val photoPath: String,
)

fun SkinSpot.toEntity() = SkinSpotEntity(id, name, region, createdAt.toEpochMilli())

fun SkinSpotEntity.toDomain() = SkinSpot(id, name, region, Instant.ofEpochMilli(createdAt))

fun Capture.toEntity() =
    CaptureEntity(id, spotId, takenAt.toEpochMilli(), riskLevel, photoPath)

fun CaptureEntity.toDomain() =
    Capture(id, spotId, Instant.ofEpochMilli(takenAt), riskLevel, photoPath)
