package com.xiaobu.nce.ui.profile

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaobu.nce.nceApp
import com.xiaobu.nce.ui.AppVmFactory
import com.xiaobu.nce.ui.components.Divider
import com.xiaobu.nce.ui.components.NceTopBar
import com.xiaobu.nce.ui.components.SettingRow
import com.xiaobu.nce.ui.theme.BrandAmber
import com.xiaobu.nce.ui.theme.BrandBlue
import com.xiaobu.nce.ui.theme.BrandBlueLight
import com.xiaobu.nce.ui.theme.BrandGreen
import com.xiaobu.nce.ui.theme.BrandGreenLight
import com.xiaobu.nce.ui.theme.CardWhite
import com.xiaobu.nce.ui.theme.Ink
import com.xiaobu.nce.ui.theme.InkFaint
import com.xiaobu.nce.ui.theme.InkSoft
import com.xiaobu.nce.ui.theme.LineColor
import com.xiaobu.nce.ui.theme.SoftBg
import com.xiaobu.nce.util.Dates

@Composable
fun ProfileScreen(
    onOpenNotes: () -> Unit,
    onOpenFavorites: () -> Unit
) {
    val app = LocalContext.current.nceApp
    val viewModel: ProfileViewModel = viewModel(factory = AppVmFactory { ProfileViewModel(app) })
    val state by viewModel.ui.collectAsStateWithLifecycle()
    var showClearConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        NceTopBar(title = "我的学习", subtitle = "坚持比聪明更重要")

        // 统计
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile(
                icon = Icons.Rounded.Check,
                tint = BrandGreen,
                value = "${state.completed}",
                label = "完成课数",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                icon = Icons.Rounded.Timer,
                tint = BrandBlue,
                value = Dates.formatDuration(state.studySeconds),
                label = "累计时长",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile(
                icon = Icons.Rounded.LocalFireDepartment,
                tint = BrandAmber,
                value = "${state.streak} 天",
                label = "连续学习",
                modifier = Modifier.weight(1f)
            )
            StatTile(
                icon = Icons.Rounded.BookmarkBorder,
                tint = Color(0xFF8B5CF6),
                value = "${state.favoriteCount}",
                label = "收藏条目",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(20.dp))

        // 快捷入口
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenNotes)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = BrandBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("我的笔记", style = MaterialTheme.typography.bodyLarge, color = Ink)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${state.noteCount} 条",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkFaint
                    )
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = InkFaint,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Divider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenFavorites)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.BookmarkBorder,
                        contentDescription = null,
                        tint = BrandAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("我的收藏", style = MaterialTheme.typography.bodyLarge, color = Ink)
                    Spacer(Modifier.weight(1f))
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = InkFaint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // 学习设置
        Text(
            text = "学习设置",
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 20.dp, bottom = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column {
                SettingRow(title = "每日目标", description = "一天完成几课") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1, 2, 3, 5).forEach { goal ->
                            FilterChip(
                                selected = state.dailyGoal == goal,
                                onClick = { viewModel.setDailyGoal(goal) },
                                label = { Text("$goal") },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = SoftBg
                                ),
                                border = null
                            )
                        }
                    }
                }
                Divider()
                SettingRow(title = "朗读语速", description = "点读时的语速") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0.75f, 1.0f, 1.25f).forEach { rate ->
                            val selected = state.speechRate == rate
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setSpeechRate(rate) },
                                label = { Text("${rate}x") },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = SoftBg
                                ),
                                border = null
                            )
                        }
                    }
                }
                Divider()
                SettingRow(title = "显示中文", description = "课文页是否显示译文") {
                    Switch(
                        checked = state.showTranslation,
                        onCheckedChange = { viewModel.setShowTranslation(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BrandBlue
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // 数据
        Text(
            text = "数据",
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 20.dp, bottom = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showClearConfirm = true }
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("清空学习记录", style = MaterialTheme.typography.bodyLarge, color = Ink)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "收藏和笔记不受影响",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkFaint
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Text(
            text = "小布新概念 v1.0.0 · 课程内容为示例数据，可替换 assets/courses.json",
            style = MaterialTheme.typography.labelMedium,
            color = InkFaint,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(28.dp))
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("清空学习记录？") },
            text = { Text("会清除所有课程进度和学习时长统计，收藏与笔记会保留。此操作不可撤销。") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearStudyRecord()
                    showClearConfirm = false
                }) { Text("清空", color = BrandAmber) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("取消") }
            },
            containerColor = CardWhite
        )
    }
}

@Composable
private fun StatTile(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        modifier = modifier
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(tint.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    fontWeight = FontWeight.Bold
                )
                Text(text = label, style = MaterialTheme.typography.labelMedium, color = InkFaint)
            }
        }
    }
}
