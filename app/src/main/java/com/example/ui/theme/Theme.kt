package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.BackdropTheme

@Immutable
data class MineuraGlassTokens(
  val theme: BackdropTheme,
  val isDark: Boolean,
  val cardFill: Color,
  val subCardFill: Color,
  val barFill: Color,
  val rimBrush: Brush,
  val hairlineColor: Color,
  val primaryInk: Color,
  val secondaryInk: Color,
  val backdropText: Color
)

val LocalMineuraGlass = staticCompositionLocalOf {
  MineuraGlassTokens(
    theme = BackdropTheme.MUSTARD,
    isDark = false,
    cardFill = Color(0xFFFFFDF7).copy(alpha = 0.76f),
    subCardFill = Color(0xFFFFF8E8).copy(alpha = 0.62f),
    barFill = Color(0xFFFFFDF7).copy(alpha = 0.80f),
    rimBrush = Brush.linearGradient(
      colors = listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.25f))
    ),
    hairlineColor = InkNavy.copy(alpha = 0.14f),
    primaryInk = InkNavy,
    secondaryInk = InkSoft,
    backdropText = InkNavy
  )
}

private val MineuraLightColors = lightColorScheme(
  primary = CoralPrimary,
  onPrimary = Color.White,
  primaryContainer = CoralSoftBg,
  onPrimaryContainer = Color(0xFF9F290F),
  secondary = NavyDeep,
  onSecondary = IvorySurface,
  secondaryContainer = SandSurface,
  onSecondaryContainer = InkNavy,
  tertiary = EmeraldAccent,
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFCCFBF1),
  onTertiaryContainer = Color(0xFF0F4C46),
  background = AmberGold,
  onBackground = InkNavy,
  surface = IvorySurface,
  onSurface = InkNavy,
  surfaceVariant = SandSurface,
  onSurfaceVariant = InkSoft,
  outline = InkNavy.copy(alpha = 0.25f),
  outlineVariant = Color(0x22101F36)
)

private val MineuraWhiteColors = MineuraLightColors.copy(
  background = Color(0xFFF7F5EE),
  surface = Color(0xFFFFFFFF),
  surfaceVariant = Color(0xFFF1EDE2)
)

private val MineuraBlackColors = darkColorScheme(
  primary = CoralPrimary,
  onPrimary = Color.White,
  primaryContainer = Color(0xFF542014),
  onPrimaryContainer = Color(0xFFFFDAD2),
  secondary = AmberBright,
  onSecondary = InkNavy,
  secondaryContainer = DarkSurfaceVariant,
  onSecondaryContainer = DarkOnSurface,
  tertiary = MintGlow,
  onTertiary = InkNavy,
  tertiaryContainer = Color(0xFF104943),
  onTertiaryContainer = Color(0xFF99F6E4),
  background = Color(0xFF080E18),
  onBackground = DarkOnSurface,
  surface = Color(0xFF132036),
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceMuted,
  outline = Color.White.copy(alpha = 0.22f),
  outlineVariant = Color.White.copy(alpha = 0.12f)
)

val MineuraShapes = Shapes(
  small = RoundedCornerShape(14.dp),
  medium = RoundedCornerShape(20.dp),
  large = RoundedCornerShape(26.dp),
  extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MineuraTheme(
  backdropTheme: BackdropTheme = BackdropTheme.MUSTARD,
  content: @Composable () -> Unit
) {
  val isDark = backdropTheme == BackdropTheme.BLACK
  val colorScheme = when (backdropTheme) {
    BackdropTheme.MUSTARD -> MineuraLightColors
    BackdropTheme.WHITE -> MineuraWhiteColors
    BackdropTheme.BLACK -> MineuraBlackColors
  }

  val glassTokens = when (backdropTheme) {
    BackdropTheme.MUSTARD -> MineuraGlassTokens(
      theme = BackdropTheme.MUSTARD,
      isDark = false,
      cardFill = Color(0xFFFFFDF8).copy(alpha = 0.74f),
      subCardFill = Color(0xFFFFF6DF).copy(alpha = 0.58f),
      barFill = Color(0xFFFFFDF8).copy(alpha = 0.78f),
      rimBrush = Brush.linearGradient(
        colors = listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0.28f))
      ),
      hairlineColor = InkNavy.copy(alpha = 0.12f),
      primaryInk = InkNavy,
      secondaryInk = InkSoft,
      backdropText = InkNavy
    )
    BackdropTheme.WHITE -> MineuraGlassTokens(
      theme = BackdropTheme.WHITE,
      isDark = false,
      cardFill = Color(0xFFFFFFFF).copy(alpha = 0.78f),
      subCardFill = Color(0xFFF3EFE4).copy(alpha = 0.68f),
      barFill = Color(0xFFFFFFFF).copy(alpha = 0.84f),
      rimBrush = Brush.linearGradient(
        colors = listOf(Color.White.copy(alpha = 0.95f), InkNavy.copy(alpha = 0.14f))
      ),
      hairlineColor = InkNavy.copy(alpha = 0.12f),
      primaryInk = InkNavy,
      secondaryInk = InkSoft,
      backdropText = InkNavy
    )
    BackdropTheme.BLACK -> MineuraGlassTokens(
      theme = BackdropTheme.BLACK,
      isDark = true,
      cardFill = Color(0xFF17253B).copy(alpha = 0.68f),
      subCardFill = Color(0xFF213452).copy(alpha = 0.56f),
      barFill = Color(0xFF111C2E).copy(alpha = 0.80f),
      rimBrush = Brush.linearGradient(
        colors = listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.08f))
      ),
      hairlineColor = Color.White.copy(alpha = 0.14f),
      primaryInk = DarkOnSurface,
      secondaryInk = DarkOnSurfaceMuted,
      backdropText = DarkOnSurface
    )
  }

  CompositionLocalProvider(LocalMineuraGlass provides glassTokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = MineuraTypography,
      shapes = MineuraShapes,
      content = content
    )
  }
}

/**
 * Ambient layered backdrop with soft radial light blobs so frosted glass surfaces glow naturally.
 */
@Composable
fun MineuraAmbientBackdrop(
  backdropTheme: BackdropTheme,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val linear = when (backdropTheme) {
      BackdropTheme.MUSTARD -> Brush.verticalGradient(
        colors = listOf(AmberBright, AmberGold, AmberDeep)
      )
      BackdropTheme.WHITE -> Brush.verticalGradient(
        colors = listOf(Color(0xFFFFFFFF), Color(0xFFF7F4EB), Color(0xFFEEE8D8))
      )
      BackdropTheme.BLACK -> Brush.verticalGradient(
        colors = listOf(Color(0xFF0A1220), Color(0xFF060A12), Color(0xFF0E182B))
      )
    }
    drawRect(brush = linear)

    val topLeftGlow = when (backdropTheme) {
      BackdropTheme.MUSTARD -> Color(0xFFFFFCE6).copy(alpha = 0.55f)
      BackdropTheme.WHITE -> AmberBright.copy(alpha = 0.24f)
      BackdropTheme.BLACK -> AmberGold.copy(alpha = 0.16f)
    }
    val rightGlow = when (backdropTheme) {
      BackdropTheme.MUSTARD -> CoralPrimary.copy(alpha = 0.20f)
      BackdropTheme.WHITE -> CoralPrimary.copy(alpha = 0.14f)
      BackdropTheme.BLACK -> CoralPrimary.copy(alpha = 0.18f)
    }
    val bottomGlow = when (backdropTheme) {
      BackdropTheme.MUSTARD -> SkyEye.copy(alpha = 0.16f)
      BackdropTheme.WHITE -> SkyEye.copy(alpha = 0.18f)
      BackdropTheme.BLACK -> EmeraldAccent.copy(alpha = 0.16f)
    }

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(topLeftGlow, Color.Transparent),
        center = Offset(size.width * 0.14f, size.height * 0.12f),
        radius = size.maxDimension * 0.48f
      ),
      center = Offset(size.width * 0.14f, size.height * 0.12f),
      radius = size.maxDimension * 0.48f
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(rightGlow, Color.Transparent),
        center = Offset(size.width * 0.88f, size.height * 0.28f),
        radius = size.maxDimension * 0.44f
      ),
      center = Offset(size.width * 0.88f, size.height * 0.28f),
      radius = size.maxDimension * 0.44f
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(bottomGlow, Color.Transparent),
        center = Offset(size.width * 0.35f, size.height * 0.86f),
        radius = size.maxDimension * 0.50f
      ),
      center = Offset(size.width * 0.35f, size.height * 0.86f),
      radius = size.maxDimension * 0.50f
    )
  }
}

/**
 * Airy frosted-glass container with a luminous specular rim and subtle elevation, replacing heavy closed boxes.
 */
@Composable
fun MineuraGlassCard(
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
  cornerRadius: Dp = 24.dp,
  useSubSurface: Boolean = false,
  content: @Composable BoxScope.() -> Unit
) {
  val glass = LocalMineuraGlass.current
  val shape = RoundedCornerShape(cornerRadius)
  val border = if (highlighted) {
    BorderStroke(2.5.dp, CoralPrimary)
  } else {
    BorderStroke(1.2.dp, glass.rimBrush)
  }
  val fill = if (useSubSurface) glass.subCardFill else glass.cardFill

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = shape,
    color = fill,
    border = border,
    shadowElevation = if (glass.isDark) 2.dp else 4.dp
  ) {
    Box(content = content)
  }
}
