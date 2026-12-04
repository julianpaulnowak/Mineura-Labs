package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MineuraCatalog
import com.example.ui.MiloGuideState
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.IvorySurface
import com.example.ui.theme.LocalMineuraGlass
import com.example.ui.theme.MineuraGlassCard
import com.example.ui.theme.NavyDeep

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MiloGuideDock(
  miloState: MiloGuideState,
  onToggleBubble: () -> Unit,
  onMinimize: () -> Unit,
  onStartTour: () -> Unit,
  onPrevTour: () -> Unit,
  onNextTour: () -> Unit,
  onAskSceneIdea: () -> Unit,
  onAskCoachTip: () -> Unit,
  onJumpExamples: () -> Unit,
  modifier: Modifier = Modifier
) {
  val glass = LocalMineuraGlass.current

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.End,
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    AnimatedVisibility(
      visible = miloState.isBubbleOpen,
      enter = fadeIn() + scaleIn(initialScale = 0.92f) + slideInVertically { it / 5 },
      exit = fadeOut() + scaleOut(targetScale = 0.92f) + slideOutVertically { it / 5 }
    ) {
      MineuraGlassCard(
        modifier = Modifier.widthIn(max = 264.dp),
        cornerRadius = 20.dp
      ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Text(
                text = "MILO",
                style = MaterialTheme.typography.labelSmall,
                color = CoralPrimary
              )
              Surface(
                shape = CircleShape,
                color = glass.subCardFill,
                border = BorderStroke(1.dp, glass.hairlineColor)
              ) {
                Text(
                  text = miloState.badge,
                  style = MaterialTheme.typography.labelSmall,
                  color = glass.primaryInk,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
            IconButton(
              onClick = onMinimize,
              modifier = Modifier
                .size(32.dp)
                .testTag("milo_close_button")
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Minimize Milo guide",
                tint = glass.primaryInk,
                modifier = Modifier.size(16.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = miloState.title,
            style = MaterialTheme.typography.titleSmall,
            color = glass.primaryInk
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = miloState.message,
            style = MaterialTheme.typography.bodySmall,
            color = glass.secondaryInk
          )
          Spacer(modifier = Modifier.height(8.dp))

          val tourIdx = miloState.tourStepIndex
          if (tourIdx != null) {
            val isLast = tourIdx >= MineuraCatalog.tourSteps.lastIndex
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              if (tourIdx > 0) {
                OutlinedButton(
                  onClick = onPrevTour,
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  border = BorderStroke(1.dp, glass.hairlineColor),
                  modifier = Modifier
                    .height(32.dp)
                    .testTag("milo_prev_tour_button")
                ) {
                  Text("Back", style = MaterialTheme.typography.labelSmall, color = glass.primaryInk)
                }
              }
              Button(
                onClick = onNextTour,
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier
                  .height(32.dp)
                  .testTag("milo_next_tour_button")
              ) {
                Text(
                  text = if (isLast) "Done" else "Next →",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White
                )
              }
            }
          } else {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Button(
                onClick = onStartTour,
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                  .height(30.dp)
                  .testTag("milo_start_tour_button")
              ) {
                Text("Tour", style = MaterialTheme.typography.labelSmall, color = Color.White)
              }
              OutlinedButton(
                onClick = onAskSceneIdea,
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                border = BorderStroke(1.dp, glass.hairlineColor),
                modifier = Modifier
                  .height(30.dp)
                  .testTag("milo_scene_spark_button")
              ) {
                Text("Spark", style = MaterialTheme.typography.labelSmall, color = glass.primaryInk)
              }
              OutlinedButton(
                onClick = onAskCoachTip,
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                border = BorderStroke(1.dp, glass.hairlineColor),
                modifier = Modifier
                  .height(30.dp)
                  .testTag("milo_coach_tip_button")
              ) {
                Text("Tip", style = MaterialTheme.typography.labelSmall, color = glass.primaryInk)
              }
              OutlinedButton(
                onClick = onJumpExamples,
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                border = BorderStroke(1.dp, glass.hairlineColor),
                modifier = Modifier
                  .height(30.dp)
                  .testTag("milo_examples_button")
              ) {
                Text("Templates", style = MaterialTheme.typography.labelSmall, color = glass.primaryInk)
              }
            }
          }
        }
      }
    }

    // Compact Frosted Floating Milo Chip
    Box {
      Surface(
        shape = CircleShape,
        color = NavyDeep.copy(alpha = 0.88f),
        border = BorderStroke(1.2.dp, glass.rimBrush),
        shadowElevation = 5.dp,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clip(CircleShape)
          .clickable(onClick = onToggleBubble)
          .testTag("milo_trigger_button")
      ) {
        Row(
          modifier = Modifier.padding(start = 5.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(Color(0xFFFFF7E6)),
            contentAlignment = Alignment.Center
          ) {
            MiloOctopusAvatar(modifier = Modifier.size(28.dp))
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (miloState.isBubbleOpen) "Close" else "Milo",
            style = MaterialTheme.typography.labelMedium,
            color = IvorySurface,
            fontWeight = FontWeight.Bold
          )
        }
      }
      if (!miloState.isBubbleOpen && miloState.hasUnreadPulse) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .size(11.dp)
            .clip(CircleShape)
            .background(CoralPrimary)
            .border(1.5.dp, IvorySurface, CircleShape)
        )
      }
    }
  }
}
