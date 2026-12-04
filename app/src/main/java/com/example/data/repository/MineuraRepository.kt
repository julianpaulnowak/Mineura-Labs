package com.example.data.repository

import com.example.data.backup.MineuraBackupCodec
import com.example.data.backup.MineuraBackupDto
import com.example.data.backup.PalaceBackupDto
import com.example.data.backup.StationBackupDto
import com.example.data.local.MineuraDao
import com.example.data.local.PalaceEntity
import com.example.data.local.PalaceWithStations
import com.example.data.local.RecallSessionEntity
import com.example.data.local.StationEntity
import com.example.data.model.ArtVariant
import com.example.data.model.BackdropTheme
import com.example.data.model.ExamplePalaceTemplate
import com.example.data.model.RecallGrade
import com.example.data.model.SensoryAnchor
import com.example.data.model.WalkMode
import com.example.data.preferences.UserPrefsStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class MineuraRepository(
  private val dao: MineuraDao,
  private val prefs: UserPrefsStore
) {
  val palacesWithStations: Flow<List<PalaceWithStations>> = dao.observePalacesWithStations()
  val recentSessions: Flow<List<RecallSessionEntity>> = dao.observeRecentSessions()
  val activePalaceId: Flow<String?> = prefs.activePalaceId
  val hasCompletedTour: Flow<Boolean> = prefs.hasCompletedTour
  val timedWalkSeconds: Flow<Int> = prefs.timedWalkSeconds
  val prefersRouteMap: Flow<Boolean> = prefs.prefersRouteMap
  val backdropTheme: Flow<BackdropTheme> = prefs.backdropTheme
  val walkStreakCount: Flow<Int> = prefs.walkStreakCount

  suspend fun ensureSeedData() {
    if (dao.getPalaceCount() == 0) {
      val defaultPalaceId = "palace-default"
      val defaultPalace = PalaceEntity(
        id = defaultPalaceId,
        name = "Main Palace",
        description = "Your primary memory palace saved locally on this device.",
        artVariant = ArtVariant.PALACE.key,
        sortOrder = 0
      )
      val starterStations = listOf(
        StationEntity(
          id = "s-1",
          palaceId = defaultPalaceId,
          sortOrder = 0,
          place = "1. Grand Entrance",
          cue = "A golden archway opens into a calm, well-lit hall with numbered markers.",
          content = "What if it all had a place? Every station holds one clear idea linked to a vivid scene.",
          sensoryAnchor = SensoryAnchor.VISUAL.key,
          masteryLevel = 1
        ),
        StationEntity(
          id = "s-2",
          palaceId = defaultPalaceId,
          sortOrder = 1,
          place = "2. Winding Staircase",
          cue = "Each step lights up as you move forward one station at a time.",
          content = "Guided walk: Picture the scene first, then reveal the stored memory to test recall.",
          sensoryAnchor = SensoryAnchor.MOTION.key,
          masteryLevel = 1
        )
      )
      dao.upsertPalace(defaultPalace)
      dao.upsertStations(starterStations)
      prefs.setActivePalaceId(defaultPalaceId)
    }
  }

  suspend fun selectPalace(palaceId: String) {
    prefs.setActivePalaceId(palaceId)
  }

  suspend fun setTourCompleted(completed: Boolean) {
    prefs.setHasCompletedTour(completed)
  }

  suspend fun setTimedWalkSeconds(seconds: Int) {
    prefs.setTimedWalkSeconds(seconds)
  }

  suspend fun setPrefersRouteMap(prefersMap: Boolean) {
    prefs.setPrefersRouteMap(prefersMap)
  }

  suspend fun setBackdropTheme(theme: BackdropTheme) {
    prefs.setBackdropTheme(theme)
  }

  suspend fun createPalace(
    name: String,
    description: String,
    artVariant: ArtVariant
  ): String {
    val id = "palace-${UUID.randomUUID().toString().take(8)}"
    val nextSort = dao.getMaxPalaceSortOrder() + 1
    dao.upsertPalace(
      PalaceEntity(
        id = id,
        name = name.trim(),
        description = description.trim(),
        artVariant = artVariant.key,
        sortOrder = nextSort
      )
    )
    prefs.setActivePalaceId(id)
    return id
  }

  suspend fun updatePalace(palace: PalaceEntity, name: String, description: String, artVariant: ArtVariant) {
    dao.upsertPalace(
      palace.copy(
        name = name.trim(),
        description = description.trim(),
        artVariant = artVariant.key
      )
    )
  }

  suspend fun deletePalace(palaceId: String) {
    dao.deletePalaceById(palaceId)
    val remaining = dao.observePalacesWithStations().first()
    if (remaining.isEmpty()) {
      ensureSeedData()
    } else {
      prefs.setActivePalaceId(remaining.first().palace.id)
    }
  }

  suspend fun saveStation(
    palaceId: String,
    existingStation: StationEntity?,
    place: String,
    cue: String,
    content: String,
    imageUrl: String,
    sensoryAnchor: SensoryAnchor
  ) {
    if (existingStation != null) {
      dao.upsertStation(
        existingStation.copy(
          place = place.trim(),
          cue = cue.trim(),
          content = content.trim(),
          imageUrl = imageUrl.trim(),
          sensoryAnchor = sensoryAnchor.key
        )
      )
    } else {
      val nextOrder = dao.getMaxStationSortOrder(palaceId) + 1
      dao.upsertStation(
        StationEntity(
          id = "st-${UUID.randomUUID().toString().take(8)}",
          palaceId = palaceId,
          sortOrder = nextOrder,
          place = place.trim(),
          cue = cue.trim(),
          content = content.trim(),
          imageUrl = imageUrl.trim(),
          sensoryAnchor = sensoryAnchor.key
        )
      )
    }
  }

  suspend fun deleteStation(stationId: String, palaceId: String) {
    dao.deleteStationById(stationId)
    val remaining = dao.getStationsForPalaceOnce(palaceId)
    val reindexed = remaining.mapIndexed { index, station ->
      station.copy(sortOrder = index)
    }
    dao.upsertStations(reindexed)
  }

  suspend fun moveStation(palaceId: String, stationId: String, direction: Int) {
    val stations = dao.getStationsForPalaceOnce(palaceId).toMutableList()
    val currentIndex = stations.indexOfFirst { it.id == stationId }
    if (currentIndex == -1) return
    val targetIndex = currentIndex + direction
    if (targetIndex !in stations.indices) return
    val item = stations.removeAt(currentIndex)
    stations.add(targetIndex, item)
    val updated = stations.mapIndexed { idx, s -> s.copy(sortOrder = idx) }
    dao.upsertStations(updated)
  }

  suspend fun loadTemplate(template: ExamplePalaceTemplate): String {
    val id = "palace-${UUID.randomUUID().toString().take(8)}"
    val nextSort = dao.getMaxPalaceSortOrder() + 1
    val palace = PalaceEntity(
      id = id,
      name = template.palaceName,
      description = template.palaceDesc,
      artVariant = template.artVariant.key,
      sortOrder = nextSort
    )
    val stations = template.stations.mapIndexed { index, s ->
      StationEntity(
        id = "st-${UUID.randomUUID().toString().take(8)}",
        palaceId = id,
        sortOrder = index,
        place = s.place,
        cue = s.cue,
        content = s.content,
        sensoryAnchor = s.sensoryAnchor.key
      )
    }
    dao.upsertPalace(palace)
    dao.upsertStations(stations)
    prefs.setActivePalaceId(id)
    return id
  }

  suspend fun gradeStationRecall(station: StationEntity, grade: RecallGrade) {
    val updatedLevel = (station.masteryLevel + grade.delta).coerceIn(0, 5)
    dao.recordStationReview(
      stationId = station.id,
      masteryLevel = updatedLevel,
      reviewedAt = System.currentTimeMillis()
    )
  }

  suspend fun saveRecallSession(
    palaceId: String,
    palaceName: String,
    totalStations: Int,
    recalledCount: Int,
    mode: WalkMode
  ) {
    dao.insertSession(
      RecallSessionEntity(
        id = "sess-${UUID.randomUUID().toString().take(8)}",
        palaceId = palaceId,
        palaceName = palaceName,
        totalStations = totalStations,
        recalledCount = recalledCount,
        mode = mode.label
      )
    )
    val todayEpochDay = System.currentTimeMillis() / 86_400_000L
    prefs.recordWalkDay(todayEpochDay)
  }

  suspend fun exportToJson(): String {
    val all = dao.observePalacesWithStations().first()
    val currentActive = prefs.activePalaceId.first()
    val dto = MineuraBackupDto(
      activePage = "studio",
      activePalaceId = currentActive ?: all.firstOrNull()?.palace?.id,
      palaces = all.map { entry ->
        PalaceBackupDto(
          id = entry.palace.id,
          name = entry.palace.name,
          description = entry.palace.description,
          artVariant = entry.palace.artVariant,
          stations = entry.orderedStations.map { st ->
            StationBackupDto(
              id = st.id,
              place = st.place,
              cue = st.cue,
              content = st.content,
              imageUrl = st.imageUrl,
              sensoryAnchor = st.sensoryAnchor,
              masteryLevel = st.masteryLevel
            )
          }
        )
      }
    )
    return MineuraBackupCodec.encode(dto)
  }

  suspend fun importFromJson(rawJson: String, replaceExisting: Boolean): Result<Int> {
    val decoded = MineuraBackupCodec.decode(rawJson)
      ?: return Result.failure(IllegalArgumentException("Could not read Mineura JSON backup."))

    val startSort = if (replaceExisting) 0 else dao.getMaxPalaceSortOrder() + 1
    val importedPalaces = mutableListOf<PalaceEntity>()
    val importedStations = mutableListOf<StationEntity>()

    decoded.palaces.forEachIndexed { pIndex, pDto ->
      val pId = if (replaceExisting) pDto.id else "palace-${UUID.randomUUID().toString().take(8)}"
      importedPalaces += PalaceEntity(
        id = pId,
        name = pDto.name.ifBlank { "Imported Palace" },
        description = pDto.description,
        artVariant = ArtVariant.fromKey(pDto.artVariant).key,
        sortOrder = startSort + pIndex
      )
      pDto.stations.forEachIndexed { sIndex, sDto ->
        importedStations += StationEntity(
          id = if (replaceExisting) sDto.id else "st-${UUID.randomUUID().toString().take(8)}",
          palaceId = pId,
          sortOrder = sIndex,
          place = sDto.place,
          cue = sDto.cue,
          content = sDto.content,
          imageUrl = sDto.imageUrl,
          sensoryAnchor = SensoryAnchor.fromKey(sDto.sensoryAnchor).key,
          masteryLevel = sDto.masteryLevel.coerceIn(0, 5)
        )
      }
    }

    if (replaceExisting) {
      dao.replacePalacesAndStations(importedPalaces, importedStations)
    } else {
      dao.upsertPalaces(importedPalaces)
      dao.upsertStations(importedStations)
    }

    val targetActive = importedPalaces.firstOrNull { it.id == decoded.activePalaceId }?.id
      ?: importedPalaces.firstOrNull()?.id
    if (targetActive != null) {
      prefs.setActivePalaceId(targetActive)
    }

    return Result.success(importedPalaces.size)
  }
}
