package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light/Dark standard overrides
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6750A4)
val PurpleGrey40 = Color(0xFF625B71)
val Pink40 = Color(0xFF7D5260)

// Beautiful Bento Grid Material design-colored palette mappings
val BentoBg = Color(0xFF1C1B1F)           // Primary window surface
val BentoCard = Color(0xFF2B2930)         // Large Bento unit container background
val BentoInnerElement = Color(0xFF35333B) // Layered subtle overlays
val BentoAccent = Color(0xFFD0BCFF)       // Playful lavender highlight brand action
val BentoPurpleLight = Color(0xFFEADDFF)  // Secondary subtle highlight
val BentoSuccessGreen = Color(0xFFB4EDA0) // Slick online tracker and security confirmations
val BentoMutedText = Color(0xFF938F99)    // Supporting text descriptions
val BentoLightText = Color(0xFFCAC4D0)    // High emphasis body text

// Map standard backward compatibility names to Bento variables for robust compatibility
val SlateBg = BentoBg
val SlateSidebar = BentoCard
val SlateCard = BentoInnerElement
val SlateBrandTeal = BentoAccent
val SlateAccentBlue = BentoLightText
val SlateWarningRed = Color(0xFFF2B8B5)
val SlateSuccessGreen = BentoSuccessGreen
val StateMutedText = BentoMutedText

