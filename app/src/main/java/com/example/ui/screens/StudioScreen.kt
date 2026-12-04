package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AltRoute
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PalaceEntity
import com.example.data.local.PalaceWithStations
import com.example.data.local.StationEntity
import com.example.data.model.ArtVariant
import com.example.data.model.MineuraCatalog
import com.example.data.model.RecallGrade
import com.example.data.model.SensoryAnchor
import com.example.data.model.StationFilter
import com.example.ui.MineuraUiState
import com.example.ui.components.LociRouteMapView
import com.example.ui.components.MineuraEmblemCanvas
import com.example.ui.components.PalaceConstellationGraphic
import com.example.ui.components.SensoryMixRadarGraphic
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoftBg
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.InkNavy
import com.example.ui.theme.IvorySurface
import com.example.ui.theme.LocalMineuraGlass
import com.example.ui.theme.MineuraGlassCard
import com.example.ui.theme.NavyDeep
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudioScreen(
  uiState: MineuraUiState,
  onSelectPalace: (String) -> Unit,
  onCreatePalace: (String, String, ArtVariant) -> Unit,
  onUpdatePalace: (PalaceEntity, String, String, ArtVariant) -> Unit,
  onDeletePalace: (String) -> Unit,
  onSaveStation: (String, StationEntity?, String, String, String, String, SensoryAnchor) -> Unit,
  onDeleteStation: (String, String) -> Unit,
  onMoveStation: (String, String, Int) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onSelectFilter: (StationFilter) -> Unit,
  onToggleRouteMap: (Boolean) -> Unit,
  onStartWalk: () -> Unit,
  onStartWeakestWalk: () -> Unit,
  onWalkFromStation: (String) -> Unit,
  onQuickGrade: (StationEntity, RecallGrade) -> Unit,
  onStartTour: () -> Unit,
  onOpenExamples: () -> Unit,
  modifier: Modifier = Modifier
) {
  var showStationEditor by remember { mutableStateOf(false) }
  var editingStation by remember { mutableStateOf<StationEntity?>(null) }
  var showPalaceDialog by remember { mutableStateOf(false) }
  var editingPalace by remember { mutableStateOf<PalaceEntity?>(null) }
  var quizModeHideMemories by remember { mutableStateOf(false) }
  var revealedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

  val glass = LocalMineuraGlass.current
  val haptic = LocalHapticFeedback.current
  val activePalaceWithStations = uiState.activePalace
  val activePalace = activePalaceWithStations?.palace
  val orderedStations = activePalaceWithStations?.orderedStations.orEmpty()

  val filteredStations = remember(orderedStations, uiState.searchQuery, uiState.stationFilter) {
    val q = uiState.searchQuery.trim()
    orderedStations.filter { st ->
      val matchesFilter = when (uiState.stationFilter) {
        StationFilter.ALL -> true
        StationFilter.NEEDS_REVIEW -> st.masteryLevel < 3
        StationFilter.MASTERED -> st.masteryLevel >= 3
      }
      val matchesQuery = q.isEmpty() ||
        st.place.contains(q, ignoreCase = true) ||
        st.cue.contains(q, ignoreCase = true) ||
        st.content.contains(q, ignoreCase = true)
      matchesFilter && matchesQuery
    }
  }

  val spotlight = uiState.miloState.spotlightSectionId
  val masteredCount = orderedStations.count { it.masteryLevel >= 3 }
  val reviewCount = orderedStations.count { it.masteryLevel < 3 }
  val avgMastery = if (orderedStations.isEmpty()) 0f
  else orderedStations.sumOf { it.masteryLevel }.toFloat() / (orderedStations.size * 5f)

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 820.dp)
        .align(Alignment.TopCenter),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // 1. Frosted Glass Hero Card
      item(key = "hero") {
        HeroSectionCard(
          highlighted = spotlight == "hero",
          palaceCount = uiState.palaces.size,
          totalStations = uiState.palaces.sumOf { it.stations.size },
          walkStreak = uiState.walkStreak,
          onAddStation = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            editingStation = null
            showStationEditor = true
          },
          onStartTour = onStartTour,
          onOpenExamples = onOpenExamples,
          onStartWalk = onStartWalk
        )
      }

      // 2. Frosted Glass Palace Selector Bar
      item(key = "palace_bar") {
        PalaceSelectorBar(
          palaces = uiState.palaces,
          activePalaceId = activePalace?.id,
          highlighted = spotlight == "palace_bar",
          onSelectPalace = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectPalace(it)
          },
          onNewPalace = {
            editingPalace = null
            showPalaceDialog = true
          },
          onEditActivePalace = {
            if (activePalace != null) {
              editingPalace = activePalace
              showPalaceDialog = true
            }
          }
        )
      }

      // 3. Open Workspace Header + Constellation Progress + Action Strip
      item(key = "workspace_toolbar") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = activePalace?.name ?: "Your Palace",
                style = MaterialTheme.typography.headlineSmall,
                color = glass.backdropText
              )
              if (!activePalace?.description.isNullOrBlank()) {
                Text(
                  text = activePalace?.description.orEmpty(),
                  style = MaterialTheme.typography.bodySmall,
                  color = glass.backdropText.copy(alpha = 0.80f)
                )
              }
            }
            if (orderedStations.isNotEmpty()) {
              Surface(
                shape = CircleShape,
                color = glass.cardFill,
                border = BorderStroke(1.dp, glass.rimBrush)
              ) {
                Text(
                  text = "$masteredCount/${orderedStations.size} mastered",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (masteredCount == orderedStations.size) EmeraldAccent else glass.primaryInk,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
              }
            }
          }

          if (orderedStations.isNotEmpty()) {
            MineuraGlassCard(cornerRadius = 18.dp, useSubSurface = true) {
              Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "PALACE CONSTELLATION",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.secondaryInk
                  )
                  Text(
                    text = "${(avgMastery * 100).toInt()}% recall strength",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldAccent
                  )
                }
                PalaceConstellationGraphic(stations = orderedStations)
              }
            }
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onStartWalk()
              },
              colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
              modifier = Modifier.testTag("studio_start_walk_button")
            ) {
              Icon(
                imageVector = Icons.Filled.DirectionsWalk,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color.White
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Start Walk", color = Color.White)
            }

            if (reviewCount > 0) {
              Button(
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  onStartWeakestWalk()
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                modifier = Modifier.testTag("drill_weakest_button")
              ) {
                Icon(
                  imageVector = Icons.Filled.Bolt,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                  tint = Color.White
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Drill Weak ($reviewCount)", color = Color.White)
              }
            }

            Button(
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                editingStation = null
                showStationEditor = true
              },
              colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
              modifier = Modifier.testTag("add_station_button")
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = IvorySurface
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Add Station", color = IvorySurface)
            }

            OutlinedButton(
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleRouteMap(!uiState.showRouteMap)
              },
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = glass.cardFill,
                contentColor = glass.primaryInk
              ),
              border = BorderStroke(1.dp, glass.rimBrush),
              modifier = Modifier.testTag("toggle_route_map_button")
            ) {
              Icon(
                imageVector = if (uiState.showRouteMap) Icons.Filled.FormatListNumbered else Icons.AutoMirrored.Filled.AltRoute,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (uiState.showRouteMap) "List View" else "Route Map")
            }

            if (!uiState.showRouteMap && orderedStations.isNotEmpty()) {
              OutlinedButton(
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  quizModeHideMemories = !quizModeHideMemories
                  revealedIds = emptySet()
                },
                colors = ButtonDefaults.outlinedButtonColors(
                  containerColor = if (quizModeHideMemories) EmeraldAccent else glass.cardFill,
                  contentColor = if (quizModeHideMemories) Color.White else glass.primaryInk
                ),
                border = BorderStroke(1.dp, glass.rimBrush),
                modifier = Modifier.testTag("studio_peek_quiz_toggle")
              ) {
                Icon(
                  imageVector = if (quizModeHideMemories) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (quizModeHideMemories) "Quiz Active" else "Self-Test")
              }
            }
          }

          // Search + Station Status Filter Chips
          OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            singleLine = true,
            leadingIcon = {
              Icon(imageVector = Icons.Filled.Search, contentDescription = "Search stations", tint = glass.secondaryInk)
            },
            trailingIcon = {
              if (uiState.searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                  Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear search", tint = glass.secondaryInk)
                }
              }
            },
            placeholder = { Text("Filter spots, scenes, or memories...", color = glass.secondaryInk) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = glass.cardFill,
              unfocusedContainerColor = glass.cardFill,
              focusedBorderColor = CoralPrimary,
              unfocusedBorderColor = glass.hairlineColor,
              focusedTextColor = glass.primaryInk,
              unfocusedTextColor = glass.primaryInk
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("station_search_input")
          )

          if (orderedStations.isNotEmpty()) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              StationFilter.entries.forEach { filter ->
                val selected = uiState.stationFilter == filter
                FilterChip(
                  selected = selected,
                  onClick = { onSelectFilter(filter) },
                  label = {
                    val countLabel = when (filter) {
                      StationFilter.ALL -> "${orderedStations.size}"
                      StationFilter.NEEDS_REVIEW -> "$reviewCount"
                      StationFilter.MASTERED -> "$masteredCount"
                    }
                    Text("${filter.label} ($countLabel)")
                  },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NavyDeep,
                    selectedLabelColor = IvorySurface,
                    containerColor = glass.cardFill,
                    labelColor = glass.primaryInk
                  ),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = glass.hairlineColor,
                    selectedBorderColor = NavyDeep
                  )
                )
              }
            }
          }
        }
      }

      // 4. Stations List OR Interactive Loci Route Map
      if (filteredStations.isEmpty()) {
        item(key = "empty_stations") {
          MineuraGlassCard(highlighted = spotlight == "stations") {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_mineura_palace_logo),
                contentDescription = "Mineura Memory Palace",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(128.dp)
                  .clip(RoundedCornerShape(18.dp))
                  .border(1.5.dp, glass.hairlineColor, RoundedCornerShape(18.dp))
              )
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = if (uiState.searchQuery.isNotBlank() || uiState.stationFilter != StationFilter.ALL) {
                  "No matching stations"
                } else {
                  "No stations in this palace yet"
                },
                style = MaterialTheme.typography.titleLarge,
                color = glass.primaryInk
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Pick a familiar doorway, corner, or landmark and pair it with a vivid mental picture.",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.secondaryInk
              )
              Spacer(modifier = Modifier.height(14.dp))
              Button(
                onClick = {
                  editingStation = null
                  showStationEditor = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
              ) {
                Text("Add First Station", color = Color.White)
              }
            }
          }
        }
      } else if (uiState.showRouteMap) {
        item(key = "route_map") {
          LociRouteMapView(
            stations = filteredStations,
            onEditStation = { station ->
              editingStation = station
              showStationEditor = true
            },
            onWalkFromStation = { station ->
              onWalkFromStation(station.id)
            },
            onQuickGrade = onQuickGrade
          )
        }
      } else {
        itemsIndexed(
          items = filteredStations,
          key = { _, item -> item.id }
        ) { index, station ->
          val isMemoryHidden = quizModeHideMemories && !revealedIds.contains(station.id)
          StationItemCard(
            index = index,
            totalCount = filteredStations.size,
            station = station,
            highlighted = spotlight == "stations" && index == 0,
            canReorder = uiState.searchQuery.isBlank() && uiState.stationFilter == StationFilter.ALL,
            isMemoryHidden = isMemoryHidden,
            onTogglePeek = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              revealedIds = if (revealedIds.contains(station.id)) {
                revealedIds - station.id
              } else {
                revealedIds + station.id
              }
            },
            onWalkHere = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              onWalkFromStation(station.id)
            },
            onMoveUp = {
              if (activePalace != null) onMoveStation(activePalace.id, station.id, -1)
            },
            onMoveDown = {
              if (activePalace != null) onMoveStation(activePalace.id, station.id, 1)
            },
            onEdit = {
              editingStation = station
              showStationEditor = true
            },
            onDelete = {
              if (activePalace != null) onDeleteStation(station.id, activePalace.id)
            }
          )
        }
      }

      // 5. Sensory Mix Radar Graphic
      if (orderedStations.isNotEmpty()) {
        item(key = "sensory_radar") {
          SensoryMixRadarGraphic(stations = orderedStations)
        }
      }
    }
  }

  if (showStationEditor && activePalace != null) {
    StationEditorSheet(
      palaceName = activePalace.name,
      existingStation = editingStation,
      onDismiss = { showStationEditor = false },
      onSave = { place, cue, content, imageUrl, sensory ->
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onSaveStation(activePalace.id, editingStation, place, cue, content, imageUrl, sensory)
        showStationEditor = false
      }
    )
  }

  if (showPalaceDialog) {
    PalaceEditorDialog(
      existing = editingPalace,
      canDelete = uiState.palaces.size > 1 && editingPalace != null,
      onDismiss = { showPalaceDialog = false },
      onSave = { name, desc, art ->
        val existing = editingPalace
        if (existing == null) {
          onCreatePalace(name, desc, art)
        } else {
          onUpdatePalace(existing, name, desc, art)
        }
        showPalaceDialog = false
      },
      onDelete = {
        editingPalace?.let { onDeletePalace(it.id) }
        showPalaceDialog = false
      }
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroSectionCard(
  highlighted: Boolean,
  palaceCount: Int,
  totalStations: Int,
  walkStreak: Int,
  onAddStation: () -> Unit,
  onStartTour: () -> Unit,
  onOpenExamples: () -> Unit,
  onStartWalk: () -> Unit
) {
  val glass = LocalMineuraGlass.current
  var pressedPulse by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (pressedPulse) 0.97f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "hero_art_bounce"
  )
  LaunchedEffect(pressedPulse) {
    if (pressedPulse) {
      delay(140)
      pressedPulse = false
    }
  }

  MineuraGlassCard(highlighted = highlighted) {
    Column(modifier = Modifier.padding(20.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          shape = CircleShape,
          color = CoralSoftBg.copy(alpha = if (glass.isDark) 0.20f else 0.90f),
          border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f))
        ) {
          Text(
            text = "METHOD OF LOCI",
            style = MaterialTheme.typography.labelSmall,
            color = if (glass.isDark) Color(0xFFFFA58F) else Color(0xFFC93818),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
          )
        }
        if (walkStreak > 0) {
          Surface(
            shape = CircleShape,
            color = EmeraldAccent.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.4f))
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = CoralPrimary,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${walkStreak}d streak",
                style = MaterialTheme.typography.labelSmall,
                color = glass.primaryInk
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = "What if it all had a place?",
        style = MaterialTheme.typography.displaySmall,
        color = glass.primaryInk
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "Anchor abstract ideas, formulas, or talking points to vivid scenes in real or imagined spaces—then walk through them whenever you need sharp recall.",
        style = MaterialTheme.typography.bodyMedium,
        color = glass.secondaryInk
      )
      Spacer(modifier = Modifier.height(16.dp))

      // Frosted Showcase featuring the Memory Palace Logo
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .graphicsLayer { scaleX = scale; scaleY = scale }
          .clip(RoundedCornerShape(18.dp))
          .background(Brush.linearGradient(listOf(AmberBright.copy(alpha = 0.85f), AmberGold.copy(alpha = 0.9f))))
          .border(1.2.dp, glass.rimBrush, RoundedCornerShape(18.dp))
          .clickable {
            pressedPulse = true
            onStartWalk()
          }
          .padding(10.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_mineura_palace_logo),
            contentDescription = "Mineura Memory Palace Logo — tap to start walk",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .height(176.dp)
              .clip(RoundedCornerShape(14.dp))
          )
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = glass.cardFill,
            border = BorderStroke(1.dp, glass.rimBrush)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "Tap Palace to Start Walk",
                  style = MaterialTheme.typography.titleSmall,
                  color = glass.primaryInk
                )
                Text(
                  text = "$palaceCount palace${if (palaceCount == 1) "" else "s"} • $totalStations stations saved locally",
                  style = MaterialTheme.typography.bodySmall,
                  color = glass.secondaryInk
                )
              }
              Surface(
                shape = CircleShape,
                color = EmeraldAccent
              ) {
                Text(
                  text = "LOCAL",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Button(
          onClick = onAddStation,
          colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
          modifier = Modifier.testTag("hero_start_now_button")
        ) {
          Text("Start Now", color = Color.White)
        }
        Button(
          onClick = onStartTour,
          colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
          modifier = Modifier.testTag("hero_tour_button")
        ) {
          Text("Guided Tour", color = IvorySurface)
        }
        OutlinedButton(
          onClick = onOpenExamples,
          border = BorderStroke(1.dp, glass.hairlineColor),
          modifier = Modifier.testTag("hero_examples_button")
        ) {
          Text("Examples", color = glass.primaryInk)
        }
      }
    }
  }
}

@Composable
private fun PalaceSelectorBar(
  palaces: List<PalaceWithStations>,
  activePalaceId: String?,
  highlighted: Boolean,
  onSelectPalace: (String) -> Unit,
  onNewPalace: () -> Unit,
  onEditActivePalace: () -> Unit
) {
  val glass = LocalMineuraGlass.current
  MineuraGlassCard(highlighted = highlighted, cornerRadius = 20.dp) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "YOUR PALACES",
          style = MaterialTheme.typography.labelSmall,
          color = glass.secondaryInk
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onEditActivePalace,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("edit_palace_button")
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Edit active palace",
              tint = glass.primaryInk,
              modifier = Modifier.size(18.dp)
            )
          }
          Button(
            onClick = onNewPalace,
            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.testTag("new_palace_button")
          ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = IvorySurface)
            Spacer(modifier = Modifier.width(4.dp))
            Text("New Palace", style = MaterialTheme.typography.labelMedium, color = IvorySurface)
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        palaces.forEach { item ->
          val selected = item.palace.id == activePalaceId
          FilterChip(
            selected = selected,
            onClick = { onSelectPalace(item.palace.id) },
            label = {
              Text(
                text = "${item.palace.name} (${item.stations.size})",
                fontWeight = FontWeight.Bold
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = CoralPrimary,
              selectedLabelColor = Color.White,
              containerColor = glass.subCardFill,
              labelColor = glass.primaryInk
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              borderColor = glass.hairlineColor,
              selectedBorderColor = CoralPrimary
            )
          )
        }
      }
    }
  }
}

@Composable
private fun StationItemCard(
  index: Int,
  totalCount: Int,
  station: StationEntity,
  highlighted: Boolean,
  canReorder: Boolean,
  isMemoryHidden: Boolean,
  onTogglePeek: () -> Unit,
  onWalkHere: () -> Unit,
  onMoveUp: () -> Unit,
  onMoveDown: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  val glass = LocalMineuraGlass.current
  val anchor = SensoryAnchor.fromKey(station.sensoryAnchor)

  MineuraGlassCard(
    highlighted = highlighted,
    cornerRadius = 22.dp,
    modifier = Modifier.clickable(onClick = onEdit)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
      ) {
        Box(
          modifier = Modifier
            .size(82.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(glass.subCardFill)
            .border(1.dp, glass.hairlineColor, RoundedCornerShape(14.dp))
        ) {
          if (station.imageUrl.isNotBlank()) {
            AsyncImage(
              model = station.imageUrl,
              contentDescription = station.place,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
          } else {
            MineuraEmblemCanvas(
              variant = if (index % 2 == 0) ArtVariant.WALK else ArtVariant.CARDS,
              modifier = Modifier.fillMaxSize()
            )
          }
        }

        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Box(
              modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (station.masteryLevel >= 3) EmeraldAccent else CoralPrimary),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
              )
            }
            Text(
              text = station.place,
              style = MaterialTheme.typography.titleMedium,
              color = glass.primaryInk,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f)
            )
          }

          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Scene: ${station.cue}",
            style = MaterialTheme.typography.bodySmall,
            color = glass.primaryInk
          )
          Spacer(modifier = Modifier.height(6.dp))

          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clickable(onClick = onTogglePeek),
            shape = RoundedCornerShape(10.dp),
            color = if (isMemoryHidden) NavyDeep else glass.subCardFill,
            border = BorderStroke(1.dp, glass.hairlineColor)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = if (isMemoryHidden) "Tap to peek stored memory..." else station.content,
                style = MaterialTheme.typography.bodySmall,
                color = if (isMemoryHidden) AmberBright else glass.secondaryInk,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = if (isMemoryHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                contentDescription = if (isMemoryHidden) "Peek memory" else "Hide memory",
                tint = if (isMemoryHidden) AmberBright else glass.secondaryInk,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Surface(
            shape = CircleShape,
            color = glass.subCardFill,
            border = BorderStroke(1.dp, glass.hairlineColor)
          ) {
            Text(
              text = anchor.label,
              style = MaterialTheme.typography.labelSmall,
              color = glass.primaryInk,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Star,
              contentDescription = "Mastery ${station.masteryLevel} of 5",
              tint = if (station.masteryLevel >= 3) EmeraldAccent else AmberGold,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = "${station.masteryLevel}/5",
              style = MaterialTheme.typography.labelMedium,
              color = glass.primaryInk
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onWalkHere,
            modifier = Modifier.minimumInteractiveComponentSize()
          ) {
            Icon(
              imageVector = Icons.Filled.DirectionsWalk,
              contentDescription = "Walk from this station",
              tint = EmeraldAccent,
              modifier = Modifier.size(18.dp)
            )
          }
          if (canReorder && index > 0) {
            IconButton(
              onClick = onMoveUp,
              modifier = Modifier.minimumInteractiveComponentSize()
            ) {
              Icon(
                imageVector = Icons.Filled.ArrowUpward,
                contentDescription = "Move station earlier",
                tint = glass.primaryInk,
                modifier = Modifier.size(18.dp)
              )
            }
          }
          if (canReorder && index < totalCount - 1) {
            IconButton(
              onClick = onMoveDown,
              modifier = Modifier.minimumInteractiveComponentSize()
            ) {
              Icon(
                imageVector = Icons.Filled.ArrowDownward,
                contentDescription = "Move station later",
                tint = glass.primaryInk,
                modifier = Modifier.size(18.dp)
              )
            }
          }
          IconButton(
            onClick = onEdit,
            modifier = Modifier.minimumInteractiveComponentSize()
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Edit station",
              tint = glass.primaryInk,
              modifier = Modifier.size(18.dp)
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.minimumInteractiveComponentSize()
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "Delete station",
              tint = CoralPrimary,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      LinearProgressIndicator(
        progress = { (station.masteryLevel / 5f).coerceIn(0f, 1f) },
        color = if (station.masteryLevel >= 3) EmeraldAccent else CoralPrimary,
        trackColor = glass.subCardFill,
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .clip(CircleShape)
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun StationEditorSheet(
  palaceName: String,
  existingStation: StationEntity?,
  onDismiss: () -> Unit,
  onSave: (String, String, String, String, SensoryAnchor) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var place by remember(existingStation) { mutableStateOf(existingStation?.place ?: "") }
  var cue by remember(existingStation) { mutableStateOf(existingStation?.cue ?: "") }
  var content by remember(existingStation) { mutableStateOf(existingStation?.content ?: "") }
  var imageUrl by remember(existingStation) { mutableStateOf(existingStation?.imageUrl ?: "") }
  var sensory by remember(existingStation) {
    mutableStateOf(SensoryAnchor.fromKey(existingStation?.sensoryAnchor))
  }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri: Uri? ->
    if (uri != null) {
      imageUrl = uri.toString()
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = IvorySurface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Text(
        text = if (existingStation == null) "Add Station to $palaceName" else "Edit Station",
        style = MaterialTheme.typography.headlineSmall,
        color = InkNavy
      )
      Text(
        text = "Connect a clear spot with a striking mental scene and what you want to recall.",
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFF3D506B)
      )

      OutlinedTextField(
        value = place,
        onValueChange = { place = it },
        label = { Text("Spot / Station") },
        placeholder = { Text("e.g. Front Door, Desk Lamp, Window Sill") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("station_place_input")
      )

      OutlinedTextField(
        value = cue,
        onValueChange = { cue = it },
        label = { Text("Visual Scene (What do you picture?)") },
        placeholder = { Text("e.g. A glowing brass key spinning above the mat") },
        trailingIcon = {
          IconButton(onClick = {
            cue = MineuraCatalog.vividScenePrompts.random()
          }) {
            Icon(
              imageVector = Icons.Filled.AutoAwesome,
              contentDescription = "Inspire a vivid visual scene",
              tint = CoralPrimary
            )
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("station_cue_input")
      )

      OutlinedTextField(
        value = content,
        onValueChange = { content = it },
        label = { Text("Memory / Formula / Note") },
        placeholder = { Text("What should come to mind at this station?") },
        minLines = 3,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("station_content_input")
      )

      Text(
        text = "Sensory Anchor",
        style = MaterialTheme.typography.titleSmall,
        color = InkNavy
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        SensoryAnchor.entries.forEach { anchor ->
          val selected = anchor == sensory
          FilterChip(
            selected = selected,
            onClick = { sensory = anchor },
            label = { Text(anchor.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = CoralPrimary,
              selectedLabelColor = Color.White
            )
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedTextField(
          value = imageUrl,
          onValueChange = { imageUrl = it },
          label = { Text("Optional Image URL or Photo") },
          placeholder = { Text("https://... or pick photo") },
          singleLine = true,
          modifier = Modifier.weight(1f)
        )
        OutlinedButton(
          onClick = {
            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
          border = BorderStroke(1.dp, InkNavy.copy(alpha = 0.35f))
        ) {
          Icon(Icons.Filled.PhotoLibrary, contentDescription = "Pick photo", modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Photo")
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 4.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f)
        ) {
          Text("Cancel")
        }
        Button(
          onClick = { onSave(place, cue, content, imageUrl, sensory) },
          enabled = place.isNotBlank() && cue.isNotBlank() && content.isNotBlank(),
          colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
          modifier = Modifier
            .weight(1.4f)
            .testTag("save_station_button")
        ) {
          Text(if (existingStation == null) "Save Station" else "Update Station", color = Color.White)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PalaceEditorDialog(
  existing: PalaceEntity?,
  canDelete: Boolean,
  onDismiss: () -> Unit,
  onSave: (String, String, ArtVariant) -> Unit,
  onDelete: () -> Unit
) {
  var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
  var description by remember(existing) { mutableStateOf(existing?.description ?: "") }
  var artVariant by remember(existing) {
    mutableStateOf(ArtVariant.fromKey(existing?.artVariant))
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = IvorySurface,
    title = {
      Text(
        text = if (existing == null) "Create New Palace" else "Edit Palace",
        style = MaterialTheme.typography.headlineSmall,
        color = InkNavy
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Palace Name") },
          placeholder = { Text("e.g. Lake House, Morning Walk") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("palace_name_input")
        )
        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Short Subtitle (Optional)") },
          placeholder = { Text("What are you anchoring in this space?") },
          modifier = Modifier.fillMaxWidth()
        )
        Text(
          text = "Palace Artwork Style",
          style = MaterialTheme.typography.titleSmall,
          color = InkNavy
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          ArtVariant.entries.forEach { variant ->
            FilterChip(
              selected = variant == artVariant,
              onClick = { artVariant = variant },
              label = { Text(variant.label) }
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(name, description, artVariant) },
        enabled = name.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
        modifier = Modifier.testTag("save_palace_button")
      ) {
        Text(if (existing == null) "Create" else "Save", color = Color.White)
      }
    },
    dismissButton = {
      Row {
        if (canDelete) {
          TextButton(onClick = onDelete) {
            Text("Delete", color = CoralPrimary)
          }
        }
        TextButton(onClick = onDismiss) {
          Text("Cancel", color = InkNavy)
        }
      }
    }
  )
}
