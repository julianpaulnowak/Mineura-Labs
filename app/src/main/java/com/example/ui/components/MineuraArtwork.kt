package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.StationEntity
import com.example.data.model.ArtVariant
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CoralCheek
import com.example.ui.theme.CoralHighlight
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.InkNavy
import com.example.ui.theme.IvorySurface
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PeachWalkBg
import com.example.ui.theme.SandSurface
import com.example.ui.theme.SkyCardBg
import com.example.ui.theme.SkyEye

@Composable
fun MiloOctopusAvatar(
  modifier: Modifier = Modifier,
  animated: Boolean = true
) {
  val transition = rememberInfiniteTransition(label = "milo_float")
  val bobOffset by transition.animateFloat(
    initialValue = -2.5f,
    targetValue = 2.5f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "milo_bob"
  )
  val tiltAngle by transition.animateFloat(
    initialValue = -2.2f,
    targetValue = 2.2f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "milo_tilt"
  )

  val dy = if (animated) bobOffset else 0f
  val angle = if (animated) tiltAngle else 0f

  Canvas(
    modifier = modifier.semantics {
      contentDescription = "Milo the Coral Octopus guide"
    }
  ) {
    val scale = minOf(size.width, size.height) / 120f
    fun x(v: Float) = v * scale
    fun y(v: Float) = (v + dy) * scale
    val strokeW = 4.2f * scale

    rotate(degrees = angle, pivot = Offset(size.width / 2f, size.height / 2f)) {
      // Tentacles
      val t1 = Path().apply {
        moveTo(x(31f), y(71f))
        cubicTo(x(19f), y(77f), x(15f), y(91f), x(24f), y(96f))
        cubicTo(x(30f), y(99f), x(36f), y(91f), x(38f), y(80f))
      }
      val t2 = Path().apply {
        moveTo(x(44f), y(76f))
        cubicTo(x(39f), y(89f), x(41f), y(103f), x(49f), y(104f))
        cubicTo(x(55f), y(105f), x(57f), y(93f), x(55f), y(78f))
      }
      val t3 = Path().apply {
        moveTo(x(65f), y(78f))
        cubicTo(x(63f), y(93f), x(66f), y(105f), x(72f), y(104f))
        cubicTo(x(80f), y(103f), x(81f), y(89f), x(76f), y(76f))
      }
      val t4 = Path().apply {
        moveTo(x(82f), y(72f))
        cubicTo(x(92f), y(78f), x(102f), y(69f), x(105f), y(61f))
        cubicTo(x(107f), y(55f), x(100f), y(52f), x(94f), y(58f))
        cubicTo(x(90f), y(62f), x(87f), y(65f), x(84f), y(66f))
      }

      listOf(t1, t2, t3, t4).forEach { tentacle ->
        drawPath(path = tentacle, color = CoralPrimary)
        drawPath(
          path = tentacle,
          color = InkNavy,
          style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
      }

      // Soft Coral Head
      val headPath = Path().apply {
        moveTo(x(26f), y(54f))
        cubicTo(x(26f), y(28f), x(94f), y(28f), x(94f), y(54f))
        cubicTo(x(94f), y(70f), x(84f), y(78f), x(60f), y(78f))
        cubicTo(x(36f), y(78f), x(26f), y(70f), x(26f), y(54f))
        close()
      }
      drawPath(path = headPath, color = CoralPrimary)
      drawPath(
        path = headPath,
        color = InkNavy,
        style = Stroke(width = 4.5f * scale, join = StrokeJoin.Round)
      )

      // Forehead highlight
      rotate(degrees = -18f, pivot = Offset(x(46f), y(39f))) {
        drawOval(
          color = CoralHighlight.copy(alpha = 0.85f),
          topLeft = Offset(x(37f), y(34.5f)),
          size = Size(x(18f), 9f * scale)
        )
      }

      // Rosy cheeks
      drawOval(
        color = CoralCheek,
        topLeft = Offset(x(32.5f), y(57.8f)),
        size = Size(11f * scale, 6.4f * scale)
      )
      drawOval(
        color = CoralCheek,
        topLeft = Offset(x(76.5f), y(57.8f)),
        size = Size(11f * scale, 6.4f * scale)
      )

      // Big bright blue eyes
      listOf(Offset(x(47f), y(52f)), Offset(x(73f), y(52f))).forEachIndexed { idx, center ->
        drawCircle(color = Color.White, radius = 8.5f * scale, center = center)
        drawCircle(
          color = InkNavy,
          radius = 8.5f * scale,
          center = center,
          style = Stroke(width = 3f * scale)
        )
        val irisX = if (idx == 0) x(48f) else x(72f)
        val irisCenter = Offset(irisX, y(52f))
        drawCircle(color = CobaltBlue, radius = 5.2f * scale, center = irisCenter)
        drawCircle(color = SkyEye, radius = 2.7f * scale, center = irisCenter)
        val sparkleX = if (idx == 0) x(46f) else x(70f)
        drawCircle(color = Color.White, radius = 2f * scale, center = Offset(sparkleX, y(49.5f)))
      }

      // Happy smile
      val smile = Path().apply {
        moveTo(x(54f), y(63f))
        quadraticTo(x(60f), y(69f), x(66f), y(63f))
      }
      drawPath(
        path = smile,
        color = InkNavy,
        style = Stroke(width = 3.4f * scale, cap = StrokeCap.Round)
      )
    }
  }
}

@Composable
fun MineuraEmblemCanvas(
  variant: ArtVariant,
  modifier: Modifier = Modifier
) {
  Canvas(
    modifier = modifier.semantics {
      contentDescription = "${variant.label} Mineura illustration"
    }
  ) {
    val sx = size.width / 360f
    val sy = size.height / 240f
    fun x(v: Float) = v * sx
    fun y(v: Float) = v * sy
    val strokeW = 3.8f * minOf(sx, sy)

    when (variant) {
      ArtVariant.WALK -> {
        drawRect(color = PeachWalkBg)
        drawCircle(
          color = CoralPrimary.copy(alpha = 0.85f),
          radius = 28f * minOf(sx, sy),
          center = Offset(x(290f), y(48f))
        )
        val floor = Path().apply {
          moveTo(x(45f), y(192f))
          lineTo(x(180f), y(126f))
          lineTo(x(315f), y(192f))
          lineTo(x(180f), y(224f))
          close()
        }
        drawPath(floor, IvorySurface)
        drawPath(floor, InkNavy, style = Stroke(strokeW, join = StrokeJoin.Round))

        val arch = Path().apply {
          moveTo(x(90f), y(185f))
          lineTo(x(90f), y(92f))
          cubicTo(x(90f), y(44f), x(174f), y(44f), x(174f), y(92f))
          lineTo(x(174f), y(185f))
        }
        drawPath(arch, IvorySurface)
        drawPath(arch, InkNavy, style = Stroke(strokeW, cap = StrokeCap.Round))

        drawRoundRect(
          color = NavyDeep,
          topLeft = Offset(x(206f), y(76f)),
          size = Size(x(44f), y(72f)),
          cornerRadius = CornerRadius(6f * sx, 6f * sy)
        )
        val roof = Path().apply {
          moveTo(x(228f), y(44f))
          lineTo(x(216f), y(68f))
          lineTo(x(240f), y(68f))
          close()
        }
        drawPath(roof, CoralPrimary)
        drawPath(roof, InkNavy, style = Stroke(3f * minOf(sx, sy), join = StrokeJoin.Round))
        drawCircle(
          color = EmeraldAccent,
          radius = 14f * minOf(sx, sy),
          center = Offset(x(132f), y(128f))
        )
      }

      ArtVariant.CARDS -> {
        drawRect(color = SkyCardBg)
        val r1 = CornerRadius(14f * sx, 14f * sy)
        drawRoundRect(IvorySurface, Offset(x(44f), y(48f)), Size(x(126f), y(144f)), r1)
        drawRoundRect(InkNavy, Offset(x(44f), y(48f)), Size(x(126f), y(144f)), r1, style = Stroke(strokeW))

        drawRoundRect(AmberBright, Offset(x(118f), y(62f)), Size(x(126f), y(144f)), r1)
        drawRoundRect(InkNavy, Offset(x(118f), y(62f)), Size(x(126f), y(144f)), r1, style = Stroke(strokeW))

        drawRoundRect(NavyDeep, Offset(x(192f), y(48f)), Size(x(126f), y(144f)), r1)
        drawCircle(CoralPrimary, 22f * minOf(sx, sy), Offset(x(255f), y(106f)))
        drawRoundRect(
          color = IvorySurface,
          topLeft = Offset(x(218f), y(142f)),
          size = Size(x(74f), y(10f)),
          cornerRadius = CornerRadius(5f * sx, 5f * sy)
        )
      }

      ArtVariant.PALACE -> {
        drawRect(color = AmberGold)
        drawCircle(
          color = CoralPrimary.copy(alpha = 0.28f),
          radius = 24f * minOf(sx, sy),
          center = Offset(x(292f), y(46f))
        )
        drawOval(
          color = Color(0xFFFFF8E3),
          topLeft = Offset(x(68f), y(154f)),
          size = Size(x(224f), y(60f))
        )
        drawOval(
          color = InkNavy,
          topLeft = Offset(x(68f), y(154f)),
          size = Size(x(224f), y(60f)),
          style = Stroke(strokeW)
        )
        val terrace = Path().apply {
          moveTo(x(94f), y(154f))
          lineTo(x(180f), y(114f))
          lineTo(x(266f), y(154f))
          lineTo(x(180f), y(190f))
          close()
        }
        drawPath(terrace, IvorySurface)
        drawPath(terrace, InkNavy, style = Stroke(strokeW, join = StrokeJoin.Round))

        val towerRadius = CornerRadius(8f * sx, 8f * sy)
        drawRoundRect(IvorySurface, Offset(x(152f), y(62f)), Size(x(56f), y(76f)), towerRadius)
        drawRoundRect(InkNavy, Offset(x(152f), y(62f)), Size(x(56f), y(76f)), towerRadius, style = Stroke(strokeW))

        val dome = Path().apply {
          moveTo(x(146f), y(62f))
          quadraticTo(x(180f), y(26f), x(214f), y(62f))
          close()
        }
        drawPath(dome, SandSurface)
        drawPath(dome, InkNavy, style = Stroke(strokeW, join = StrokeJoin.Round))

        val pennant = Path().apply {
          moveTo(x(180f), y(10f))
          lineTo(x(169f), y(30f))
          lineTo(x(191f), y(30f))
          close()
        }
        drawPath(pennant, CoralPrimary)
        drawPath(pennant, InkNavy, style = Stroke(2.5f * minOf(sx, sy), join = StrokeJoin.Round))
      }
    }
  }
}

/**
 * Interactive Spatial Loci Route Map showing connected stepping-stone stations along a winding palace trail.
 * Uses airy frosted glass nodes and glowing mastery connectors.
 */
@Composable
fun LociRouteMapView(
  stations: List<StationEntity>,
  onEditStation: (StationEntity) -> Unit,
  onWalkFromStation: (StationEntity) -> Unit,
  onQuickGrade: (StationEntity, com.example.data.model.RecallGrade) -> Unit,
  modifier: Modifier = Modifier
) {
  var selectedId by remember(stations) {
    mutableStateOf<String?>(stations.firstOrNull()?.id)
  }
  var peekedIds by remember {
    mutableStateOf<Set<String>>(emptySet())
  }
  val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
  val glass = com.example.ui.theme.LocalMineuraGlass.current

  com.example.ui.theme.MineuraGlassCard(
    modifier = modifier,
    cornerRadius = 24.dp,
    useSubSurface = true
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
      Text(
        text = "INTERACTIVE LOCI TRAIL",
        style = MaterialTheme.typography.labelSmall,
        color = CoralPrimary
      )
      Text(
        text = "Tap any station node to peek its memory or start walking from there",
        style = MaterialTheme.typography.bodySmall,
        color = glass.secondaryInk
      )
      Spacer(modifier = Modifier.height(14.dp))

      stations.forEachIndexed { index, station ->
        val isLeft = index % 2 == 0
        val isSelected = selectedId == station.id
        val isPeeked = peekedIds.contains(station.id)
        val isMastered = station.masteryLevel >= 3

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = if (isLeft) Arrangement.Start else Arrangement.End
        ) {
          Surface(
            modifier = Modifier
              .fillMaxWidth(if (isSelected) 0.94f else 0.84f)
              .clickable {
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                selectedId = if (isSelected) null else station.id
              },
            shape = RoundedCornerShape(18.dp),
            color = glass.cardFill,
            border = if (isSelected) {
              androidx.compose.foundation.BorderStroke(2.dp, CoralPrimary)
            } else {
              androidx.compose.foundation.BorderStroke(1.2.dp, glass.rimBrush)
            },
            shadowElevation = if (isSelected) 5.dp else 2.dp
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isMastered) EmeraldAccent else CoralPrimary),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = station.place,
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.primaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = station.cue,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.secondaryInk,
                    maxLines = if (isSelected) 4 else 2,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Mastery level ${station.masteryLevel}",
                    tint = if (isMastered) EmeraldAccent else AmberGold,
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(modifier = Modifier.width(2.dp))
                  Text(
                    text = "${station.masteryLevel}/5",
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.primaryInk
                  )
                }
              }

              androidx.compose.animation.AnimatedVisibility(visible = isSelected) {
                Column(
                  modifier = Modifier.padding(top = 10.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Surface(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable {
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                        peekedIds = if (isPeeked) peekedIds - station.id else peekedIds + station.id
                      },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isPeeked) EmeraldAccent.copy(alpha = 0.16f) else glass.subCardFill,
                    border = androidx.compose.foundation.BorderStroke(
                      1.dp,
                      if (isPeeked) EmeraldAccent else glass.hairlineColor
                    )
                  ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                      Text(
                        text = if (isPeeked) "STORED MEMORY (TAP TO HIDE)" else "TAP TO PEEK STORED MEMORY",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPeeked) EmeraldAccent else CoralPrimary
                      )
                      if (isPeeked) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                          text = station.content,
                          style = MaterialTheme.typography.bodySmall,
                          color = glass.primaryInk
                        )
                      }
                    }
                  }

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                  ) {
                    androidx.compose.material3.Button(
                      onClick = { onWalkFromStation(station) },
                      colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                      contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                      modifier = Modifier.height(34.dp)
                    ) {
                      Text("Walk Here", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                    androidx.compose.material3.OutlinedButton(
                      onClick = {
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        onQuickGrade(station, com.example.data.model.RecallGrade.NAILED)
                      },
                      border = androidx.compose.foundation.BorderStroke(1.dp, glass.hairlineColor),
                      contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                      modifier = Modifier.height(34.dp)
                    ) {
                      Text("Nailed", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                    }
                    androidx.compose.material3.OutlinedButton(
                      onClick = { onEditStation(station) },
                      border = androidx.compose.foundation.BorderStroke(1.dp, glass.hairlineColor),
                      contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                      modifier = Modifier.height(34.dp)
                    ) {
                      Text("Edit", style = MaterialTheme.typography.labelSmall, color = glass.primaryInk)
                    }
                  }
                }
              }
            }
          }
        }

        if (index < stations.lastIndex) {
          val nextMastered = stations[index + 1].masteryLevel >= 3
          Canvas(
            modifier = Modifier
              .fillMaxWidth()
              .height(26.dp)
          ) {
            val startX = if (isLeft) size.width * 0.25f else size.width * 0.75f
            val endX = if (isLeft) size.width * 0.75f else size.width * 0.25f
            val path = Path().apply {
              moveTo(startX, 0f)
              cubicTo(startX, size.height * 0.6f, endX, size.height * 0.4f, endX, size.height)
            }
            drawPath(
              path = path,
              color = if (isMastered && nextMastered) EmeraldAccent else glass.primaryInk.copy(alpha = 0.35f),
              style = Stroke(
                width = 4f,
                pathEffect = if (isMastered && nextMastered) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                cap = StrokeCap.Round
              )
            )
          }
        }
      }
    }
  }
}

/**
 * Custom Canvas 5-Axis Sensory Diversity Radar Graphic showing how balanced the palace's sensory anchors are.
 */
@Composable
fun SensoryMixRadarGraphic(
  stations: List<StationEntity>,
  modifier: Modifier = Modifier
) {
  val glass = com.example.ui.theme.LocalMineuraGlass.current
  val anchors = com.example.data.model.SensoryAnchor.entries
  val counts = anchors.map { anchor ->
    stations.count { com.example.data.model.SensoryAnchor.fromKey(it.sensoryAnchor) == anchor }
  }
  val maxCount = (counts.maxOrNull() ?: 1).coerceAtLeast(1)

  com.example.ui.theme.MineuraGlassCard(
    modifier = modifier,
    cornerRadius = 22.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Canvas(
        modifier = Modifier
          .size(116.dp)
          .semantics { contentDescription = "Sensory diversity radar chart" }
      ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension * 0.42f
        val angleStep = (2.0 * Math.PI / anchors.size).toFloat()

        // Concentric pentagons
        listOf(0.35f, 0.68f, 1.0f).forEach { ring ->
          val ringPath = Path()
          anchors.indices.forEach { i ->
            val a = -Math.PI.toFloat() / 2f + i * angleStep
            val px = cx + kotlin.math.cos(a) * radius * ring
            val py = cy + kotlin.math.sin(a) * radius * ring
            if (i == 0) ringPath.moveTo(px, py) else ringPath.lineTo(px, py)
          }
          ringPath.close()
          drawPath(
            path = ringPath,
            color = glass.primaryInk.copy(alpha = 0.16f),
            style = Stroke(width = 1.6f)
          )
        }

        // Spokes
        anchors.indices.forEach { i ->
          val a = -Math.PI.toFloat() / 2f + i * angleStep
          drawLine(
            color = glass.primaryInk.copy(alpha = 0.16f),
            start = Offset(cx, cy),
            end = Offset(cx + kotlin.math.cos(a) * radius, cy + kotlin.math.sin(a) * radius),
            strokeWidth = 1.4f
          )
        }

        // Data polygon
        val dataPath = Path()
        val points = anchors.indices.map { i ->
          val a = -Math.PI.toFloat() / 2f + i * angleStep
          val norm = (counts[i].toFloat() / maxCount.toFloat()).coerceIn(0.18f, 1.0f)
          Offset(
            x = cx + kotlin.math.cos(a) * radius * norm,
            y = cy + kotlin.math.sin(a) * radius * norm
          )
        }
        points.forEachIndexed { idx, pt ->
          if (idx == 0) dataPath.moveTo(pt.x, pt.y) else dataPath.lineTo(pt.x, pt.y)
        }
        dataPath.close()
        drawPath(path = dataPath, color = CoralPrimary.copy(alpha = 0.28f))
        drawPath(path = dataPath, color = CoralPrimary, style = Stroke(width = 3f, join = StrokeJoin.Round))
        points.forEach { pt ->
          drawCircle(color = IvorySurface, radius = 4.5f, center = pt)
          drawCircle(color = CoralPrimary, radius = 3f, center = pt)
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
          text = "SENSORY MIX",
          style = MaterialTheme.typography.labelSmall,
          color = CoralPrimary
        )
        Text(
          text = "Diverse senses make recall sticky",
          style = MaterialTheme.typography.titleSmall,
          color = glass.primaryInk
        )
        anchors.forEachIndexed { idx, anchor ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = anchor.label,
              style = MaterialTheme.typography.bodySmall,
              color = glass.secondaryInk
            )
            Text(
              text = "${counts[idx]}",
              style = MaterialTheme.typography.labelMedium,
              color = if (counts[idx] > 0) EmeraldAccent else glass.secondaryInk
            )
          }
        }
      }
    }
  }
}

/**
 * Architectural Palace Constellation Horizon Graphic showing your palace stations as glowing stars/domes.
 */
@Composable
fun PalaceConstellationGraphic(
  stations: List<StationEntity>,
  modifier: Modifier = Modifier
) {
  val glass = com.example.ui.theme.LocalMineuraGlass.current
  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(58.dp)
      .semantics { contentDescription = "Memory Palace constellation progress" }
  ) {
    val count = stations.size.coerceAtLeast(1)
    val padX = 24f
    val usableW = (size.width - padX * 2).coerceAtLeast(1f)
    val points = (0 until count).map { i ->
      val frac = if (count == 1) 0.5f else i.toFloat() / (count - 1).toFloat()
      val waveY = size.height * 0.52f + kotlin.math.sin(i * 1.35f) * (size.height * 0.22f)
      Offset(padX + usableW * frac, waveY)
    }

    for (i in 0 until points.lastIndex) {
      val masteredSeg = stations.getOrNull(i)?.masteryLevel ?: 0 >= 3 &&
        stations.getOrNull(i + 1)?.masteryLevel ?: 0 >= 3
      drawLine(
        color = if (masteredSeg) EmeraldAccent.copy(alpha = 0.85f) else glass.primaryInk.copy(alpha = 0.22f),
        start = points[i],
        end = points[i + 1],
        strokeWidth = 3f,
        pathEffect = if (masteredSeg) null else PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
        cap = StrokeCap.Round
      )
    }

    points.forEachIndexed { idx, pt ->
      val lvl = stations.getOrNull(idx)?.masteryLevel ?: 0
      val nodeColor = when {
        lvl >= 3 -> EmeraldAccent
        lvl > 0 -> CoralPrimary
        else -> AmberBright
      }
      drawCircle(color = nodeColor.copy(alpha = 0.25f), radius = 14f, center = pt)
      drawCircle(color = nodeColor, radius = 7.5f, center = pt)
      drawCircle(color = IvorySurface, radius = 2.8f, center = pt)
    }
  }
}
