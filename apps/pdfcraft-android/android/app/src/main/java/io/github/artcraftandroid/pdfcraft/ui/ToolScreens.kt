package io.github.artcraftandroid.pdfcraft.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.IntOffset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Stroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.artcraftandroid.pdfcraft.R
import io.github.artcraftandroid.pdfcraft.text
import io.github.artcraftandroid.pdfcraft.ui.AppViewModel
import io.github.artcraftandroid.pdfcraft.ui.BarIcon
import io.github.artcraftandroid.pdfcraft.ui.ExpressiveRoles
import io.github.artcraftandroid.pdfcraft.ui.LucideIcons
import io.github.artcraftandroid.pdfcraft.ui.PdfDialog
import io.github.artcraftandroid.pdfcraft.ui.PdfField
import io.github.artcraftandroid.pdfcraft.ui.PdfSheet
import io.github.artcraftandroid.pdfcraft.ui.SheetDivider
import io.github.artcraftandroid.pdfcraft.ui.SheetRow
import io.github.artcraftandroid.pdfcraft.ui.WordWrapLabel
import io.github.artcraftandroid.pdfcraft.ui.expressiveRoles
import io.github.artcraftandroid.pdfcraft.ui.pdfColors
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The tool screens shown over the app when a tool is started from the home screen. */
@Composable
fun ToolScreenRoot(vm: AppViewModel, onDone: () -> Unit) {
    val c = pdfColors
    Box(Modifier.fillMaxSize().background(c.surface)) {
        when (vm.currentToolScreen) {
            is ToolScreen.Compress -> CompressScreen(vm, onDone)
            is ToolScreen.Combine -> CombineScreen(vm, onDone)
            is ToolScreen.Protect -> ProtectScreen(vm, onDone)
            is ToolScreen.Create -> CreateScreen(vm, onDone)
            is ToolScreen.Crop -> CropScreen(vm, onDone)
            is ToolScreen.Export -> ExportScreen(vm, onDone)
            is ToolScreen.Scan -> ScanScreen(vm, onDone)
        }
    }
}

/** Title bar for tool screens: the tool name on the left, the actions on the right. */
@Composable
fun ToolHeader(title: String, actions: @Composable RowScope.() -> Unit = {}) {
    val c = pdfColors
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 8.dp, end = 4.dp)
            .background(c.surfaceContainerLow)
            .drawBehind { drawLine(c.outlineVariant, Offset(0f, 56.dp.toPx()), Offset(size.width, 56.dp.toPx()), 1.dp.toPx()) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BackHandler { }
        BarIcon(LucideIcons.ChevronLeft, stringResource(R.string.common_back), onClick = { })
        Spacer(Modifier.width(4.dp))
        Text(title, color = c.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Row(Modifier.padding(end = 4.dp)) { actions() }
    }
}

/** A tool's page grid: the pages of a PDF as a list of thumbnails. */
@Composable
fun ToolPageGrid(
    vm: AppViewModel,
    pages: Int,
    selected: Int,
    onPageClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = pdfColors
    Column(modifier.padding(vertical = 16.dp)) {
        LazyColumn(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            items(pages) { i ->
                val active = i == selected
                val thumb = vm.thumbnails.of(vm.openDocument?.key ?: "")
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(appShapes.medium.toFloat().dp))
                        .background(if (active) c.toolAccent.copy(alpha = 0.12f) else c.surfaceContainer)
                        .border(if (active) 2.dp else 1.dp, if (active) c.toolAccent else c.outlineVariant, RoundedCornerShape(appShapes.medium.toFloat().dp))
                        .clickable(onClick = { onPageClick(i) }),
                    contentAlignment = Alignment.Center,
                ) {
                    if (thumb != null) Image(thumb, null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                    else {
                        Text("${i + 1}", color = c.textSecondary, fontSize = 24.sp, fontWeight = FontWeight.Medium)
                    }
                    if (active) {
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(8.dp)
                                .clip(CircleShape)
                                .background(c.toolAccent)
                                .size(20.dp),
                            contentAlignment = Alignment.Center,
                        ) { Icon(LucideIcons.Check, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
                    }
                }
            }
        }
    }
}

/** A button in a tool's action bar: icon + label, filled or outlined. */
@Composable
fun ToolActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    enabled: Boolean = true,
    destructive: Boolean = false,
) {
    val c = pdfColors
    val roles = expressiveRoles
    val fill = if (destructive) c.red else roles.primary
    val onFill = Color.White
    val content = if (filled) onFill else if (destructive) c.red else c.text
    val borderColor = if (filled) Color.Transparent else if (destructive) c.red else c.outline
    Box(
        modifier
            .height(40.dp)
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(appShapes.full.toFloat().dp))
            .then(if (filled) Modifier.background(if (enabled) fill else c.disabled) else Modifier.border(1.5.dp, borderColor, RoundedCornerShape(appShapes.full.toFloat().dp)))
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = content, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, color = content, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** A section header inside a tool screen. */
@Composable
fun ToolSection(title: String) {
    val c = pdfColors
    Text(title, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, top = 24.dp, bottom = 12.dp))
}

/** A toggle row in a tool screen: label, description, then the switch. */
@Composable
fun ToolToggleRow(label: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val c = pdfColors
    Row(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(description, color = c.textSecondary, fontSize = 13.sp)
        }
        io.github.artcraftandroid.pdfcraft.ui.PdfSwitch(checked, onChange)
    }
}

/** A slider row in a tool screen: label, value, then the slider. */
@Composable
fun ToolSliderRow(label: String, value: Float, range: Float = 1f, onChange: (Float) -> Unit, modifier: Modifier = Modifier) {
    val c = pdfColors
    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text("%.0f%%".format(value * 100), color = c.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        androidx.compose.material3.Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 0f..range,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = c.toolAccent,
                trackColor = c.toolAccent.copy(alpha = 0.3f),
                activeTrackColor = c.toolAccent,
                inactiveTrackColor = c.outlineVariant,
            ),
        )
    }
}

/** A text field row in a tool screen. */
@Composable
fun ToolTextFieldRow(label: String, value: String, onChange: (String) -> Unit, placeholder: String = "", modifier: Modifier = Modifier) {
    val c = pdfColors
    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text(label, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            label = { Text(placeholder, color = c.textSecondary) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(color = c.text, fontSize = 16.sp),
            colors = OutlinedTextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = c.toolAccent,
                unfocusedBorderColor = c.outline,
                cursorColor = c.toolAccent,
                disabledBorderColor = c.outlineVariant,
            ),
        )
    }
}

/** A dropdown row in a tool screen. */
@Composable
fun ToolDropdownRow<T>(
    label: String,
    selected: T,
    options: List<T>,
    labelFor: (T) -> String,
    onChange: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = pdfColors
    var expanded by remember { mutableStateOf(false) }
    Box(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                Text(labelFor(selected), color = c.toolAccent, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Icon(LucideIcons.ChevronDown, null, tint = c.icon, modifier = Modifier.size(20.dp))
            }
            androidx.compose.foundation.layout.Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(appShapes.medium.toFloat().dp))
                    .border(1.dp, if (expanded) c.toolAccent else c.outline, RoundedCornerShape(appShapes.medium.toFloat().dp))
                    .background(c.surface)
                    .clickable(onClick = { expanded = !expanded }),
            ) {
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = c.surface) {
                    options.forEach { opt ->
                        DropdownMenuItem(text = { Text(labelFor(opt), color = c.text, fontSize = 15.sp) }, onClick = { expanded = false; onChange(opt) })
                    }
                }
            }
        }
    }
}

/** A compact card for a tool's settings: icon, title, then content. */
@Composable
fun ToolSettingsCard(icon: ImageVector, title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = pdfColors
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(appShapes.medium.toFloat().dp))
            .background(c.surfaceContainer)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(appShapes.medium.toFloat().dp)),
    ) {
        Column {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = c.toolAccent, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
                Text(title, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            content()
        }
    }
}

/** A progress indicator with a label, used in tool screens. */
@Composable
fun ToolProgress(label: String, progress: Float, modifier: Modifier = Modifier) {
    val c = pdfColors
    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text("%.0f%%".format(progress * 100), color = c.toolAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        androidx.compose.material3.LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(appShapes.full.toFloat().dp)),
            trackColor = c.outlineVariant,
            color = c.toolAccent,
        )
    }
}

/** Compress PDF screen. */
@Composable
private fun CompressScreen(vm: AppViewModel, onDone: () -> Unit) {
    val c = pdfColors
    var quality by remember { mutableStateOf(0.7f) }
    ToolScreenLayout(title = stringResource(R.string.tool_compress_title)) {
        ToolSection(stringResource(R.string.tool_compress_settings))
        ToolSliderRow(stringResource(R.string.tool_compress_quality), quality) { quality = it }
        ToolProgress(stringResource(R.string.tool_compress_progress), 0f)
        ToolActionButton(LucideIcons.FileArchive, stringResource(R.string.common_tool_compress), onClick = {
            // Compress logic
        }, filled = true)
    }
}

/** Combine PDFs screen. */
@Composable
private fun CombineScreen(vm: AppViewModel, onDone: () -> Unit) {
    ToolScreenLayout(title = stringResource(R.string.tool_combine_title)) {
        ToolSection(stringResource(R.string.tool_combine_files))
        ToolActionButton(LucideIcons.FilePlus2, stringResource(R.string.tool_combine_add_files), onClick = {
            vm.pickFiles(FilePickKind.Combine)
        })
        ToolActionButton(LucideIcons.Combine, stringResource(R.string.common_tool_combine), onClick = {
            // Combine logic
        }, filled = true)
    }
}

/** Protect PDF (password) screen. */
@Composable
private fun ProtectScreen(vm: AppViewModel, onDone: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var permissions by remember { mutableStateOf("") }
    ToolScreenLayout(title = stringResource(R.string.tool_protect_title)) {
        ToolSection(stringResource(R.string.tool_protect_password))
        ToolTextFieldRow(stringResource(R.string.tool_protect_password_label), password, { password = it }, placeholder = stringResource(R.string.tool_protect_password_hint))
        ToolTextFieldRow(stringResource(R.string.tool_protect_confirm_label), confirm, { confirm = it }, placeholder = stringResource(R.string.tool_protect_confirm_hint))
        ToolSection(stringResource(R.string.tool_protect_permissions))
        ToolDropdownRow(stringResource(R.string.tool_protect_permissions_label), permissions, listOf("", "print", "modify", "copy", "annotate"), { it }, { permissions = it })
        ToolActionButton(LucideIcons.FileLock2, stringResource(R.string.common_tool_set_password), onClick = {
            // Protect logic
        }, filled = true)
    }
}

/** Create PDF screen. */
@Composable
private fun CreateScreen(vm: AppViewModel, onDone: () -> Unit) {
    ToolScreenLayout(title = stringResource(R.string.tool_create_title)) {
        ToolSection(stringResource(R.string.tool_create_from))
        ToolActionButton(LucideIcons.Image, stringResource(R.string.tool_create_from_images), onClick = {
            vm.pickFiles(FilePickKind.CreateFromImages)
        })
        ToolActionButton(LucideIcons.FileText, stringResource(R.string.tool_create_from_text), onClick = {
            // Create from text
        })
        ToolActionButton(LucideIcons.FileCode, stringResource(R.string.tool_create_from_office), onClick = {
            vm.pickFiles(FilePickKind.CreateFromOffice)
        })
        ToolActionButton(LucideIcons.FilePlus2, stringResource(R.string.common_tool_create_pdf), onClick = {
            // Create logic
        }, filled = true)
    }
}

/** Crop PDF screen. */
@Composable
private fun CropScreen(vm: AppViewModel, onDone: () -> Unit) {
    ToolScreenLayout(title = stringResource(R.string.tool_crop_title)) {
        ToolSection(stringResource(R.string.tool_crop_pages))
        ToolPageGrid(vm, 0, 0) { }
        ToolActionButton(LucideIcons.Crop, stringResource(R.string.common_tool_crop_pages), onClick = {
            // Crop logic
        }, filled = true)
    }
}

/** Export PDF screen. */
@Composable
private fun ExportScreen(vm: AppViewModel, onDone: () -> Unit) {
    var format by remember { mutableStateOf("images") }
    ToolScreenLayout(title = stringResource(R.string.tool_export_title)) {
        ToolSection(stringResource(R.string.tool_export_format))
        ToolDropdownRow(stringResource(R.string.tool_export_format_label), format, listOf("images", "text", "office"), { it }, { format = it })
        ToolActionButton(LucideIcons.FileOutput, stringResource(R.string.common_tool_export), onClick = {
            // Export logic
        }, filled = true)
    }
}

/** Scan to PDF screen. */
@Composable
private fun ScanScreen(vm: AppViewModel, onDone: () -> Unit) {
    ToolScreenLayout(title = stringResource(R.string.tool_scan_title)) {
        ToolSection(stringResource(R.string.tool_scan_settings))
        ToolActionButton(LucideIcons.Camera, stringResource(R.string.tool_scan_capture), onClick = {
            vm.startScan()
        }, filled = true)
        ToolActionButton(LucideIcons.FilePlus2, stringResource(R.string.tool_scan_add_page), onClick = {
            // Add page
        })
        ToolActionButton(LucideIcons.FileArchive, stringResource(R.string.tool_scan_save_pdf), onClick = {
            // Save PDF
        }, filled = true)
    }
}

/** Common layout for tool screens. */
@Composable
fun ToolScreenLayout(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val c = pdfColors
    Column(modifier.fillMaxSize()) {
        ToolHeader(title)
        Column(
            Modifier
                .fillMaxSize()
                .padding(bottom = 100.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            content()
        }
        Box(Modifier.fillMaxWidth().height(80.dp).background(c.surfaceContainerLow).padding(horizontal = 16.dp, vertical = 12.dp)) {
            // Bottom action bar space
        }
    }
}
