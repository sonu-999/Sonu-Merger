package com.rivora.theme

import androidx.compose.ui.graphics.Color

object RivoraColor {
  // Calm Dark Neutral Surfaces & Restrained Editorial Palette
  val Canvas = Color(0xFF0A0A0C)
  val Screen = Color(0xFF0E0E12)
  val Surface = Color(0xFF141418)
  val SurfaceRaised = Color(0xFF1B1B20)
  val SurfaceMid = Color(0xFF18181D)
  val SurfaceInset = Color(0xFF1E1E24)

  val Outline = Color(0xFF27272E)
  val OutlineSoft = Color(0xFF33333E)

  // Typography Colors
  val TextPrimary = Color(0xFFF0F0F2)
  val TextSecondary = Color(0xFF9E9EA6)
  val TextMuted = Color(0xFF75757D)
  val TextDisabled = Color(0xFF52525A)

  // Restrained Orange Accent (Single Editorial Accent)
  val Orange = Color(0xFFE57A2B)
  val OrangeBright = Color(0xFFF38A3A)
  val OrangeDeep = Color(0xFFB55815)
  val OrangeDim = Color(0x26E57A2B)
  val OrangeGlow = Color(0x33E57A2B)
  val OrangeBorder = Color(0x66E57A2B)

  // Secondary Stream: Crisp Silver / Off-White
  val StreamSecondary = Color(0xFFC5C5CB)
  val StreamSecondaryDim = Color(0x26C5C5CB)
  val StreamSecondaryBorder = Color(0x52C5C5CB)

  // Chart & Progress
  val ChartNeutral = Color(0xFF6F6F74)
  val ProgressTrack = Color(0xFF282830)
  val White = Color(0xFFFFFFFF)

  // App Level mappings
  val App = Canvas
  val Elevated = SurfaceRaised
  val CardInner = SurfaceRaised
  val Modal = Surface
  val BorderSubtle = Outline
  val BorderDefault = OutlineSoft

  // Legacy mappings for backwards-compatibility
  val Teal = Orange
  val TealBright = OrangeBright
  val TealDim = OrangeDim
  val TealBorder = OrangeBorder

  val Slate = StreamSecondary
  val SlateDim = StreamSecondaryDim

  val Amber = Orange
  val AmberHover = OrangeBright
  val AmberText = White
  val AmberDim = OrangeDim
  val AmberBorder = OrangeBorder
  val AmberOutline = OrangeBorder

  val DangerBg = Color(0xFF2C1517)
  val DangerBorder = Color(0xFF522226)
  val DangerText = Color(0xFFFF6B6E)
  val Scrim = Color(0xD0000000)

  // Extended Surfaces
  val TabTrack = Color(0xFF101014)
  val AppFooter = Color(0xFF0D0D10)
  val PagerFooter = Color(0xFF111115)
  val ListGroupBar = Color(0xFF111115)
  val DialogFooter = Color(0xFF131318)
  val ButtonDark = SurfaceRaised
  val ButtonDarkHover = Color(0xFF25252C)
  val ButtonDarkBorder = Outline
  val GridLine = Color(0xFF1F1F26)
  val ChartBorder = Outline
  val ChunkEmpty = Color(0xFF18181E)
  val ChunkBorder = Color(0xFF262630)
  val CheckboxUnchecked = Color(0xFF383842)
  val AxisText = TextMuted
}
