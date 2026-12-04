package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.EncodingCoachTip
import com.example.data.model.ExamplePalaceTemplate
import com.example.data.model.MineuraCatalog
import com.example.ui.components.MineuraEmblemCanvas
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoftBg
import com.example.ui.theme.LocalMineuraGlass
import com.example.ui.theme.MineuraGlassCard

@Composable
fun ExamplesScreen(
  highlightedSectionId: String?,
  onLoadTemplate: (ExamplePalaceTemplate) -> Unit,
  modifier: Modifier = Modifier
) {
  val glass = LocalMineuraGlass.current
  var expandedTipId by remember { mutableStateOf<String?>(MineuraCatalog.encodingCoachTips.firstOrNull()?.id) }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 820.dp)
        .align(Alignment.TopCenter),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item(key = "examples_header") {
        MineuraGlassCard(highlighted = highlightedSectionId == "examples_header") {
          Column(modifier = Modifier.padding(20.dp)) {
            Surface(
              shape = CircleShape,
              color = CoralSoftBg.copy(alpha = if (glass.isDark) 0.2f else 0.9f),
              border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f))
            ) {
              Text(
                text = "PRACTICAL PLAYBOOK",
                style = MaterialTheme.typography.labelSmall,
                color = if (glass.isDark) Color(0xFFFFA58F) else Color(0xFFC93818),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "How to apply Mineura in real life",
              style = MaterialTheme.typography.headlineMedium,
              color = glass.primaryInk
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "A memory palace works best when every station has a fixed physical spot and an exaggerated, unforgettable mental image. Load any ready-made template below straight into your studio.",
              style = MaterialTheme.typography.bodyMedium,
              color = glass.secondaryInk
            )
          }
        }
      }

      items(MineuraCatalog.exampleTemplates, key = { it.id }) { template ->
        ExampleTemplateCard(
          template = template,
          onLoad = { onLoadTemplate(template) }
        )
      }

      item(key = "coach_header") {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Visual Encoding Coach",
          style = MaterialTheme.typography.headlineSmall,
          color = glass.backdropText
        )
        Text(
          text = "Tap any Method of Loci technique below for practical guidance.",
          style = MaterialTheme.typography.bodySmall,
          color = glass.backdropText.copy(alpha = 0.80f)
        )
      }

      items(MineuraCatalog.encodingCoachTips, key = { it.id }) { tip ->
        EncodingTipAccordion(
          tip = tip,
          expanded = expandedTipId == tip.id,
          onToggle = {
            expandedTipId = if (expandedTipId == tip.id) null else tip.id
          }
        )
      }
    }
  }
}

@Composable
private fun ExampleTemplateCard(
  template: ExamplePalaceTemplate,
  onLoad: () -> Unit
) {
  val glass = LocalMineuraGlass.current
  MineuraGlassCard {
    Column(modifier = Modifier.padding(18.dp)) {
      MineuraEmblemCanvas(
        variant = template.artVariant,
        modifier = Modifier
          .fillMaxWidth()
          .height(138.dp)
          .clip(RoundedCornerShape(14.dp))
          .border(1.dp, glass.hairlineColor, RoundedCornerShape(14.dp))
      )
      Spacer(modifier = Modifier.height(12.dp))
      Surface(
        shape = CircleShape,
        color = CoralSoftBg.copy(alpha = if (glass.isDark) 0.2f else 0.9f),
        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.35f))
      ) {
        Text(
          text = template.badge.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = if (glass.isDark) Color(0xFFFFA58F) else Color(0xFFC93818),
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = template.title,
        style = MaterialTheme.typography.titleLarge,
        color = glass.primaryInk
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = template.summary,
        style = MaterialTheme.typography.bodyMedium,
        color = glass.secondaryInk
      )
      Spacer(modifier = Modifier.height(12.dp))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        template.stations.forEach { st ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = glass.subCardFill,
            border = BorderStroke(1.dp, glass.hairlineColor)
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = st.place,
                style = MaterialTheme.typography.titleSmall,
                color = glass.primaryInk
              )
              Text(
                text = st.cue,
                style = MaterialTheme.typography.bodySmall,
                color = glass.primaryInk
              )
              Text(
                text = st.content,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = glass.secondaryInk
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      Button(
        onClick = onLoad,
        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("load_template_${template.id}")
      ) {
        Text("Load Into My Studio", color = Color.White, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun EncodingTipAccordion(
  tip: EncodingCoachTip,
  expanded: Boolean,
  onToggle: () -> Unit
) {
  val glass = LocalMineuraGlass.current
  MineuraGlassCard(
    cornerRadius = 18.dp,
    modifier = Modifier.clickable(onClick = onToggle)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Filled.Lightbulb,
          contentDescription = null,
          tint = CoralPrimary,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(text = tip.title, style = MaterialTheme.typography.titleSmall, color = glass.primaryInk)
          Text(text = tip.subtitle, style = MaterialTheme.typography.bodySmall, color = glass.secondaryInk)
        }
        Icon(
          imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
          contentDescription = if (expanded) "Collapse tip" else "Expand tip",
          tint = glass.primaryInk
        )
      }
      AnimatedVisibility(visible = expanded) {
        Column {
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = tip.detail,
            style = MaterialTheme.typography.bodyMedium,
            color = glass.secondaryInk
          )
        }
      }
    }
  }
}
