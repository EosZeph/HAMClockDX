package com.hamclock.dx.ui.clock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hamclock.dx.data.callsign.CallsignResolver
import com.hamclock.dx.domain.model.ClockBoardMode
import com.hamclock.dx.domain.model.ClockLayout
import com.hamclock.dx.domain.model.ClockSettings
import com.hamclock.dx.domain.model.ClockThemeStyle
import com.hamclock.dx.domain.model.DataRefreshInterval
import com.hamclock.dx.domain.model.PrimaryTimeZone
import com.hamclock.dx.ui.theme.LocalClockPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ClockSettingsSheet(
    settings: ClockSettings,
    onDismiss: () -> Unit,
    onApply: (ClockSettings) -> Unit,
) {
    val palette = LocalClockPalette.current
    var draft by remember(settings) { mutableStateOf(settings) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val detectedCountry = CallsignResolver.resolve(draft.callsign)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.foreground,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = "时钟设置",
                color = palette.foreground,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = palette.divider)

            SettingsSection("布局") {
                ChoiceRow(
                    options = ClockLayout.entries,
                    selected = draft.layout,
                    label = ClockLayout::label,
                    onSelected = { draft = draft.copy(layout = it) },
                )
            }

            SettingsSection("风格") {
                ChoiceRow(
                    options = ClockThemeStyle.entries,
                    selected = draft.theme,
                    label = ClockThemeStyle::label,
                    onSelected = { draft = draft.copy(theme = it) },
                )
            }

            SettingsSection("主时间") {
                ChoiceRow(
                    options = PrimaryTimeZone.entries,
                    selected = draft.primaryTimeZone,
                    label = { if (it == PrimaryTimeZone.UTC) "UTC" else "本地时间" },
                    onSelected = { draft = draft.copy(primaryTimeZone = it) },
                )
            }

            SettingsSection("数据面板") {
                ChoiceRow(
                    options = ClockBoardMode.entries,
                    selected = draft.boardMode,
                    label = ClockBoardMode::label,
                    onSelected = { draft = draft.copy(boardMode = it) },
                )
            }

            SettingsSection("台站资料") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = draft.callsign,
                        onValueChange = {
                            draft = draft.copy(callsign = it.uppercase().take(12))
                        },
                        label = { Text("呼号") },
                        supportingText = {
                            Text(
                                text = detectedCountry?.let { "${it.flag} ${it.nameZh}" }
                                    ?: "◎ 未识别地区",
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = draft.grid,
                        onValueChange = {
                            draft = draft.copy(grid = it.uppercase().take(6))
                        },
                        label = { Text("网格") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            SettingsSection("显示项目") {
                ToggleRow(
                    title = "显示秒数",
                    checked = draft.showSeconds,
                    onCheckedChange = { draft = draft.copy(showSeconds = it) },
                )
                ToggleRow(
                    title = "显示副时间",
                    checked = draft.showLocal,
                    onCheckedChange = { draft = draft.copy(showLocal = it) },
                )
                ToggleRow(
                    title = "显示日期",
                    checked = draft.showDate,
                    onCheckedChange = { draft = draft.copy(showDate = it) },
                )
                ToggleRow(
                    title = "显示网格",
                    checked = draft.showGrid,
                    onCheckedChange = { draft = draft.copy(showGrid = it) },
                )
                ToggleRow(
                    title = "显示波段",
                    checked = draft.showBands,
                    onCheckedChange = { draft = draft.copy(showBands = it) },
                )
                ToggleRow(
                    title = "显示数据来源与更新时间",
                    checked = draft.showDataInfo,
                    onCheckedChange = { draft = draft.copy(showDataInfo = it) },
                )
            }

            SettingsSection("数据更新") {
                ChoiceRow(
                    options = DataRefreshInterval.entries,
                    selected = draft.dataRefreshInterval,
                    label = DataRefreshInterval::label,
                    onSelected = { draft = draft.copy(dataRefreshInterval = it) },
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "NOAA SWPC 与 HamQSL 按所选间隔在前台自动刷新，离线时保留缓存。",
                    color = palette.dim,
                    fontSize = 11.sp,
                )
            }

            SettingsSection("字号缩放") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${(draft.fontScale * 100).toInt()}%",
                        color = palette.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Slider(
                        value = draft.fontScale,
                        onValueChange = {
                            draft = draft.copy(fontScale = it.coerceIn(0.7f, 1.4f))
                        },
                        valueRange = 0.7f..1.4f,
                        steps = 6,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Zeph",
                    color = palette.dim,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
                Spacer(Modifier.padding(horizontal = 4.dp))
                Button(onClick = { onApply(draft) }) {
                    Text("应用")
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    val palette = LocalClockPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp),
    ) {
        Text(
            text = title,
            color = palette.accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        content()
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = palette.divider.copy(alpha = 0.7f))
    }
}

@Composable
private fun <T> ChoiceRow(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelected: (T) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, value ->
            SegmentedButton(
                selected = value == selected,
                onClick = { onSelected(value) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                label = {
                    Text(
                        text = label(value),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 12.sp,
                    )
                },
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalClockPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = palette.foreground,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
