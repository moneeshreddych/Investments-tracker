package com.android.finance.ui.theme

import androidx.compose.ui.graphics.Color

// Premium Fintech Palette
val Background = Color(0xFF0A0A0B)
val SecondarySurface = Color(0xFF111214)
val CardSurface = Color(0x0FFFFFFF) // 6% white opacity
val CardBorder = Color(0x1AFFFFFF) // 10% white opacity for subtle border

val PrimaryAccent = Color(0xFF4ADE80) // Emerald Green
val PrimaryText = Color(0xFFFFFFFF)
val SecondaryText = Color(0xA6FFFFFF) // 65% opacity
val MutedText = Color(0x66FFFFFF) // 40% opacity

val GlassWhite = Color(0x1AFFFFFF)
val GlassBlack = Color(0xCC000000)

val Success = Color(0xFF4ADE80)
val Error = Color(0xFFFB7185)
val Warning = Color(0xFFFBBF24)

val ChartBlue = Color(0xFF64D2FF)
val ChartPurple = Color(0xFFBF5AF2)
val ChartYellow = Color(0xFFFFD60A)
val ChartPink = Color(0xFFFF375F)
val ChartOrange = Color(0xFFFF9F0A)

// Compatibility Aliases for existing code
val GoldAccent = PrimaryAccent
val SuccessGreen = Success
val ErrorRed = Error

val iOSAccent = PrimaryAccent
val iOSBackgroundDark = Background
val iOSSurfaceDark = SecondarySurface
val iOSTextPrimaryDark = PrimaryText
val iOSTextSecondaryDark = SecondaryText
val iOSDividerDark = CardBorder

val iOSBackgroundLight = Color(0xFFF2F2F7)
val iOSSurfaceLight = Color(0xFFFFFFFF)
val iOSTextPrimaryLight = Color(0xFF000000)
val iOSTextSecondaryLight = Color(0xFF6E6E73)
val iOSDividerLight = Color(0xFFE5E5EA)
