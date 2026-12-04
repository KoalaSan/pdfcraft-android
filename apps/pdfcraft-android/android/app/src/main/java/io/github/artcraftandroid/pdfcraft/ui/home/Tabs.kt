package io.github.artcraftandroid.pdfcraft.ui.home

import io.github.artcraftandroid.pdfcraft.ui.safeTopPadding
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.artcraftandroid.pdfcraft.R
import io.github.artcraftandroid.pdfcraft.text
import io.github.artcraftandroid.pdfcraft.ui.AppViewModel
import io.github.artcraftandroid.pdfcraft.ui.BarIcon
import io.github.artcraftandroid.pdfcraft.ui.LucideIcons
import io.github.artcraftandroid.pdfcraft.ui.PdfDialog
import io.github.artcraftandroid.pdfcraft.ui.PdfField
import io.github.artcraftandroid.pdfcraft.ui.PdfSheet
import io.github.artcraftandroid.pdfcraft.ui.SheetDivider
import io.github.artcraftandroid.pdfcraft.ui.SheetRow
import io.github.artcraftandroid.pdfcraft.ui.pdfColors
import io.github.artcraftandroid.pdfcraft.ui.viewer.ToolHues
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The tabs along the top of the Files screen. */
enum class FilesTab(@StringRes val label: Int) { All(R.string.files_tab_all), Starred(R.string.files_tab_starred), Recent(R.string.files_tab_recent), OnDevice(R.string.files_tab_on_device) }

/** The tabs along the top of the Tools screen. */
enum class ToolsTab(@StringRes val label: Int) { Edit(R.string.tools_tab_edit), Organize(R.string.tools_tab_organize), Create(R.string.tools_tab_create), Convert(R.string.tools_tab_convert), Protect(R.string.tools_tab_protect), Ocr(R.string.tools_tab_ocr), Scan(R.string.tools_tab_scan), More(R.string.tools_tab_more) }

/** The Files screen: a toolbar with tabs, then the file list/grid. */
@Composable
fun FilesTab(vm: AppViewModel, onBrowse: () -> Unit) {
    val c = pdfColors
    var tab by remember { mutableStateOf(FilesTab.All) }
    var menu by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmDeleteSelected by remember { mutableStateOf(false) }
    var sortBy by remember { mutableStateOf(0) } // 0 = name, 1 = date
    var gridView by remember { mutableStateOf(false) }
    LaunchedEffect(tab) { if (tab == FilesTab.OnDevice) vm.scanLocal(); vm.selectedFiles.clear() }
    androidx.activity.compose.BackHandler(enabled = vm.selectedFiles.isNotEmpty()) { vm.selectedFiles.clear() }
    if (confirmDeleteSelected) {
        val rows = vm.selectedFiles.values.toList()
        io.github.artcraftandroid.pdfcraft.ui.PdfDialog(
            onDismiss = { confirmDeleteSelected = false },
            title = pluralStringResource(R.plurals.home_delete_files_title, rows.size, rows.size),
            confirm = stringResource(R.string.common_delete), destructive = true,
            onConfirm = { confirmDeleteSelected = false; rows.forEach(vm::deleteFile); vm.selectedFiles.clear() },
        ) { Text(stringResource(R.string.home_delete_files_body), color = c.text, fontSize = 14.sp) }
    }
    Column(Modifier.fillMaxSize().safeTopPadding()) {
        // Toolbar with tabs
        Column(Modifier.background(c.surfaceContainerLow)) {
            Row(Modifier.fillMaxWidth().height(56.dp).padding(start = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                BarIcon(LucideIcons.ChevronLeft, stringResource(R.string.common_back), onClick = { })
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.home_tab_files), color = c.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Box(Modifier.size(44.dp).clip(CircleShape).background(c.surfaceContainer).clickable { menu = true }.semantics { contentDescription = stringResource(R.string.common_more_options) }) {
                    Icon(LucideIcons.EllipsisVertical, null, tint = c.icon, modifier = Modifier.size(24.dp))
                }
            }
            // Tab row
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilesTab.entries.forEach { t ->
                    val active = t == tab
                    Text(
                        stringResource(t.label),
                        color = if (active) c.toolAccent else c.textSecondary,
                        fontSize = 14.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(appShapes.full.toFloat().dp))
                            .background(if (active) c.toolAccent.copy(alpha = 0.12f) else Color.Transparent)
                            .clickable(role = Role.Tab) { tab = t }
                            .semantics { contentDescription = stringResource(t.label) },
                    )
                }
            }
        }
        SheetDivider(inset = 0.dp)
        // File list/grid
        LazyColumn(Modifier.weight(1f)) {
            val rows = when (tab) {
                FilesTab.All -> vm.allFilesRows()
                FilesTab.Starred -> vm.starredRows()
                FilesTab.Recent -> vm.recentRows()
                FilesTab.OnDevice -> vm.localRows()
            }
            if (rows.isEmpty()) {
                item {
                    when (tab) {
                        FilesTab.All -> EmptyState(LucideIcons.Folder, stringResource(R.string.files_no_all_title), stringResource(R.string.files_no_all_body), stringResource(R.string.home_open_file), onBrowse)
                        FilesTab.Starred -> EmptyState(LucideIcons.Star, stringResource(R.string.files_no_starred_title), stringResource(R.string.files_no_starred_body))
                        FilesTab.Recent -> EmptyState(LucideIcons.Clock, stringResource(R.string.files_no_recent_title), stringResource(R.string.files_no_recent_body))
                        FilesTab.OnDevice -> if (!vm.hasFileAccess) EmptyState(LucideIcons.Smartphone, stringResource(R.string.home_device_files_title), stringResource(R.string.home_device_files_body), stringResource(R.string.home_add_folder)) { vm.requestFileAccess() }
                        else EmptyState(LucideIcons.Smartphone, stringResource(R.string.home_no_pdfs_title), stringResource(R.string.home_no_pdfs_body), stringResource(R.string.home_add_folder)) { vm.requestFileAccess() }
                    }
                }
            } else if (gridView) {
                items(rows.chunked(2)) { pair ->
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        pair.forEach { r -> FileGridCell(vm, r, Modifier.weight(1f)) }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                items(rows, key = { it.key }) { r -> FileListRow(vm, r) }
            }
            item { Spacer(Modifier.height(100.dp)) }
        }
    }
    if (menu) {
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = c.surfaceContainer) {
            DropdownMenuItem(text = { Text(stringResource(if (gridView) R.string.home_list_view else R.string.home_grid_view)) }, onClick = { menu = false; gridView = !gridView })
            DropdownMenuItem(text = { Text(stringResource(if (sortBy == 0) R.string.files_sort_by_date else R.string.files_sort_by_name)) }, onClick = { menu = false; sortBy = if (sortBy == 0) 1 else 0 })
            if (tab == FilesTab.Recent && vm.recentList.isNotEmpty()) DropdownMenuItem(text = { Text(stringResource(R.string.home_clear_recent)) }, onClick = { menu = false; confirmClear = true })
        }
    }
    if (confirmClear) {
        io.github.artcraftandroid.pdfcraft.ui.PdfDialog(
            onDismiss = { confirmClear = false }, title = stringResource(R.string.home_clear_recent_title),
            confirm = stringResource(R.string.common_clear), onConfirm = { confirmClear = false; vm.clearRecents() }, destructive = true,
        ) { Text(stringResource(R.string.home_clear_recent_body), color = c.text, fontSize = 14.sp) }
    }
}

/** The Tools screen: categories of tools in a grid. */
@Composable
fun ToolsTab(vm: AppViewModel) {
    val c = pdfColors
    Column(Modifier.fillMaxSize().safeTopPadding()) {
        // Header
        Column(Modifier.background(c.surfaceContainerLow)) {
            Row(Modifier.fillMaxWidth().height(56.dp).padding(start = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                BarIcon(LucideIcons.ChevronLeft, stringResource(R.string.common_back), onClick = { })
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.home_tab_tools), color = c.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
        }
        SheetDivider(inset = 0.dp)
        // Tool categories grid
        LazyVerticalGrid(
            Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 16.dp),
            cells = GridCells.Fixed(2),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            itemsIndexed(ToolCategory.values().size) { i, category ->
                ToolCategoryCard(category, vm)
            }
        }
    }
}

/** A tool category card. */
@Composable
private fun ToolCategoryCard(category: ToolCategory, vm: AppViewModel) {
    val c = pdfColors
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { vm.openToolCategory(category) }
            .padding(16.dp)
            .clip(RoundedCornerShape(appShapes.large.toFloat().dp))
            .background(c.surfaceContainer)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(appShapes.large.toFloat().dp))
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(appShapes.large.toFloat().dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(appShapes.medium.toFloat().dp))
                .background(tint(category.hue, c.dark))
                .shadow(elevation = 1.dp, shape = RoundedCornerShape(appShapes.medium.toFloat().dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(category.icon, null, tint = category.hue, modifier = Modifier.size(36.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(category.title, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(category.description, color = c.textSecondary, fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(horizontal = 8.dp))
    }
}

/** Categories of tools. */
enum class ToolCategory(
    @StringRes val title: Int,
    @StringRes val description: Int,
    val icon: ImageVector,
    val hue: Color,
) {
    Edit(R.string.tools_cat_edit, R.string.tools_cat_edit_desc, LucideIcons.FilePenLine, ToolHues.edit),
    Organize(R.string.tools_cat_organize, R.string.tools_cat_organize_desc, LucideIcons.LayoutGrid, ToolHues.organize),
    Create(R.string.tools_cat_create, R.string.tools_cat_create_desc, LucideIcons.FilePlus2, ToolHues.create),
    Convert(R.string.tools_cat_convert, R.string.tools_cat_convert_desc, LucideIcons.FileOutput, ToolHues.export),
    Protect(R.string.tools_cat_protect, R.string.tools_cat_protect_desc, LucideIcons.FileLock2, ToolHues.protect),
    Ocr(R.string.tools_cat_ocr, R.string.tools_cat_ocr_desc, LucideIcons.Eye, ToolHues.read),
    Scan(R.string.tools_cat_scan, R.string.tools_cat_scan_desc, LucideIcons.Camera, ToolHues.sign),
    More(R.string.tools_cat_more, R.string.tools_cat_more_desc, LucideIcons.MoreHorizontal, ToolHues.compress),
}

fun tint(hue: Color, dark: Boolean): Color =
    if (dark) Color(hue.red * 0.22f + 0.07f, hue.green * 0.22f + 0.07f, hue.blue * 0.22f + 0.09f) else Color(hue.red * 0.12f + 0.88f, hue.green * 0.12f + 0.88f, hue.blue * 0.12f + 0.88f)
