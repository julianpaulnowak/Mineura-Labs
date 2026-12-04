package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MineuraDao {
  @Transaction
  @Query("SELECT * FROM palaces ORDER BY sortOrder ASC, createdAt ASC")
  fun observePalacesWithStations(): Flow<List<PalaceWithStations>>

  @Query("SELECT * FROM recall_sessions ORDER BY completedAt DESC LIMIT 20")
  fun observeRecentSessions(): Flow<List<RecallSessionEntity>>

  @Query("SELECT COUNT(*) FROM palaces")
  suspend fun getPalaceCount(): Int

  @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM palaces")
  suspend fun getMaxPalaceSortOrder(): Int

  @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM stations WHERE palaceId = :palaceId")
  suspend fun getMaxStationSortOrder(palaceId: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPalace(palace: PalaceEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPalaces(palaces: List<PalaceEntity>)

  @Query("DELETE FROM palaces WHERE id = :palaceId")
  suspend fun deletePalaceById(palaceId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStation(station: StationEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStations(stations: List<StationEntity>)

  @Query("DELETE FROM stations WHERE id = :stationId")
  suspend fun deleteStationById(stationId: String)

  @Query("SELECT * FROM stations WHERE palaceId = :palaceId ORDER BY sortOrder ASC")
  suspend fun getStationsForPalaceOnce(palaceId: String): List<StationEntity>

  @Query(
    """
    UPDATE stations
    SET masteryLevel = :masteryLevel,
        recallCount = recallCount + 1,
        lastReviewedAt = :reviewedAt
    WHERE id = :stationId
    """
  )
  suspend fun recordStationReview(stationId: String, masteryLevel: Int, reviewedAt: Long)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSession(session: RecallSessionEntity)

  @Query("DELETE FROM stations")
  suspend fun clearAllStations()

  @Query("DELETE FROM palaces")
  suspend fun clearAllPalaces()

  @Transaction
  suspend fun replacePalacesAndStations(
    palaces: List<PalaceEntity>,
    stations: List<StationEntity>
  ) {
    clearAllStations()
    clearAllPalaces()
    upsertPalaces(palaces)
    upsertStations(stations)
  }
}
