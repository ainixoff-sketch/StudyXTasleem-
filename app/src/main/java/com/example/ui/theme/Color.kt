package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Clean Dark Slate Palette (Simple & readable, no neon glare)
val ObsidianBg = Color(0xFF0F172A)
val ObsidianSurface = Color(0xFF162033)
val ObsidianCard = Color(0xFF1E293B)
val ObsidianCardElevated = Color(0xFF263349)
val ObsidianBorder = Color(0xFF334155)

// Clean Blue & Semantic Accent Tokens (Harmonious across Light & Dark)
val SkyPrimary = Color(0xFF1D6FE2)         // Main crisp educational blue
val SkyPrimaryDark = Color(0xFF60A5FA)     // Clean light blue for dark theme
val SkySoftBg = Color(0xFFEBF4FF)          // Soft light blue tint for banners/icons
val SkySoftBorder = Color(0xFFC7DFFE)      // Subtle light blue card border
val SkyPageBg = Color(0xFFF6F9FC)          // Clean airy off-white blue-tinted background
val CleanBorderLight = Color(0xFFE2E8F0)   // Hairline neutral slate border

// Remapped shared tokens so every existing screen automatically stays clean White & Light Blue
val ElectricCyan = SkyPrimary
val ElectricCyanDim = Color(0xFF1E5BB8)
val NeonEmerald = Color(0xFF15803D)
val CyberGold = Color(0xFFB45309)
val NeonViolet = Color(0xFF2563EB)
val CrimsonAlert = Color(0xFFDC2626)

// Legacy header/brand tokens remapped to clean solid blue / soft blue
val HeaderNavyStart = Color(0xFF1D6FE2)
val HeaderNavyEnd = Color(0xFF2B7CE9)
val BrandPurple = SkyPrimary
val BrandPurpleBright = Color(0xFF3B82F6)
val BrandPurpleSoft = SkySoftBg
val HeroYellow = Color(0xFFFDE68A)
val SheetLavenderBg = SkyPageBg

// Subtle Soft-Tint Card Surfaces (Clean educational tones)
val PastelLavender = Color(0xFFEFF6FF)
val PastelSky = Color(0xFFE6F2FF)
val PastelMint = Color(0xFFECFDF5)
val PastelPeach = Color(0xFFFFF7ED)
val QuickPurpleIcon = SkyPrimary
val QuickBlueIcon = Color(0xFF0284C7)
val QuickGreenIcon = Color(0xFF15803D)
val QuickGoldIcon = Color(0xFFB45309)

// Dark Text Tokens
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

// Clean Light White & Light Blue Palette
val LightCloudBg = SkyPageBg
val LightCloudSurface = Color(0xFFFFFFFF)
val LightCloudCard = Color(0xFFFFFFFF)
val LightCloudCardElevated = SkySoftBg
val LightCloudBorder = CleanBorderLight
val RoyalBlue = SkyPrimary
val RoyalPurple = SkyPrimary
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)
