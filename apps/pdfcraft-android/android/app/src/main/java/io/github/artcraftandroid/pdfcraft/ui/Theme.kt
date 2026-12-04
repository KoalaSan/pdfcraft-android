package io.github.artcraftandroid.pdfcraft.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.artcraftandroid.pdfcraft.R

/** Inter (OFL, assets/fonts), PdfCraft's UI face, copied in by the build. */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

/** Material 3 Expressive shape tokens. Surfaces use these for rounded corners. */
@Immutable
data class AppShapes(
    /** Small components: chips, small buttons, avatars. */
    val small: Float = 12.dp,
    /** Medium components: cards, dialogs, text fields. */
    val medium: Float = 16.dp,
    /** Large components: sheets, bottom navigation. */
    val large: Float = 28.dp,
    /** Full: pills, FABs. */
    val full: Float = 1000f,
)

/** The colours the screens use beyond Material's roles (measured from the reference app's screens). */
@Immutable
data class PdfColors(
    val dark: Boolean,
    /** The app's surfaces: screens, bars and sheets. */
    val surface: Color,
    /** Slightly raised: cards, the search field, selected rows. */
    val surfaceRaised: Color,
    /** A pressed or selected control's background (the active tool, an open picker's button). */
    val pressed: Color,
    /** The viewer's desk around and between the pages. */
    val desk: Color,
    val pageEdge: Color,
    val text: Color,
    val textSecondary: Color,
    /** Dates and other quiet text (the comment list's dates). */
    val textTertiary: Color,
    /** Labels: titles, tool names. */
    val label: Color,
    /** Icons. */
    val icon: Color,
    /** Dividers and borders. */
    val divider: Color,
    /** The band behind navigation buttons in the viewer. */
    val navBand: Color,
    /** Scrim behind dialogs and dimmed sheets. */
    val scrim: Color,
    /** Red for errors and destructive actions. */
    val red: Color,
    /** Green for success. */
    val green: Color,
    /** The brand/action colour (blue accent). */
    val accent: Color,
    /** Tool accent colours (used for per-tool icon tints). */
    val toolAccent: Color,
    /** Toast background / text. */
    val toast: Color,
    val onToast: Color,
    /** Drag handle on sheets. */
    val handle: Color,
    /** Home background. */
    val home: Color,
    /** Menus and dropdowns. */
    val menu: Color,
    /** Disabled/pressed state surfaces. */
    val disabled: Color,
)

/** System / Light / Dark theme choice. */
enum class ThemeChoice { System, Light, Dark }

/** User's accent colour preference: blue (default), purple, teal, orange, pink, green. */
enum class AccentColour {
    Blue, Purple, Teal, Orange, Pink, Green, Slate
}

@Immutable
data class AccentPalette(
    val accent: Color,
    val toolAccent: Color,
)

private val accentPalettes = mapOf(
    AccentColour.Blue to AccentPalette(Color(0xFF1E88E5), Color(0xFF1E88E5)),
    AccentColour.Purple to AccentPalette(Color(0xFF6750A4), Color(0xFF6750A4)),
    AccentColour.Teal to AccentPalette(Color(0xFF00897B), Color(0xFF00897B)),
    AccentColour.Orange to AccentPalette(Color(0xFFEF6C00), Color(0xFFEF6C00)),
    AccentColour.Pink to AccentPalette(Color(0xFFD81B60), Color(0xFFD81B60)),
    AccentColour.Green to AccentPalette(Color(0xFF43A047), Color(0xFF43A047)),
    AccentColour.Slate to AccentPalette(Color(0xFF455A64), Color(0xFF455A64)),
)

/** Material 3 Expressive colour roles built on top of [ColorScheme]. */
@Immutable
data class ExpressiveRoles(
    /** Primary brand colour. */
    val primary: Color,
    /** Primary container (light tint of primary on light, dark shade on dark). */
    val primaryContainer: Color,
    /** On primary container. */
    val onPrimaryContainer: Color,
    /** Secondary brand colour. */
    val secondary: Color,
    /** Secondary container. */
    val secondaryContainer: Color,
    /** On secondary container. */
    val onSecondaryContainer: Color,
    /** Tertiary brand colour. */
    val tertiary: Color,
    /** Tertiary container. */
    val tertiaryContainer: Color,
    /** On tertiary container. */
    val onTertiaryContainer: Color,
    /** Surface container (slightly raised). */
    val surfaceContainer: Color,
    /** Surface container high (more raised). */
    val surfaceContainerHigh: Color,
    /** Surface container highest (most raised). */
    val surfaceContainerHighest: Color,
    /** Surface container low (barely raised). */
    val surfaceContainerLow: Color,
    /** Outline for borders. */
    val outline: Color,
    /** Outline variant (lighter). */
    val outlineVariant: Color,
    /** Error colour. */
    val error: Color,
    /** Error container. */
    val errorContainer: Color,
    /** On error container. */
    val onErrorContainer: Color,
)

/**
 * Reads the user's theme preference (light / dark / system) and accent colour from
 * [android.content.SharedPreferences], falling back to the system theme and blue.
 */
@Immutable
data class ThemePrefs(
    val darkMode: Boolean,        // true = dark, false = light, null = system
    val accent: AccentColour,
    val dynamicColor: Boolean,
)

/** Composition local so screens can read [PdfColors] without threading it. */
val LocalPdfColors = staticCompositionLocalOf { PdfColors.dark() }

/** Current [PdfColors] from the composition local. */
val pdfColors: PdfColors
    get() = LocalPdfColors.current

/** Current [ExpressiveRoles] from the composition local. */
val LocalExpressiveRoles = staticCompositionLocalOf { ExpressiveRoles.light() }

val expressiveRoles: ExpressiveRoles
    get() = LocalExpressiveRoles.current

/** Current [AppShapes]. */
val LocalAppShapes = staticCompositionLocalOf { AppShapes() }

val appShapes: AppShapes
    get() = LocalAppShapes.current

/** Current [ThemePrefs]. */
val LocalThemePrefs = staticCompositionLocalOf { ThemePrefs(false, AccentColour.Blue, true) }

val themePrefs: ThemePrefs
    get() = LocalThemePrefs.current

// Light mode defaults (Material 3 Expressive base, blue accent)
private fun PdfColors.light(accent: AccentPalette = accentPalettes[AccentColour.Blue]!!): PdfColors =
    PdfColors(
        dark = false,
        surface = Color(0xFFFBFEFF),
        surfaceRaised = Color(0xFFF7F2FA),
        pressed = Color(0xFFE7DFEC),
        desk = Color(0xFFF5F0F8),
        pageEdge = Color(0xFFEADDFF),
        text = Color(0xFF1C1B1F),
        textSecondary = Color(0xFF49454F),
        textTertiary = Color(0xFF79747E),
        label = Color(0xFF1C1B1F),
        icon = Color(0xFF49454F),
        divider = Color(0xFF79747E),
        navBand = Color(0xFFFBFEFF),
        scrim = Color(0xFF1C1B1F.copy(alpha = 0.45f)),
        red = Color(0xFFBA1A1A),
        green = Color(0xFF34C759),
        accent = accent.accent,
        toolAccent = accent.toolAccent,
        toast = Color(0xFF323232),
        onToast = Color(0xFFFFFFFF),
        handle = Color(0xFFC4C0CB),
        home = Color(0xFFFBFEFF),
        menu = Color(0xFFFFFFFF),
        disabled = Color(0xFFF2EFF4),
    )

private fun PdfColors.dark(accent: AccentPalette = accentPalettes[AccentColour.Blue]!!): PdfColors =
    PdfColors(
        dark = true,
        surface = Color(0xFF1C1B1F),
        surfaceRaised = Color(0xFF29282D),
        pressed = Color(0xFF3A393E),
        desk = Color(0xFF252429),
        pageEdge = Color(0xFF4F378B),
        text = Color(0xFFE6E1EA),
        textSecondary = Color(0xFFCAC4D0),
        textTertiary = Color(0xFF8E8998),
        label = Color(0xFFE6E1EA),
        icon = Color(0xFFCAC4D0),
        divider = Color(0xFF56525F),
        navBand = Color(0xFF1C1B1F),
        scrim = Color(0xFF000000.copy(alpha = 0.60f)),
        red = Color(0xFFFF8A80),
        green = Color(0xFF4ADE80),
        accent = accent.accent.copy(alpha = 0.9f),
        toolAccent = accent.toolAccent.copy(alpha = 0.9f),
        toast = Color(0xFFE6E1EA),
        onToast = Color(0xFF1C1B1F),
        handle = Color(0xFF56525F),
        home = Color(0xFF1C1B1F),
        menu = Color(0xFF29282D),
        disabled = Color(0xFF3A393E),
    )

/** Build Material 3 Expressive [ColorScheme] from [PdfColors]. */
private fun colorScheme(c: PdfColors): ColorScheme =
    if (c.dark) darkColorScheme(
        primary = c.accent,
        onPrimary = Color.White,
        primaryContainer = c.pageEdge,
        onPrimaryContainer = c.text,
        secondary = c.toolAccent,
        onSecondary = Color.White,
        secondaryContainer = c.surfaceRaised,
        onSecondaryContainer = c.text,
        tertiary = c.toolAccent,
        onTertiary = Color.White,
        tertiaryContainer = c.surfaceRaised,
        onTertiaryContainer = c.text,
        background = c.home,
        onBackground = c.text,
        surface = c.surface,
        onSurface = c.text,
        surfaceVariant = c.surfaceRaised,
        onSurfaceVariant = c.textSecondary,
        outline = c.divider,
        outlineVariant = c.divider.copy(alpha = 0.4f),
        error = c.red,
        errorContainer = c.red.copy(alpha = 0.12f),
        onError = Color.White,
        onErrorContainer = c.red,
        surfaceContainer = c.surfaceContainer,
        surfaceContainerHigh = c.surfaceContainerHigh,
        surfaceContainerHighest = c.surfaceContainerHighest,
        surfaceContainerLow = c.surfaceContainerLow,
    ) else lightColorScheme(
        primary = c.accent,
        onPrimary = Color.White,
        primaryContainer = c.pageEdge,
        onPrimaryContainer = c.text,
        secondary = c.toolAccent,
        onSecondary = Color.White,
        secondaryContainer = c.surfaceRaised,
        onSecondaryContainer = c.text,
        tertiary = c.toolAccent,
        onTertiary = Color.White,
        tertiaryContainer = c.surfaceRaised,
        onTertiaryContainer = c.text,
        background = c.home,
        onBackground = c.text,
        surface = c.surface,
        onSurface = c.text,
        surfaceVariant = c.surfaceRaised,
        onSurfaceVariant = c.textSecondary,
        outline = c.divider,
        outlineVariant = c.divider.copy(alpha = 0.4f),
        error = c.red,
        errorContainer = c.red.copy(alpha = 0.12f),
        onError = Color.White,
        onErrorContainer = c.red,
        surfaceContainer = c.surfaceContainer,
        surfaceContainerHigh = c.surfaceContainerHigh,
        surfaceContainerHighest = c.surfaceContainerHighest,
        surfaceContainerLow = c.surfaceContainerLow,
    )

/** Material 3 Expressive typography: more expressive weights and sizes. */
fun expressiveTypography(): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 57.sp, lineHeight = 64.sp),
        displayMedium = base.displayMedium.copy(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 45.sp, lineHeight = 52.sp),
        displaySmall = base.displaySmall.copy(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp),
        headlineMedium = base.headlineMedium.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
        headlineSmall = base.headlineSmall.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp),
        titleLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
        titleMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
        titleSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
        bodyLarge = TextStyle(fontFamily = Inter, fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = TextStyle(fontFamily = Inter, fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = TextStyle(fontFamily = Inter, fontSize = 12.sp, lineHeight = 16.sp),
        labelLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
        labelMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
        labelSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp),
    )
}

/**
 * The top-level Material 3 Expressive theme composable.
 *
 * [dynamicColor] enables Material You colour extraction from the user's wallpaper (Android 12+).
 * [darkMode] overrides the system theme when non-null.
 * [accent] lets the user pick a brand colour.
 * [content] is the UI tree.
 */
@Composable
fun PdfcraftTheme(
    darkMode: Boolean? = null,
    accent: AccentColour = AccentColour.Blue,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val isDark = darkMode ?: systemDark

    // Material You dynamic colour (Android 12+). Falls back to the static scheme when unavailable.
    val scheme = remember(context, dynamicColor, isDark) {
        if (dynamicColor && androidx.compose.material3.BuildCompat.isAtLeastS()) {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (isDark) darkColorScheme() else lightColorScheme()
        }
    }

    // Build PdfColors: start from the static light/dark base, then overlay dynamic colour roles.
    val baseColors = if (isDark) PdfColors.dark(accentPalettes[accent]!!) else PdfColors.light(accentPalettes[accent]!!)
    val c = remember(baseColors, scheme) {
        PdfColors(
            dark = isDark,
            surface = if (dynamicColor) scheme.surface else baseColors.surface,
            surfaceRaised = if (dynamicColor) scheme.surfaceContainer else baseColors.surfaceRaised,
            pressed = if (dynamicColor) scheme.surfaceContainerHigh else baseColors.pressed,
            desk = if (dynamicColor) scheme.surfaceContainerHighest else baseColors.desk,
            pageEdge = if (dynamicColor) scheme.primaryContainer else baseColors.pageEdge,
            text = if (dynamicColor) scheme.onSurface else baseColors.text,
            textSecondary = if (dynamicColor) scheme.onSurfaceVariant else baseColors.textSecondary,
            textTertiary = baseColors.textTertiary,
            label = if (dynamicColor) scheme.onSurface else baseColors.label,
            icon = if (dynamicColor) scheme.onSurfaceVariant else baseColors.icon,
            divider = if (dynamicColor) scheme.outline else baseColors.divider,
            navBand = if (dynamicColor) scheme.surface else baseColors.navBand,
            scrim = baseColors.scrim,
            red = if (dynamicColor) scheme.error else baseColors.red,
            green = baseColors.green,
            accent = if (dynamicColor) scheme.primary else baseColors.accent,
            toolAccent = if (dynamicColor) scheme.secondary else baseColors.toolAccent,
            toast = baseColors.toast,
            onToast = baseColors.onToast,
            handle = if (dynamicColor) scheme.outlineVariant else baseColors.handle,
            home = if (dynamicColor) scheme.background else baseColors.home,
            menu = if (dynamicColor) scheme.surface else baseColors.menu,
            disabled = baseColors.disabled,
        )
    }

    // Expressive roles derived from the dynamic scheme for components that need them.
    val roles = remember(scheme) {
        ExpressiveRoles(
            primary = scheme.primary,
            primaryContainer = scheme.primaryContainer,
            onPrimaryContainer = scheme.onPrimaryContainer,
            secondary = scheme.secondary,
            secondaryContainer = scheme.secondaryContainer,
            onSecondaryContainer = scheme.onSecondaryContainer,
            tertiary = scheme.tertiary,
            tertiaryContainer = scheme.tertiaryContainer,
            onTertiaryContainer = scheme.onTertiaryContainer,
            surfaceContainer = scheme.surfaceContainer,
            surfaceContainerHigh = scheme.surfaceContainerHigh,
            surfaceContainerHighest = scheme.surfaceContainerHighest,
            surfaceContainerLow = scheme.surfaceContainerLow,
            outline = scheme.outline,
            outlineVariant = scheme.outlineVariant,
            error = scheme.error,
            errorContainer = scheme.errorContainer,
            onErrorContainer = scheme.onErrorContainer,
        )
    }

    val shapes = AppShapes()

    CompositionLocalProvider(LocalThemePrefs provides ThemePrefs(isDark == null && darkMode == null ? null : if (isDark) true else false, accent, dynamicColor)) {
        CompositionLocalProvider(LocalAppShapes provides shapes) {
            CompositionLocalProvider(LocalExpressiveRoles provides roles) {
                CompositionLocalProvider(LocalPdfColors provides c) {
                    MaterialTheme(
                        colorScheme = colorScheme(c),
                        typography = expressiveTypography(),
                        shapes = androidx.compose.material3.Shapes(
                            extraSmall = shapes.small.dp,
                            small = shapes.small.dp,
                            medium = shapes.medium.dp,
                            large = shapes.large.dp,
                            extraLarge = shapes.full.dp,
                        ),
                        content = content,
                    )
                }
            }
        }
    }
}

/** Convenience: create a [PdfColors] from [ThemePrefs] (for preview / non-Compose use). */
fun PdfColors.fromPrefs(prefs: ThemePrefs): PdfColors =
    if (prefs.darkMode) PdfColors.dark(accentPalettes[prefs.accent]!!) else PdfColors.light(accentPalettes[prefs.accent]!!)
