package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Chemora dark palette (ported directly from style.css)
val BgDeep = Color(0xFF020816)
val CardSurface = Color(0xFF0B1426)
val CardElevated = Color(0xFF101C33)
val LineSubtle = Color(0x17FFFFFF)
val LineStrong = Color(0x2EFFFFFF)

val TextPrimary = Color(0xFFE2E8F0)
val TextSecondary = Color(0xFFCBD5E1)
val TextMuted = Color(0xFF94A3B8)

val AccentCyan = Color(0xFF22D3EE)
val AccentCyanTint = Color(0x2422D3EE)
val AccentCyanBorder = Color(0x6622D3EE)
val AccentSky = Color(0xFF38BDF8)
val AccentOnCyan = Color(0xFF04202A)

val GoodEmerald = Color(0xFF34D399)
val GoodTint = Color(0x1F34D399)
val GoodBorder = Color(0x8034D399)

val BadCoral = Color(0xFFF87171)
val BadTint = Color(0x1FF87171)
val BadBorder = Color(0x80F87171)

val WarnAmber = Color(0xFFFBBF24)
val WarnBorder = Color(0x4DFBBF24)

val HeroBackdrop = Color(0xFF04101F)

data class ElementCategoryColors(
    val dot: Color,
    val background: Color,
    val border: Color
)

fun elementCategoryColors(category: String): ElementCategoryColors = when (category) {
    "alkali-metal" -> ElementCategoryColors(
        dot = Color(0xFFFB7185),
        background = Color(0x2EFB7185),
        border = Color(0x66FB7185)
    )
    "alkaline-earth" -> ElementCategoryColors(
        dot = Color(0xFFFB923C),
        background = Color(0x2EFB923C),
        border = Color(0x66FB923C)
    )
    "transition-metal" -> ElementCategoryColors(
        dot = Color(0xFFFACC15),
        background = Color(0x26FACC15),
        border = Color(0x61FACC15)
    )
    "post-transition-metal" -> ElementCategoryColors(
        dot = Color(0xFF2DD4BF),
        background = Color(0x292DD4BF),
        border = Color(0x662DD4BF)
    )
    "metalloid" -> ElementCategoryColors(
        dot = Color(0xFFA3E635),
        background = Color(0x26A3E635),
        border = Color(0x61A3E635)
    )
    "reactive-nonmetal" -> ElementCategoryColors(
        dot = Color(0xFF4ADE80),
        background = Color(0x294ADE80),
        border = Color(0x664ADE80)
    )
    "noble-gas" -> ElementCategoryColors(
        dot = Color(0xFFA78BFA),
        background = Color(0x2EA78BFA),
        border = Color(0x6BA78BFA)
    )
    "lanthanoid" -> ElementCategoryColors(
        dot = Color(0xFF38BDF8),
        background = Color(0x2938BDF8),
        border = Color(0x6638BDF8)
    )
    "actinoid" -> ElementCategoryColors(
        dot = Color(0xFFF472B6),
        background = Color(0x29F472B6),
        border = Color(0x66F472B6)
    )
    else -> ElementCategoryColors(
        dot = Color(0xFF94A3B8),
        background = Color(0x1F94A3B8),
        border = Color(0x4D94A3B8)
    )
}
