package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "palaces")
data class PalaceEntity(
  @PrimaryKey val id: String,
  val name: String,
  val description: String,
  val artVariant: String = "palace",
  val sortOrder: Int = 0,
  val createdAt: Long = System.currentTimeMillis()
)

@Entity(
  tableName = "stations",
  foreignKeys = [
    ForeignKey(
      entity = PalaceEntity::class,
      parentColumns = ["id"],
      childColumns = ["palaceId"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [Index(value = ["palaceId"])]
)
data class StationEntity(
  @PrimaryKey val id: String,
  val palaceId: String,
  val sortOrder: Int,
  val place: String,
  val cue: String,
  val content: String,
  val imageUrl: String = "",
  val sensoryAnchor: String = "visual",
  val masteryLevel: Int = 0,
  val recallCount: Int = 0,
  val lastReviewedAt: Long = 0L
)

@Entity(tableName = "recall_sessions")
data class RecallSessionEntity(
  @PrimaryKey val id: String,
  val palaceId: String,
  val palaceName: String,
  val totalStations: Int,
  val recalledCount: Int,
  val mode: String,
  val completedAt: Long = System.currentTimeMillis()
)

data class PalaceWithStations(
  @Embedded val palace: PalaceEntity,
  @Relation(
    parentColumn = "id",
    entityColumn = "palaceId"
  )
  val stations: List<StationEntity>
) {
  val orderedStations: List<StationEntity>
    get() = stations.sortedBy { it.sortOrder }
}
