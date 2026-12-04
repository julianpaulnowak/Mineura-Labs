package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.RecallSessionEntity
import com.example.data.model.ArtVariant
import com.example.data.model.RecallGrade
import com.example.data.model.SensoryAnchor
import com.example.data.model.WalkMode
import com.example.ui.MineuraUiState
import com.example.ui.WalkUiState
import com.example.ui.components.MineuraEmblemCanvas
import com.example.ui.theme.AmberBright
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.InkNavy
import com.example.ui.theme.IvorySurface
import com.example.ui.theme.LocalMineuraGlass
import com.example.ui.theme.MineuraGlassCard
import com.example.ui.theme.MintGlow
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalkScreen(
  uiState: MineuraUiState,
  onSelectWalkMode: (WalkMode) -> Unit,
  onSetTimedSeconds: (Int) -> Unit,
  onStartWalk: (WalkMode) -> Unit,
  onToggleReveal: () -> Unit,
  onGradeStation: (RecallGrade) -> Unit,
  onStepWalk: (Int) -> Unit,
  onExitWalk: () -> Unit,
  onBackToStudio: () -> Unit,
  modifier: Modifier = Modifier
) {
  val glass = LocalMineuraGlass.current
  val walk = uiState.walkState
  val activePalace = uiState.activePalace
  val spotlight = uiState.miloState.spotlightSectionId
  val haptic = LocalHapticFeedback.current

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 820.dp)
        .align(Alignment.TopCenter),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      if (walk.isActive) {
        if (walk.isSessionFinished) {
          item(key = "walk_summary") {
            WalkSummaryCard(
              palaceName = activePalace?.palace?.name ?: "Palace",
              walk = walk,
              onWalkAgain = { onStartWalk(walk.mode) },
              onBackToStudio = {
                onExitWalk()
                onBackToStudio()
              }
            )
          }
        } else {
          item(key = "walk_active_card") {
            ActiveWalkCard(
              palaceName = activePalace?.palace?.name ?: "Palace",
              walk = walk,
              highlighted = spotlight == "walk_card",
              onToggleReveal = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleReveal()
              },
              onGradeStation = { grade ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onGradeStation(grade)
              },
              onPrev = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onStepWalk(-1)
              },
              onNext = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onStepWalk(1)
              },
              onExit = onExitWalk
            )
          }
        }
      } else {
        item(key = "walk_launcher") {
          MineuraGlassCard(highlighted = spotlight == "walk_card") {
            Column(modifier = Modifier.padding(20.dp)) {
              Text(
                text = "ACTIVE RECALL STUDIO",
                style = MaterialTheme.typography.labelSmall,
                color = CoralPrimary
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Palace Walk & Recall Test",
                style = MaterialTheme.typography.headlineMedium,
                color = glass.primaryInk
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = if (activePalace != null) {
                  "Active palace: ${activePalace.palace.name} (${activePalace.stations.size} stations)"
                } else {
                  "Select or create a palace in Studio to walk."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = glass.secondaryInk
              )

              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = "Choose Walk Mode",
                style = MaterialTheme.typography.titleSmall,
                color = glass.primaryInk
              )
              Spacer(modifier = Modifier.height(8.dp))

              WalkMode.entries.forEach { mode ->
                val selected = walk.mode == mode
                Surface(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                  onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectWalkMode(mode)
                  },
                  shape = RoundedCornerShape(16.dp),
                  color = if (selected) NavyDeep else glass.subCardFill,
                  border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) CoralPrimary else glass.hairlineColor
                  )
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(
                      imageVector = when (mode) {
                        WalkMode.SEQUENTIAL -> Icons.Filled.DirectionsWalk
                        WalkMode.REVERSE -> Icons.Filled.Refresh
                        WalkMode.SHUFFLED -> Icons.Filled.Shuffle
                        WalkMode.TIMED -> Icons.Filled.Timer
                      },
                      contentDescription = null,
                      tint = if (selected) AmberBright else glass.primaryInk,
                      modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = mode.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (selected) IvorySurface else glass.primaryInk
                      )
                      Text(
                        text = mode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selected) IvorySurface.copy(alpha = 0.8f) else glass.secondaryInk
                      )
                    }
                  }
                }
              }

              if (walk.mode == WalkMode.TIMED) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = "Timer per station",
                  style = MaterialTheme.typography.titleSmall,
                  color = glass.primaryInk
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.padding(top = 6.dp)
                ) {
                  listOf(10, 15, 25, 40).forEach { sec ->
                    FilterChip(
                      selected = walk.timerDurationSeconds == sec,
                      onClick = { onSetTimedSeconds(sec) },
                      label = { Text("${sec}s") },
                      colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoralPrimary,
                        selectedLabelColor = Color.White
                      )
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(16.dp))
              Button(
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  onStartWalk(walk.mode)
                },
                enabled = (activePalace?.stations?.isNotEmpty() == true),
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("start_walk_button")
              ) {
                Icon(Icons.Filled.Psychology, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start ${walk.mode.label}", color = Color.White, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }

      if (uiState.recentSessions.isNotEmpty() && !walk.isActive) {
        item(key = "recent_sessions_header") {
          Text(
            text = "Recent Recall Walks",
            style = MaterialTheme.typography.titleLarge,
            color = glass.backdropText
          )
        }
        items(uiState.recentSessions.take(8), key = { it.id }) { session ->
          SessionHistoryCard(session = session)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveWalkCard(
  palaceName: String,
  walk: WalkUiState,
  highlighted: Boolean,
  onToggleReveal: () -> Unit,
  onGradeStation: (RecallGrade) -> Unit,
  onPrev: () -> Unit,
  onNext: () -> Unit,
  onExit: () -> Unit
) {
  val station = walk.currentStation ?: return
  val sensory = SensoryAnchor.fromKey(station.sensoryAnchor)
  val density = LocalDensity.current.density

  val flipRotation by animateFloatAsState(
    targetValue = if (walk.isRevealed) 180f else 0f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioLowBouncy,
      stiffness = Spring.StiffnessMediumLow
    ),
    label = "walk_card_flip"
  )

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(26.dp))
      .background(
        Brush.linearGradient(
          listOf(Color(0xFF102342).copy(alpha = 0.90f), NavyMid.copy(alpha = 0.88f))
        )
      )
      .border(
        width = if (highlighted) 2.5.dp else 1.2.dp,
        brush = if (highlighted) {
          Brush.linearGradient(listOf(CoralPrimary, CoralPrimary))
        } else {
          Brush.linearGradient(listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.14f)))
        },
        shape = RoundedCornerShape(26.dp)
      )
      .padding(20.dp)
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(shape = CircleShape, color = CoralPrimary) {
          Text(
            text = "Station ${walk.currentIndex + 1} of ${walk.stations.size}",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
          )
        }
        Text(
          text = "$palaceName • ${walk.mode.label}",
          style = MaterialTheme.typography.bodySmall,
          color = IvorySurface.copy(alpha = 0.85f)
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        walk.stations.forEachIndexed { idx, st ->
          val graded = walk.gradesByStationId[st.id]
          val dotColor = when {
            idx == walk.currentIndex -> CoralPrimary
            graded == RecallGrade.NAILED -> EmeraldAccent
            graded == RecallGrade.FUZZY -> AmberBright
            graded == RecallGrade.FORGOT -> Color(0xFFFF8A70)
            else -> IvorySurface.copy(alpha = 0.25f)
          }
          Box(
            modifier = Modifier
              .weight(1f)
              .height(6.dp)
              .clip(CircleShape)
              .background(dotColor)
          )
        }
      }

      if (walk.mode == WalkMode.TIMED && !walk.isRevealed) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          LinearProgressIndicator(
            progress = {
              (walk.secondsRemaining.toFloat() / walk.timerDurationSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
            },
            color = AmberBright,
            trackColor = IvorySurface.copy(alpha = 0.2f),
            modifier = Modifier
              .weight(1f)
              .height(6.dp)
              .clip(CircleShape)
          )
          Text(
            text = "${walk.secondsRemaining}s",
            style = MaterialTheme.typography.labelMedium,
            color = AmberBright
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(148.dp)
          .clip(RoundedCornerShape(16.dp))
          .border(1.2.dp, IvorySurface.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
      ) {
        if (station.imageUrl.isNotBlank()) {
          AsyncImage(
            model = station.imageUrl,
            contentDescription = station.place,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
        } else if (walk.currentIndex % 3 == 0) {
          Image(
            painter = painterResource(id = R.drawable.img_mineura_palace_logo),
            contentDescription = station.place,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
        } else {
          MineuraEmblemCanvas(
            variant = if (walk.currentIndex % 2 == 0) ArtVariant.WALK else ArtVariant.CARDS,
            modifier = Modifier.fillMaxSize()
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = station.place,
          style = MaterialTheme.typography.headlineSmall,
          color = IvorySurface,
          modifier = Modifier.weight(1f)
        )
        Surface(
          shape = CircleShape,
          color = IvorySurface.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, IvorySurface.copy(alpha = 0.3f))
        ) {
          Text(
            text = sensory.label,
            style = MaterialTheme.typography.labelSmall,
            color = AmberBright,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
      }

      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .graphicsLayer {
            rotationY = flipRotation
            cameraDistance = 12f * density
          }
          .clickable(onClick = onToggleReveal),
        shape = RoundedCornerShape(18.dp),
        color = if (flipRotation <= 90f) IvorySurface.copy(alpha = 0.10f) else EmeraldAccent.copy(alpha = 0.28f),
        border = BorderStroke(
          width = 1.2.dp,
          color = if (flipRotation <= 90f) IvorySurface.copy(alpha = 0.28f) else MintGlow.copy(alpha = 0.65f)
        )
      ) {
        if (flipRotation <= 90f) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "VISUAL SCENE (PICTURE FIRST)",
                style = MaterialTheme.typography.labelSmall,
                color = AmberBright
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.TouchApp,
                  contentDescription = null,
                  tint = IvorySurface.copy(alpha = 0.7f),
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Tap to flip",
                  style = MaterialTheme.typography.labelSmall,
                  color = IvorySurface.copy(alpha = 0.7f)
                )
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = station.cue,
              style = MaterialTheme.typography.titleMedium,
              color = IvorySurface
            )
          }
        } else {
          Column(
            modifier = Modifier
              .padding(14.dp)
              .graphicsLayer { rotationY = 180f }
          ) {
            Text(
              text = "STORED MEMORY (TAP TO FLIP BACK)",
              style = MaterialTheme.typography.labelSmall,
              color = MintGlow
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = station.content,
              style = MaterialTheme.typography.bodyLarge,
              color = IvorySurface
            )
          }
        }
      }

      AnimatedVisibility(
        visible = walk.isRevealed,
        enter = fadeIn(),
        exit = fadeOut()
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "How sharp was your recall?",
            style = MaterialTheme.typography.labelMedium,
            color = IvorySurface.copy(alpha = 0.85f)
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            RecallGrade.entries.forEach { grade ->
              Button(
                onClick = { onGradeStation(grade) },
                colors = ButtonDefaults.buttonColors(
                  containerColor = when (grade) {
                    RecallGrade.NAILED -> EmeraldAccent
                    RecallGrade.FUZZY -> AmberBright
                    RecallGrade.FORGOT -> CoralPrimary
                  }
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("grade_${grade.name.lowercase()}_button")
              ) {
                Text(
                  text = grade.label,
                  color = if (grade == RecallGrade.FUZZY) InkNavy else Color.White,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Button(
          onClick = onToggleReveal,
          colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
          modifier = Modifier.testTag("reveal_memory_button")
        ) {
          Icon(
            imageVector = if (walk.isRevealed) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (walk.isRevealed) "Flip to Scene" else "Reveal Memory", color = Color.White)
        }

        OutlinedButton(
          onClick = onPrev,
          border = BorderStroke(1.dp, IvorySurface.copy(alpha = 0.35f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = IvorySurface)
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Prev")
        }

        OutlinedButton(
          onClick = onNext,
          border = BorderStroke(1.dp, IvorySurface.copy(alpha = 0.35f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = IvorySurface)
        ) {
          Text("Next")
          Spacer(modifier = Modifier.width(4.dp))
          Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
        }

        OutlinedButton(
          onClick = onExit,
          border = BorderStroke(1.dp, IvorySurface.copy(alpha = 0.35f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = IvorySurface)
        ) {
          Text("Exit")
        }
      }
    }
  }
}

@Composable
private fun WalkSummaryCard(
  palaceName: String,
  walk: WalkUiState,
  onWalkAgain: () -> Unit,
  onBackToStudio: () -> Unit
) {
  val glass = LocalMineuraGlass.current
  val total = walk.stations.size.coerceAtLeast(1)
  val nailed = walk.gradesByStationId.values.count { it == RecallGrade.NAILED }
  val fuzzy = walk.gradesByStationId.values.count { it == RecallGrade.FUZZY }
  val recalled = nailed + fuzzy
  val pct = (recalled * 100) / total

  MineuraGlassCard {
    Column(
      modifier = Modifier.padding(22.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = null,
          tint = EmeraldAccent,
          modifier = Modifier.size(32.dp)
        )
        Column {
          Text(
            text = "Walk Complete!",
            style = MaterialTheme.typography.headlineSmall,
            color = glass.primaryInk
          )
          Text(
            text = "$palaceName • ${walk.mode.label}",
            style = MaterialTheme.typography.bodySmall,
            color = glass.secondaryInk
          )
        }
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = glass.subCardFill,
        border = BorderStroke(1.dp, glass.hairlineColor)
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.SpaceEvenly
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$pct%", style = MaterialTheme.typography.headlineMedium, color = CoralPrimary)
            Text("Recall Rate", style = MaterialTheme.typography.bodySmall, color = glass.primaryInk)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$nailed", style = MaterialTheme.typography.headlineMedium, color = EmeraldAccent)
            Text("Nailed", style = MaterialTheme.typography.bodySmall, color = glass.primaryInk)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$fuzzy", style = MaterialTheme.typography.headlineMedium, color = glass.primaryInk)
            Text("Fuzzy", style = MaterialTheme.typography.bodySmall, color = glass.primaryInk)
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Button(
          onClick = onWalkAgain,
          colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
          modifier = Modifier.weight(1f)
        ) {
          Text("Walk Again", color = Color.White)
        }
        OutlinedButton(
          onClick = onBackToStudio,
          modifier = Modifier.weight(1f),
          border = BorderStroke(1.dp, glass.hairlineColor)
        ) {
          Text("Studio", color = glass.primaryInk)
        }
      }
    }
  }
}

@Composable
private fun SessionHistoryCard(session: RecallSessionEntity) {
  val glass = LocalMineuraGlass.current
  val dateStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(session.completedAt))
  val pct = if (session.totalStations > 0) (session.recalledCount * 100) / session.totalStations else 0
  MineuraGlassCard(cornerRadius = 18.dp) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(text = session.palaceName, style = MaterialTheme.typography.titleSmall, color = glass.primaryInk)
        Text(
          text = "${session.mode} • $dateStr",
          style = MaterialTheme.typography.bodySmall,
          color = glass.secondaryInk
        )
      }
      Surface(
        shape = CircleShape,
        color = if (pct >= 80) EmeraldAccent else CoralPrimary
      ) {
        Text(
          text = "${session.recalledCount}/${session.totalStations} ($pct%)",
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
      }
    }
  }
}
