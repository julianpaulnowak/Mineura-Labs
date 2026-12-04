package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BackdropTheme
import com.example.ui.MineuraUiState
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MethodScreen(
  uiState: MineuraUiState,
  onSelectBackdropTheme: (BackdropTheme) -> Unit,
  onExportJson: () -> Unit,
  onImportJson: () -> Unit,
  modifier: Modifier = Modifier
) {
  val glass = LocalMineuraGlass.current
  val haptic = LocalHapticFeedback.current
  val context = LocalContext.current
  val igUrl = stringResource(R.string.instagram_url)
  val totalPalaces = uiState.palaces.size
  val totalStations = uiState.palaces.sumOf { it.stations.size }
  val masteredStations = uiState.palaces.sumOf { p -> p.stations.count { it.masteryLevel >= 3 } }
  val totalReviews = uiState.palaces.sumOf { p -> p.stations.sumOf { it.recallCount } }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 820.dp)
        .align(Alignment.TopCenter),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // 1. Background & Frosted Glass Theme Settings
      item(key = "appearance_settings") {
        MineuraGlassCard {
          Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(
                imageVector = Icons.Filled.Palette,
                contentDescription = null,
                tint = CoralPrimary,
                modifier = Modifier.size(20.dp)
              )
              Text(
                text = "Hintergrund & Darstellung",
                style = MaterialTheme.typography.titleLarge,
                color = glass.primaryInk
              )
            }
            Text(
              text = "Wähle deinen Hintergrund – Senfgelb ist die Originaleinstellung von Mineura mit gefrostetem Glaseffekt.",
              style = MaterialTheme.typography.bodySmall,
              color = glass.secondaryInk
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              BackdropTheme.entries.forEach { option ->
                val selected = uiState.backdropTheme == option
                val swatchColor = when (option) {
                  BackdropTheme.MUSTARD -> AmberGold
                  BackdropTheme.WHITE -> Color(0xFFFFFFFF)
                  BackdropTheme.BLACK -> Color(0xFF0A111D)
                }
                Surface(
                  modifier = Modifier
                    .weight(1f)
                    .clickable {
                      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                      onSelectBackdropTheme(option)
                    }
                    .testTag("theme_option_${option.key}"),
                  shape = RoundedCornerShape(16.dp),
                  color = if (selected) CoralPrimary.copy(alpha = 0.14f) else glass.subCardFill,
                  border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) CoralPrimary else glass.hairlineColor
                  )
                ) {
                  Column(
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                  ) {
                    Box(
                      modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(1.5.dp, glass.primaryInk.copy(alpha = 0.35f), CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      if (selected) {
                        Icon(
                          imageVector = Icons.Filled.Check,
                          contentDescription = "Selected",
                          tint = if (option == BackdropTheme.BLACK) Color.White else InkNavy,
                          modifier = Modifier.size(18.dp)
                        )
                      }
                    }
                    Text(
                      text = option.label,
                      style = MaterialTheme.typography.labelLarge,
                      color = glass.primaryInk
                    )
                    Text(
                      text = option.subtitle,
                      style = MaterialTheme.typography.labelSmall,
                      color = glass.secondaryInk
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 2. Method Intro
      item(key = "method_intro") {
        MineuraGlassCard {
          Column(modifier = Modifier.padding(20.dp)) {
            Surface(
              shape = CircleShape,
              color = CoralSoftBg.copy(alpha = if (glass.isDark) 0.2f else 0.9f),
              border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f))
            ) {
              Text(
                text = "ARCHITECTURE & PRIVACY",
                style = MaterialTheme.typography.labelSmall,
                color = if (glass.isDark) Color(0xFFFFA58F) else Color(0xFFC93818),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "Why space makes memory effortless",
              style = MaterialTheme.typography.headlineMedium,
              color = glass.primaryInk
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Humans are naturally wired for spatial navigation. By linking abstract facts to distinct rooms and landmarks, recall becomes a visual walk rather than rote repetition.",
              style = MaterialTheme.typography.bodyMedium,
              color = glass.secondaryInk
            )
          }
        }
      }

      // 3. Three Rules
      item(key = "three_rules") {
        MineuraGlassCard {
          Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Three Rules for Strong Stations",
              style = MaterialTheme.typography.titleLarge,
              color = glass.primaryInk
            )
            Text(
              text = "Keep each station clean so your mental walk stays fast.",
              style = MaterialTheme.typography.bodySmall,
              color = glass.secondaryInk
            )
            MethodBullet(
              title = "One spot, one focus:",
              body = "Avoid cramming five unrelated facts into one corner."
            )
            MethodBullet(
              title = "Make the scene vivid:",
              body = "Movement, unusual scale, color, or light sticks far better than plain text."
            )
            MethodBullet(
              title = "Keep the route fixed:",
              body = "Always walk in the same order so no station is skipped."
            )
          }
        }
      }

      // 4. Local Storage & Backups
      item(key = "local_storage_backup") {
        MineuraGlassCard {
          Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = "On-Device Storage & Portable Backups",
              style = MaterialTheme.typography.titleLarge,
              color = glass.primaryInk
            )
            Text(
              text = "No external database or login server required. Your palaces save automatically on your phone and share the same JSON format as mineura-labs.neocities.org.",
              style = MaterialTheme.typography.bodyMedium,
              color = glass.secondaryInk
            )

            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              color = glass.subCardFill,
              border = BorderStroke(1.dp, glass.hairlineColor)
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
              ) {
                StatCell("$totalPalaces", "Palaces")
                StatCell("$totalStations", "Stations")
                StatCell("$masteredStations", "Mastered")
                StatCell("$totalReviews", "Recalls")
              }
            }

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Button(
                onClick = onExportJson,
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                modifier = Modifier.testTag("export_json_button")
              ) {
                Icon(Icons.Filled.Download, contentDescription = null, tint = IvorySurface, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export JSON", color = IvorySurface)
              }
              OutlinedButton(
                onClick = onImportJson,
                border = BorderStroke(1.dp, glass.hairlineColor),
                modifier = Modifier.testTag("import_json_button")
              ) {
                Icon(Icons.Filled.UploadFile, contentDescription = null, tint = glass.primaryInk, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Import JSON", color = glass.primaryInk)
              }
            }
          }
        }
      }

      // 5. Mineura Brand Footer
      item(key = "mineura_footer") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = InkNavy.copy(alpha = 0.90f),
          border = BorderStroke(1.2.dp, CoralPrimary.copy(alpha = 0.65f))
        ) {
          Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_mineura_palace_logo),
                contentDescription = "Mineura Memory Palace Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(54.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .border(1.5.dp, IvorySurface.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
              )
              Column {
                Text(
                  text = "MINEURA",
                  style = MaterialTheme.typography.titleLarge,
                  color = IvorySurface
                )
                Text(
                  text = stringResource(R.string.tagline),
                  style = MaterialTheme.typography.bodySmall,
                  color = IvorySurface.copy(alpha = 0.78f)
                )
              }
            }

            OutlinedButton(
              onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(igUrl))
                context.startActivity(intent)
              },
              border = BorderStroke(1.2.dp, AmberBright),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberBright),
              modifier = Modifier.testTag("instagram_contact_button")
            ) {
              Text("Instagram: ${stringResource(R.string.instagram_handle)}", fontWeight = FontWeight.Bold)
              Spacer(modifier = Modifier.width(6.dp))
              Icon(Icons.Filled.OpenInNew, contentDescription = "Open Mineura Labs Instagram", modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MethodBullet(title: String, body: String) {
  val glass = LocalMineuraGlass.current
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = glass.subCardFill,
    border = BorderStroke(1.dp, glass.hairlineColor)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(text = title, style = MaterialTheme.typography.titleSmall, color = glass.primaryInk)
      Text(text = body, style = MaterialTheme.typography.bodySmall, color = glass.secondaryInk)
    }
  }
}

@Composable
private fun StatCell(value: String, label: String) {
  val glass = LocalMineuraGlass.current
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      color = EmeraldAccent
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = glass.primaryInk
    )
  }
}
