package io.github.artcraftandroid.pdfcraft.ui.home

import io.github.artcraftandroid.pdfcraft.ui.AccentColour
import io.github.artcraftandroid.pdfcraft.ui.ThemeChoice
import io.github.artcraftandroid.pdfcraft.ui.pdfColors
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.artcraftandroid.pdfcraft.R
import io.github.artcraftandroid.pdfcraft.ui.AppViewModel
import io.github.artcraftandroid.pdfcraft.ui.BarIcon
import io.github.artcraftandroid.pdfcraft.ui.LucideIcons
import io.github.artcraftandroid.pdfcraft.ui.PdfDialog
import io.github.artcraftandroid.pdfcraft.ui.PdfSheet
import io.github.artcraftandroid.pdfcraft.ui.SheetDivider
import io.github.artcraftandroid.pdfcraft.ui.SheetRow
import io.github.artcraftandroid.pdfcraft.ui.pdfColors
import io.github.artcraftandroid.pdfcraft.ui.safeTopPadding

/** The app's settings sheet: Theme, Accent colour, Dynamic colour, Language, About, Licences. */
@Composable
fun SettingsScreen(vm: AppViewModel) {
    val c = pdfColors
    var openTheme by remember { mutableStateOf(false) }
    var openAccent by remember { mutableStateOf(false) }
    var openLanguage by remember { mutableStateOf(false) }
    var openLicences by remember { mutableStateOf(false) }
    var openAbout by remember { mutableStateOf(false) }
    var openSourceCode by remember { mutableStateOf(false) }
    var openEngine by remember { mutableStateOf(false) }
    var confirmClearRecents by remember { mutableStateOf(false) }
    var confirmClearStarred by remember { mutableStateOf(false) }
    var confirmClearRecentTools by remember { mutableStateOf(false) }
    var confirmResetViewSettings by remember { mutableStateOf(false) }
    var confirmResetToolSettings by remember { mutableStateOf(false) }
    var confirmClearCache by remember { mutableStateOf(false) }
    var confirmSignOut by remember { mutableStateOf(false) }

    PdfSheet(
        onDismiss = { vm.settingsOpen = false },
        dim = true,
        maxHeightFraction = 0.9f,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            // Header
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.settings_title), color = c.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            }
            SheetDivider()

            // Theme
            SheetRow(
                icon = LucideIcons.Sun,
                label = stringResource(R.string.settings_theme),
                onClick = { openTheme = true },
                chevron = true,
            )
            SheetDivider()

            // Accent colour
            SheetRow(
                icon = LucideIcons.Palette,
                label = stringResource(R.string.settings_accent),
                onClick = { openAccent = true },
                chevron = true,
            )
            SheetDivider()

            // Dynamic colour
            ToolToggleRow(
                label = stringResource(R.string.settings_dynamic_colour),
                description = stringResource(R.string.settings_dynamic_colour_desc),
                checked = vm.dynamicColor,
                onChange = { vm.updateDynamicColor(it) },
            )
            SheetDivider()

            // Language
            SheetRow(
                icon = LucideIcons.Globe,
                label = stringResource(R.string.settings_language),
                onClick = { openLanguage = true },
                chevron = true,
            )
            SheetDivider()

            // Extra Features section
            Text(stringResource(R.string.settings_section_extra), color = c.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))

            // Clear recents
            SheetRow(
                icon = LucideIcons.Trash2,
                label = stringResource(R.string.settings_clear_recents),
                onClick = { confirmClearRecents = true },
                tint = c.text,
            )
            // Clear starred
            SheetRow(
                icon = LucideIcons.Trash2,
                label = stringResource(R.string.settings_clear_starred),
                onClick = { confirmClearStarred = true },
                tint = c.text,
            )
            // Clear recent tools
            SheetRow(
                icon = LucideIcons.Trash2,
                label = stringResource(R.string.settings_clear_recent_tools),
                onClick = { confirmClearRecentTools = true },
                tint = c.text,
            )
            SheetDivider()

            // Reset view settings
            SheetRow(
                icon = LucideIcons.RotateCcw,
                label = stringResource(R.string.settings_reset_view_settings),
                onClick = { confirmResetViewSettings = true },
                tint = c.text,
            )
            // Reset tool settings
            SheetRow(
                icon = LucideIcons.RotateCcw,
                label = stringResource(R.string.settings_reset_tool_settings),
                onClick = { confirmResetToolSettings = true },
                tint = c.text,
            )
            // Clear cache
            SheetRow(
                icon = LucideIcons.Database,
                label = stringResource(R.string.settings_clear_cache),
                onClick = { confirmClearCache = true },
                tint = c.text,
            )
            SheetDivider()

            // About
            SheetRow(
                icon = LucideIcons.Info,
                label = stringResource(R.string.settings_about),
                onClick = { openAbout = true },
                chevron = true,
            )
            // Source code
            SheetRow(
                icon = LucideIcons.GitBranch,
                label = stringResource(R.string.settings_source_code),
                onClick = { openSourceCode = true },
                chevron = true,
            )
            // Engine
            SheetRow(
                icon = LucideIcons.Cpu,
                label = stringResource(R.string.settings_engine),
                onClick = { openEngine = true },
                chevron = true,
            )
            // Licences
            SheetRow(
                icon = LucideIcons.FileText,
                label = stringResource(R.string.settings_licences),
                onClick = { openLicences = true },
                chevron = true,
            )
            Spacer(Modifier.height(12.dp))

            // Legal notice
            Text(
                stringResource(R.string.home_legal_notice),
                color = c.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }

    // Theme dialog
    if (openTheme) {
        PdfDialog(
            onDismiss = { openTheme = false },
            title = stringResource(R.string.settings_theme),
            confirm = stringResource(R.string.common_done),
            onConfirm = { openTheme = false },
        ) {
            Column {
                listOf(ThemeChoice.System, ThemeChoice.Light, ThemeChoice.Dark).forEach { choice ->
                    val label = when (choice) {
                        ThemeChoice.System -> stringResource(R.string.settings_theme_system)
                        ThemeChoice.Light -> stringResource(R.string.settings_theme_light)
                        ThemeChoice.Dark -> stringResource(R.string.settings_theme_dark)
                    }
                    Row(
                        Modifier.fillMaxWidth().clickable { vm.setThemeChoice(choice); openTheme = false }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(label, color = c.text, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        if (vm.theme == choice) {
                            Icon(LucideIcons.Check, null, tint = c.accent, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
    }

    // Accent colour dialog
    if (openAccent) {
        PdfDialog(
            onDismiss = { openAccent = false },
            title = stringResource(R.string.settings_accent),
            confirm = stringResource(R.string.common_done),
            onConfirm = { openAccent = false },
        ) {
            Column {
                AccentColour.entries.forEach { choice ->
                    val label = when (choice) {
                        AccentColour.Blue -> stringResource(R.string.settings_accent_blue)
                        AccentColour.Purple -> stringResource(R.string.settings_accent_purple)
                        AccentColour.Teal -> stringResource(R.string.settings_accent_teal)
                        AccentColour.Orange -> stringResource(R.string.settings_accent_orange)
                        AccentColour.Pink -> stringResource(R.string.settings_accent_pink)
                        AccentColour.Green -> stringResource(R.string.settings_accent_green)
                        AccentColour.Slate -> stringResource(R.string.settings_accent_slate)
                    }
                    Row(
                        Modifier.fillMaxWidth().clickable { vm.setAccentColour(choice); openAccent = false }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(20.dp).clip(androidx.compose.foundation.shape.CircleShape)
                                .background(io.github.artcraftandroid.pdfcraft.ui.accentPalettes[choice]!!.accent),
                        )
                        Spacer(Modifier.width(16.dp))
                        Text(label, color = c.text, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        if (vm.accentColour == choice) {
                            Icon(LucideIcons.Check, null, tint = c.accent, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
    }

    // Language dialog
    if (openLanguage) {
        PdfDialog(
            onDismiss = { openLanguage = false },
            title = stringResource(R.string.settings_language),
            confirm = stringResource(R.string.common_done),
            onConfirm = { openLanguage = false },
        ) {
            Text(stringResource(R.string.settings_language_info), color = c.text, fontSize = 14.sp, modifier = Modifier.padding(20.dp))
        }
    }

    // About dialog
    if (openAbout) {
        val version = stringResource(R.string.home_version, vm.appVersion, io.github.artcraftandroid.pdfcraft.core.engineVersion())
        val copied = stringResource(R.string.home_version_copied)
        val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
        PdfDialog(
            onDismiss = { openAbout = false },
            title = stringResource(R.string.settings_about),
            confirm = stringResource(R.string.common_done),
            onConfirm = { openAbout = false },
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                Text(version, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth()
                    .pointerInput(version) { androidx.compose.foundation.gestures.detectTapGestures(onLongPress = { clipboard.setText(androidx.compose.ui.text.AnnotatedString(version)); vm.tell(copied) }) }
                    .padding(vertical = 12.dp))
                SheetDivider()
                Text(stringResource(R.string.about_description), color = c.text, fontSize = 14.sp, modifier = Modifier.padding(vertical = 12.dp))
                SheetDivider()
                Text(stringResource(R.string.about_developer), color = c.textSecondary, fontSize = 14.sp, modifier = Modifier.padding(vertical = 12.dp))
                Text(stringResource(R.string.about_license), color = c.textSecondary, fontSize = 14.sp, modifier = Modifier.padding(vertical = 12.dp))
            }
        }
    }

    // Source code
    if (openSourceCode) {
        val uri = androidx.compose.ui.platform.LocalUriHandler.current
        PdfDialog(
            onDismiss = { openSourceCode = false },
            title = stringResource(R.string.settings_source_code),
            confirm = stringResource(R.string.common_done),
            onConfirm = { openSourceCode = false; uri.openUri("https://github.com/artcraft-android/pdfcraft-android") },
        ) {
            Text(stringResource(R.string.settings_source_code_info), color = c.text, fontSize = 14.sp, modifier = Modifier.padding(20.dp))
        }
    }

    // Engine
    if (openEngine) {
        val uri = androidx.compose.ui.platform.LocalUriHandler.current
        PdfDialog(
            onDismiss = { openEngine = false },
            title = stringResource(R.string.settings_engine),
            confirm = stringResource(R.string.common_done),
            onConfirm = { openEngine = false; uri.openUri("https://github.com/storytold/pdfcraft") },
        ) {
            Text(stringResource(R.string.settings_engine_info), color = c.text, fontSize = 14.sp, modifier = Modifier.padding(20.dp))
        }
    }

    // Licences
    if (openLicences) {
        vm.showLicences = true
        // Licences dialog is handled by AppRoot.kt
    }

    // Confirmation dialogs
    if (confirmClearRecents) {
        PdfDialog(
            onDismiss = { confirmClearRecents = false },
            title = stringResource(R.string.settings_clear_recents_title),
            confirm = stringResource(R.string.common_clear),
            onConfirm = { confirmClearRecents = false; vm.clearRecents() },
            destructive = true,
        ) { Text(stringResource(R.string.settings_clear_recents_body), color = c.text, fontSize = 14.sp) }
    }
    if (confirmClearStarred) {
        PdfDialog(
            onDismiss = { confirmClearStarred = false },
            title = stringResource(R.string.settings_clear_starred_title),
            confirm = stringResource(R.string.common_clear),
            onConfirm = { confirmClearStarred = false; vm.clearStarred() },
            destructive = true,
        ) { Text(stringResource(R.string.settings_clear_starred_body), color = c.text, fontSize = 14.sp) }
    }
    if (confirmClearRecentTools) {
        PdfDialog(
            onDismiss = { confirmClearRecentTools = false },
            title = stringResource(R.string.settings_clear_recent_tools_title),
            confirm = stringResource(R.string.common_clear),
            onConfirm = { confirmClearRecentTools = false; vm.clearRecentTools() },
            destructive = true,
        ) { Text(stringResource(R.string.settings_clear_recent_tools_body), color = c.text, fontSize = 14.sp) }
    }
    if (confirmResetViewSettings) {
        PdfDialog(
            onDismiss = { confirmResetViewSettings = false },
            title = stringResource(R.string.settings_reset_view_settings_title),
            confirm = stringResource(R.string.common_reset),
            onConfirm = { confirmResetViewSettings = false; vm.resetViewSettings() },
            destructive = true,
        ) { Text(stringResource(R.string.settings_reset_view_settings_body), color = c.text, fontSize = 14.sp) }
    }
    if (confirmResetToolSettings) {
        PdfDialog(
            onDismiss = { confirmResetToolSettings = false },
            title = stringResource(R.string.settings_reset_tool_settings_title),
            confirm = stringResource(R.string.common_reset),
            onConfirm = { confirmResetToolSettings = false; vm.resetToolSettings() },
            destructive = true,
        ) { Text(stringResource(R.string.settings_reset_tool_settings_body), color = c.text, fontSize = 14.sp) }
    }
    if (confirmClearCache) {
        PdfDialog(
            onDismiss = { confirmClearCache = false },
            title = stringResource(R.string.settings_clear_cache_title),
            confirm = stringResource(R.string.common_clear),
            onConfirm = { confirmClearCache = false; vm.clearCache() },
            destructive = true,
        ) { Text(stringResource(R.string.settings_clear_cache_body), color = c.text, fontSize = 14.sp) }
    }
    if (confirmSignOut) {
        PdfDialog(
            onDismiss = { confirmSignOut = false },
            title = stringResource(R.string.settings_sign_out_title),
            confirm = stringResource(R.string.common_sign_out),
            onConfirm = { confirmSignOut = false; vm.signOut() },
            destructive = true,
        ) { Text(stringResource(R.string.settings_sign_out_body), color = c.text, fontSize = 14.sp) }
    }
}

/** A toggle row in settings: label, description, then the switch. */
@Composable
fun ToolToggleRow(label: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = pdfColors
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(description, color = c.textSecondary, fontSize = 13.sp)
        }
        io.github.artcraftandroid.pdfcraft.ui.PdfSwitch(checked, onChange)
    }
}
