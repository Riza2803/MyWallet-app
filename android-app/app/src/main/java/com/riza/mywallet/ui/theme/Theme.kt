package com.riza.mywallet.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class MyWalletPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surfaceCard: Color,
    val surfaceGlass: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val glassHighlight: Color,
    val glassRimStart: Color,
    val glassRimEnd: Color,
    val textMain: Color,
    val textBody: Color,
    val textMuted: Color,
    val accentPrimary: Color,
    val onAccentPrimary: Color,
    val expense: Color,
    val expenseBg: Color,
    val income: Color,
    val incomeBg: Color,
    val mint: Color,
    val mintBg: Color,
    val navCapsuleBg: Color,
    val navCapsuleRim: Color,
)

private val LightPalette = MyWalletPalette(
    isDark = false,
    canvas = LightCanvas,
    surfaceCard = LightSurface,
    surfaceGlass = LightSurfaceGlass,
    surfaceSubtle = LightSurfaceSubtle,
    border = LightBorder,
    glassHighlight = Color(0x99FFFFFF),
    glassRimStart = Color(0xE6FFFFFF),
    glassRimEnd = Color(0x88D2D7E5),
    textMain = LightTextMain,
    textBody = LightTextBody,
    textMuted = LightTextMuted,
    accentPrimary = BrandCharcoal,
    onAccentPrimary = Color.White,
    expense = ExpenseCrimson,
    expenseBg = ExpenseBgLight,
    income = IncomeEmerald,
    incomeBg = IncomeBgLight,
    mint = MintAccent,
    mintBg = MintBgLight,
    navCapsuleBg = NavCapsuleBg,
    navCapsuleRim = NavCapsuleRim,
)

private val DarkPalette = MyWalletPalette(
    isDark = true,
    canvas = DarkCanvas,
    surfaceCard = DarkSurface,
    surfaceGlass = DarkSurfaceGlass,
    surfaceSubtle = DarkSurfaceSubtle,
    border = DarkBorder,
    glassHighlight = Color(0x24FFFFFF),
    glassRimStart = Color(0x3DFFFFFF),
    glassRimEnd = Color(0x0DFFFFFF),
    textMain = DarkTextMain,
    textBody = DarkTextBody,
    textMuted = DarkTextMuted,
    accentPrimary = DarkTextMain,
    onAccentPrimary = DarkCanvas,
    expense = ExpenseCrimsonDark,
    expenseBg = ExpenseBgDark,
    income = IncomeEmeraldDark,
    incomeBg = IncomeBgDark,
    mint = MintAccentDark,
    mintBg = MintBgDark,
    navCapsuleBg = NavCapsuleBg,
    navCapsuleRim = NavCapsuleRim,
)

val LocalMyWalletPalette = staticCompositionLocalOf { LightPalette }

private val LightColorScheme = lightColorScheme(
    primary = BrandCharcoal,
    onPrimary = Color.White,
    primaryContainer = BrandCharcoalLight,
    onPrimaryContainer = LightTextMain,
    secondary = LightTextBody,
    onSecondary = Color.White,
    background = LightCanvas,
    onBackground = LightTextMain,
    surface = LightSurface,
    onSurface = LightTextMain,
    surfaceVariant = LightSurfaceSubtle,
    onSurfaceVariant = LightTextBody,
    outline = LightBorder,
    error = ExpenseCrimson,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTextMain,
    onPrimary = DarkCanvas,
    primaryContainer = DarkSurfaceSubtle,
    onPrimaryContainer = DarkTextMain,
    secondary = DarkTextBody,
    onSecondary = DarkCanvas,
    background = DarkCanvas,
    onBackground = DarkTextMain,
    surface = DarkSurface,
    onSurface = DarkTextMain,
    surfaceVariant = DarkSurfaceSubtle,
    onSurfaceVariant = DarkTextBody,
    outline = DarkBorder,
    error = ExpenseCrimsonDark,
)

@Composable
private fun animatedThemeColor(target: Color, label: String): Color {
    val animated by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = label,
    )
    return animated
}

@Composable
fun MyWalletTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val targetPalette = if (darkTheme) DarkPalette else LightPalette
    val palette = MyWalletPalette(
        isDark = darkTheme,
        canvas = animatedThemeColor(targetPalette.canvas, "theme_canvas"),
        surfaceCard = animatedThemeColor(targetPalette.surfaceCard, "theme_card"),
        surfaceGlass = animatedThemeColor(targetPalette.surfaceGlass, "theme_glass"),
        surfaceSubtle = animatedThemeColor(targetPalette.surfaceSubtle, "theme_subtle"),
        border = animatedThemeColor(targetPalette.border, "theme_border"),
        glassHighlight = animatedThemeColor(targetPalette.glassHighlight, "theme_highlight"),
        glassRimStart = animatedThemeColor(targetPalette.glassRimStart, "theme_rim_start"),
        glassRimEnd = animatedThemeColor(targetPalette.glassRimEnd, "theme_rim_end"),
        textMain = animatedThemeColor(targetPalette.textMain, "theme_text_main"),
        textBody = animatedThemeColor(targetPalette.textBody, "theme_text_body"),
        textMuted = animatedThemeColor(targetPalette.textMuted, "theme_text_muted"),
        accentPrimary = animatedThemeColor(targetPalette.accentPrimary, "theme_accent"),
        onAccentPrimary = animatedThemeColor(targetPalette.onAccentPrimary, "theme_on_accent"),
        expense = animatedThemeColor(targetPalette.expense, "theme_expense"),
        expenseBg = animatedThemeColor(targetPalette.expenseBg, "theme_expense_bg"),
        income = animatedThemeColor(targetPalette.income, "theme_income"),
        incomeBg = animatedThemeColor(targetPalette.incomeBg, "theme_income_bg"),
        mint = animatedThemeColor(targetPalette.mint, "theme_mint"),
        mintBg = animatedThemeColor(targetPalette.mintBg, "theme_mint_bg"),
        navCapsuleBg = targetPalette.navCapsuleBg,
        navCapsuleRim = targetPalette.navCapsuleRim,
    )
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalMyWalletPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}
