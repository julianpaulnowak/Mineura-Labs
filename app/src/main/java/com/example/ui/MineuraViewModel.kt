package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PalaceEntity
import com.example.data.local.PalaceWithStations
import com.example.data.local.RecallSessionEntity
import com.example.data.local.StationEntity
import com.example.data.model.AppTab
import com.example.data.model.ArtVariant
import com.example.data.model.BackdropTheme
import com.example.data.model.ExamplePalaceTemplate
import com.example.data.model.MineuraCatalog
import com.example.data.model.RecallGrade
import com.example.data.model.SensoryAnchor
import com.example.data.model.StationFilter
import com.example.data.model.WalkMode
import com.example.data.repository.MineuraRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WalkUiState(
  val isActive: Boolean = false,
  val mode: WalkMode = WalkMode.SEQUENTIAL,
  val stations: List<StationEntity> = emptyList(),
  val currentIndex: Int = 0,
  val isRevealed: Boolean = false,
  val gradesByStationId: Map<String, RecallGrade> = emptyMap(),
  val timerDurationSeconds: Int = 15,
  val secondsRemaining: Int = 15,
  val isSessionFinished: Boolean = false
) {
  val currentStation: StationEntity?
    get() = stations.getOrNull(currentIndex)
}

data class MiloGuideState(
  val isBubbleOpen: Boolean = false,
  val hasUnreadPulse: Boolean = true,
  val tourStepIndex: Int? = null,
  val badge: String = "Guide",
  val title: String = "Hey! I’m Milo.",
  val message: String = "Tap 5-Step Tour for a quick walkthrough, or grab a vivid scene spark anytime.",
  val spotlightSectionId: String? = null
)

data class MineuraUiState(
  val palaces: List<PalaceWithStations> = emptyList(),
  val activePalace: PalaceWithStations? = null,
  val recentSessions: List<RecallSessionEntity> = emptyList(),
  val currentTab: AppTab = AppTab.STUDIO,
  val searchQuery: String = "",
  val stationFilter: StationFilter = StationFilter.ALL,
  val showRouteMap: Boolean = false,
  val backdropTheme: BackdropTheme = BackdropTheme.MUSTARD,
  val walkStreak: Int = 0,
  val walkState: WalkUiState = WalkUiState(),
  val miloState: MiloGuideState = MiloGuideState(),
  val snackbarMessage: String? = null
)

private data class LocalScreenState(
  val currentTab: AppTab = AppTab.STUDIO,
  val searchQuery: String = "",
  val stationFilter: StationFilter = StationFilter.ALL,
  val walkState: WalkUiState = WalkUiState(),
  val miloState: MiloGuideState = MiloGuideState(),
  val snackbarMessage: String? = null
)

class MineuraViewModel(
  private val repository: MineuraRepository
) : ViewModel() {

  private val localState = MutableStateFlow(LocalScreenState())
  private var timerJob: Job? = null

  val uiState: StateFlow<MineuraUiState> = combine(
    repository.palacesWithStations,
    repository.activePalaceId,
    repository.recentSessions,
    repository.prefersRouteMap,
    repository.timedWalkSeconds,
    repository.backdropTheme,
    repository.walkStreakCount,
    localState
  ) { values ->
    @Suppress("UNCHECKED_CAST")
    val palaces = values[0] as List<PalaceWithStations>
    val activeId = values[1] as String?
    @Suppress("UNCHECKED_CAST")
    val sessions = values[2] as List<RecallSessionEntity>
    val prefersMap = values[3] as Boolean
    val timedSeconds = values[4] as Int
    val backdrop = values[5] as BackdropTheme
    val streak = values[6] as Int
    val local = values[7] as LocalScreenState

    val active = palaces.firstOrNull { it.palace.id == activeId } ?: palaces.firstOrNull()
    MineuraUiState(
      palaces = palaces,
      activePalace = active,
      recentSessions = sessions,
      currentTab = local.currentTab,
      searchQuery = local.searchQuery,
      stationFilter = local.stationFilter,
      showRouteMap = prefersMap,
      backdropTheme = backdrop,
      walkStreak = streak,
      walkState = if (local.walkState.isActive) {
        local.walkState
      } else {
        local.walkState.copy(
          timerDurationSeconds = timedSeconds,
          secondsRemaining = timedSeconds
        )
      },
      miloState = local.miloState,
      snackbarMessage = local.snackbarMessage
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = MineuraUiState()
  )

  init {
    viewModelScope.launch {
      repository.ensureSeedData()
    }
  }

  fun selectTab(tab: AppTab) {
    localState.update { state ->
      state.copy(
        currentTab = tab,
        miloState = if (state.miloState.tourStepIndex != null) {
          state.miloState.copy(tourStepIndex = null, spotlightSectionId = null)
        } else {
          state.miloState
        }
      )
    }
  }

  fun updateSearchQuery(query: String) {
    localState.update { it.copy(searchQuery = query) }
  }

  fun setStationFilter(filter: StationFilter) {
    localState.update { it.copy(stationFilter = filter) }
  }

  fun setBackdropTheme(theme: BackdropTheme) {
    viewModelScope.launch {
      repository.setBackdropTheme(theme)
    }
  }

  fun toggleRouteMap(showMap: Boolean) {
    viewModelScope.launch {
      repository.setPrefersRouteMap(showMap)
    }
  }

  fun selectPalace(palaceId: String) {
    viewModelScope.launch {
      repository.selectPalace(palaceId)
      if (localState.value.walkState.isActive) {
        exitWalk()
      }
    }
  }

  fun createPalace(name: String, description: String, artVariant: ArtVariant) {
    if (name.isBlank()) return
    viewModelScope.launch {
      repository.createPalace(name, description, artVariant)
      miloSpeak(
        badge = "New Palace",
        title = "\"${name.trim()}\" is ready!",
        message = "Add your first physical spot and a striking visual scene to start anchoring memories."
      )
    }
  }

  fun updatePalace(palace: PalaceEntity, name: String, description: String, artVariant: ArtVariant) {
    if (name.isBlank()) return
    viewModelScope.launch {
      repository.updatePalace(palace, name, description, artVariant)
      postSnackbar("Updated palace \"${name.trim()}\"")
    }
  }

  fun deletePalace(palaceId: String) {
    viewModelScope.launch {
      repository.deletePalace(palaceId)
      postSnackbar("Palace deleted")
    }
  }

  fun saveStation(
    palaceId: String,
    existing: StationEntity?,
    place: String,
    cue: String,
    content: String,
    imageUrl: String,
    sensoryAnchor: SensoryAnchor
  ) {
    if (place.isBlank() || cue.isBlank() || content.isBlank()) return
    viewModelScope.launch {
      repository.saveStation(palaceId, existing, place, cue, content, imageUrl, sensoryAnchor)
      val wasEdit = existing != null
      miloSpeak(
        badge = if (wasEdit) "Updated" else "Anchored!",
        title = if (wasEdit) "Station refreshed" else "Station saved in your palace",
        message = "Saved locally on your device. Try a Palace Walk anytime to lock this scene into recall!"
      )
    }
  }

  fun deleteStation(stationId: String, palaceId: String) {
    viewModelScope.launch {
      repository.deleteStation(stationId, palaceId)
      postSnackbar("Station removed")
    }
  }

  fun moveStation(palaceId: String, stationId: String, direction: Int) {
    viewModelScope.launch {
      repository.moveStation(palaceId, stationId, direction)
    }
  }

  fun loadExampleTemplate(template: ExamplePalaceTemplate) {
    viewModelScope.launch {
      repository.loadTemplate(template)
      localState.update { it.copy(currentTab = AppTab.STUDIO) }
      miloSpeak(
        badge = "Loaded!",
        title = "\"${template.palaceName}\" is now in your Studio",
        message = "Tap 'Start Walk' whenever you're ready to picture each scene and test your recall!"
      )
    }
  }

  // --- Palace Walk & Recall ---

  fun setWalkMode(mode: WalkMode) {
    localState.update {
      it.copy(walkState = it.walkState.copy(mode = mode))
    }
  }

  fun setTimedWalkDuration(seconds: Int) {
    viewModelScope.launch {
      repository.setTimedWalkSeconds(seconds)
    }
  }

  fun startWalk(mode: WalkMode = uiState.value.walkState.mode, startIndex: Int = 0) {
    val active = uiState.value.activePalace ?: return
    val baseStations = active.orderedStations
    if (baseStations.isEmpty()) {
      postSnackbar("Add at least one station first to start a Palace Walk.")
      return
    }
    val walkList = when (mode) {
      WalkMode.SEQUENTIAL -> baseStations
      WalkMode.REVERSE -> baseStations.reversed()
      WalkMode.SHUFFLED -> baseStations.shuffled()
      WalkMode.TIMED -> baseStations
    }
    val safeStart = startIndex.coerceIn(0, walkList.lastIndex)
    val duration = uiState.value.walkState.timerDurationSeconds

    localState.update {
      it.copy(
        currentTab = AppTab.WALK,
        walkState = WalkUiState(
          isActive = true,
          mode = mode,
          stations = walkList,
          currentIndex = safeStart,
          isRevealed = false,
          gradesByStationId = emptyMap(),
          timerDurationSeconds = duration,
          secondsRemaining = duration,
          isSessionFinished = false
        )
      )
    }

    if (mode == WalkMode.TIMED) {
      startStationCountdown(duration)
    } else {
      timerJob?.cancel()
    }
  }

  fun startWalkFromStation(stationId: String) {
    val active = uiState.value.activePalace ?: return
    val idx = active.orderedStations.indexOfFirst { it.id == stationId }.coerceAtLeast(0)
    startWalk(mode = WalkMode.SEQUENTIAL, startIndex = idx)
  }

  fun startWeakestWalk() {
    val active = uiState.value.activePalace ?: return
    val stations = active.orderedStations
    if (stations.isEmpty()) {
      postSnackbar("Add at least one station first.")
      return
    }
    val weak = stations.filter { it.masteryLevel < 3 }.ifEmpty { stations }.shuffled()
    val duration = uiState.value.walkState.timerDurationSeconds
    localState.update {
      it.copy(
        currentTab = AppTab.WALK,
        walkState = WalkUiState(
          isActive = true,
          mode = WalkMode.SHUFFLED,
          stations = weak,
          currentIndex = 0,
          isRevealed = false,
          gradesByStationId = emptyMap(),
          timerDurationSeconds = duration,
          secondsRemaining = duration,
          isSessionFinished = false
        )
      )
    }
    timerJob?.cancel()
  }

  fun quickGradeStation(station: StationEntity, grade: RecallGrade) {
    viewModelScope.launch {
      repository.gradeStationRecall(station, grade)
      postSnackbar("${station.place}: ${grade.label}")
    }
  }

  private fun startStationCountdown(duration: Int) {
    timerJob?.cancel()
    timerJob = viewModelScope.launch {
      var remaining = duration
      while (remaining > 0) {
        delay(1000L)
        remaining -= 1
        localState.update { state ->
          if (!state.walkState.isActive || state.walkState.isRevealed || state.walkState.isSessionFinished) {
            return@launch
          }
          state.copy(walkState = state.walkState.copy(secondsRemaining = remaining))
        }
      }
      // Auto-reveal when timer runs out
      localState.update { state ->
        if (state.walkState.isActive && !state.walkState.isSessionFinished) {
          state.copy(walkState = state.walkState.copy(isRevealed = true, secondsRemaining = 0))
        } else {
          state
        }
      }
    }
  }

  fun toggleWalkReveal() {
    val current = localState.value.walkState
    val nextRevealed = !current.isRevealed
    if (nextRevealed) {
      timerJob?.cancel()
    } else if (current.mode == WalkMode.TIMED) {
      startStationCountdown(current.timerDurationSeconds)
    }
    localState.update {
      it.copy(walkState = it.walkState.copy(isRevealed = nextRevealed))
    }
  }

  fun gradeAndAdvanceWalk(grade: RecallGrade) {
    val walk = localState.value.walkState
    val station = walk.currentStation ?: return
    val updatedGrades = walk.gradesByStationId + (station.id to grade)

    viewModelScope.launch {
      repository.gradeStationRecall(station, grade)
    }

    if (walk.currentIndex >= walk.stations.lastIndex) {
      finishWalk(updatedGrades)
    } else {
      val nextIndex = walk.currentIndex + 1
      val duration = walk.timerDurationSeconds
      localState.update {
        it.copy(
          walkState = walk.copy(
            currentIndex = nextIndex,
            isRevealed = false,
            gradesByStationId = updatedGrades,
            secondsRemaining = duration
          )
        )
      }
      if (walk.mode == WalkMode.TIMED) {
        startStationCountdown(duration)
      }
    }
  }

  fun stepWalk(delta: Int) {
    val walk = localState.value.walkState
    if (walk.stations.isEmpty()) return
    val size = walk.stations.size
    val nextIdx = ((walk.currentIndex + delta) % size + size) % size
    val duration = walk.timerDurationSeconds
    localState.update {
      it.copy(
        walkState = walk.copy(
          currentIndex = nextIdx,
          isRevealed = false,
          secondsRemaining = duration
        )
      )
    }
    if (walk.mode == WalkMode.TIMED) {
      startStationCountdown(duration)
    }
  }

  private fun finishWalk(finalGrades: Map<String, RecallGrade>) {
    timerJob?.cancel()
    val walk = localState.value.walkState
    val palace = uiState.value.activePalace
    val recalledCount = finalGrades.values.count { it != RecallGrade.FORGOT }
    val total = walk.stations.size

    if (palace != null && total > 0) {
      viewModelScope.launch {
        repository.saveRecallSession(
          palaceId = palace.palace.id,
          palaceName = palace.palace.name,
          totalStations = total,
          recalledCount = recalledCount,
          mode = walk.mode
        )
      }
    }

    localState.update {
      it.copy(
        walkState = walk.copy(
          gradesByStationId = finalGrades,
          isSessionFinished = true
        )
      )
    }
    miloSpeak(
      badge = "Walk Complete",
      title = "You recalled $recalledCount of $total stations!",
      message = if (recalledCount == total) {
        "Sharp recall! Try Reverse Walk or Random Spot Jump next to make these stations permanent."
      } else {
        "Great practice! Revisit the fuzzy stations and exaggerate their visual scenes even more."
      }
    )
  }

  fun exitWalk() {
    timerJob?.cancel()
    localState.update {
      it.copy(walkState = it.walkState.copy(isActive = false, isSessionFinished = false))
    }
  }

  // --- Milo Octopus Guide & 5-Step Tour ---

  fun toggleMiloBubble() {
    localState.update { state ->
      val nextOpen = !state.miloState.isBubbleOpen
      state.copy(
        miloState = if (nextOpen) {
          state.miloState.copy(isBubbleOpen = true, hasUnreadPulse = false)
        } else {
          state.miloState.copy(
            isBubbleOpen = false,
            hasUnreadPulse = false,
            tourStepIndex = null,
            spotlightSectionId = null
          )
        }
      )
    }
  }

  fun minimizeMiloBubble() {
    localState.update {
      it.copy(
        miloState = it.miloState.copy(
          isBubbleOpen = false,
          hasUnreadPulse = false,
          tourStepIndex = null,
          spotlightSectionId = null
        )
      )
    }
  }

  fun startGuidedTour(stepIndex: Int = 0) {
    val steps = MineuraCatalog.tourSteps
    val safeIndex = stepIndex.coerceIn(0, steps.lastIndex)
    val step = steps[safeIndex]
    localState.update {
      it.copy(
        currentTab = step.targetTab,
        miloState = MiloGuideState(
          isBubbleOpen = true,
          hasUnreadPulse = false,
          tourStepIndex = safeIndex,
          badge = step.badge,
          title = step.title,
          message = step.message,
          spotlightSectionId = step.targetSectionId
        )
      )
    }
  }

  fun nextTourStep() {
    val current = localState.value.miloState.tourStepIndex ?: 0
    if (current >= MineuraCatalog.tourSteps.lastIndex) {
      viewModelScope.launch { repository.setTourCompleted(true) }
      localState.update {
        it.copy(
          currentTab = AppTab.STUDIO,
          miloState = MiloGuideState(
            isBubbleOpen = true,
            hasUnreadPulse = false,
            tourStepIndex = null,
            badge = "Ready!",
            title = "You’re all set!",
            message = "Add your first station or start a Palace Walk whenever you're ready.",
            spotlightSectionId = null
          )
        )
      }
    } else {
      startGuidedTour(current + 1)
    }
  }

  fun prevTourStep() {
    val current = localState.value.miloState.tourStepIndex ?: 0
    if (current > 0) {
      startGuidedTour(current - 1)
    }
  }

  fun askMiloForVividIdea() {
    val prompt = MineuraCatalog.vividScenePrompts.random()
    miloSpeak(
      badge = "Spark",
      title = "Vivid scene idea",
      message = prompt
    )
  }

  fun askMiloContextualAdvice() {
    val palace = uiState.value.activePalace
    val count = palace?.stations?.size ?: 0
    val weakCount = palace?.stations?.count { it.masteryLevel < 2 } ?: 0
    when {
      count == 0 -> miloSpeak(
        badge = "Tip",
        title = "Start at the doorway!",
        message = "Add your front door or entrance as Station 1."
      )
      count < 3 -> miloSpeak(
        badge = "Tip",
        title = "Keep building your route",
        message = "You have $count station${if (count == 1) "" else "s"}. Aim for 5–7 spots around the room."
      )
      weakCount > 0 -> miloSpeak(
        badge = "Review",
        title = "$weakCount station${if (weakCount == 1) "" else "s"} ready",
        message = "Tap Walk to test recall and earn mastery stars!"
      )
      else -> miloSpeak(
        badge = "Mastery",
        title = "Try Reverse Walk!",
        message = "Your stations look strong—challenge yourself walking backwards."
      )
    }
  }

  private fun miloSpeak(badge: String, title: String, message: String) {
    localState.update {
      it.copy(
        miloState = MiloGuideState(
          isBubbleOpen = true,
          hasUnreadPulse = false,
          tourStepIndex = null,
          badge = badge,
          title = title,
          message = message,
          spotlightSectionId = null
        )
      )
    }
  }

  // --- Backup JSON Export / Import ---

  suspend fun buildExportJson(): String = repository.exportToJson()

  fun importBackupJson(rawJson: String, replaceExisting: Boolean = false) {
    viewModelScope.launch {
      val result = repository.importFromJson(rawJson, replaceExisting)
      result.onSuccess { count ->
        localState.update { it.copy(currentTab = AppTab.STUDIO) }
        miloSpeak(
          badge = "Imported!",
          title = "Loaded $count palace${if (count == 1) "" else "s"}",
          message = "Your imported palaces are saved locally on this device."
        )
      }.onFailure { err ->
        postSnackbar(err.message ?: "Could not import JSON file.")
      }
    }
  }

  fun postSnackbar(message: String) {
    localState.update { it.copy(snackbarMessage = message) }
  }

  fun consumeSnackbar() {
    localState.update { it.copy(snackbarMessage = null) }
  }

  class Factory(private val repository: MineuraRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return MineuraViewModel(repository) as T
    }
  }
}
