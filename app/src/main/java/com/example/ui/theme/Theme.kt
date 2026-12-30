package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val WhitePaperColorScheme = lightColorScheme(
    primary = InkBlack,
    onPrimary = PaperWhite,
    primaryContainer = ElevatedControl,
    onPrimaryContainer = InkBlack,
    secondary = ReceiptEmerald,
    onSecondary = PaperWhite,
    secondaryContainer = ReceiptContainer,
    onSecondaryContainer = ReceiptEmerald,
    tertiary = QuotationAccent,
    onTertiary = PaperWhite,
    tertiaryContainer = QuotationContainer,
    onTertiaryContainer = QuotationAccent,
    background = PaperWhite,
    onBackground = InkBlack,
    surface = PaperWhite,
    onSurface = InkBlack,
    surfaceVariant = ArchivalCanvas,
    onSurfaceVariant = InkSlate,
    surfaceContainerLowest = PaperWhite,
    surfaceContainerLow = SubtleSurface,
    surfaceContainer = ArchivalCanvas,
    surfaceContainerHigh = ElevatedControl,
    surfaceContainerHighest = HairlineRule,
    outline = HairlineStrong,
    outlineVariant = HairlineRule,
    error = DangerInk,
    onError = PaperWhite,
    errorContainer = DangerContainer,
    onErrorContainer = DangerInk
)

@Composable
fun QuoteReceiptTheme(
    content: @Composable () -> Unit,
) {
    // Intentionally pure white-paper light scheme per user brief ("completely white page, no brand name")
    MaterialTheme(
        colorScheme = WhitePaperColorScheme,
        typography = AppTypography,
        content = content
    )
}
