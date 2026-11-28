package com.xiaobu.nce.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaobu.nce.nceApp
import com.xiaobu.nce.ui.AppVmFactory
import com.xiaobu.nce.ui.components.NceTopBar
import com.xiaobu.nce.ui.components.Pill
import com.xiaobu.nce.ui.components.ThinProgress
import com.xiaobu.nce.ui.theme.BrandGreen
import com.xiaobu.nce.ui.theme.BrandGreenLight
import com.xiaobu.nce.ui.theme.CardWhite
import com.xiaobu.nce.ui.theme.Ink
import com.xiaobu.nce.ui.theme.InkFaint
import com.xiaobu.nce.ui.theme.InkSoft
import com.xiaobu.nce.ui.theme.SoftBg
import com.xiaobu.nce.ui.theme.toAccentColor

@Composable
fun LessonListScreen(
    bookId: String,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    val app = LocalContext.current.nceApp
    val viewModel: LessonListViewModel = viewModel(
        key = "lessonList-$bookId",
        factory = AppVmFactory { LessonListViewModel(app, bookId) }
    )
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val accent = state.book?.accent?.toAccentColor() ?: MaterialTheme.colorScheme.primary

    Column(Modifier.fillMaxSize()) {
        NceTopBar(
            title = state.book?.title ?: "课程",
            subtitle = state.book?.subtitle,
            onBack = onBack
        )

        if (state.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Column
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                BookProgressHeader(
                    completed = state.completed,
                    total = state.total,
                    percent = state.percent,
                    accent = accent
                )
                Spacer(Modifier.height(6.dp))
            }

            state.groups.forEach { group ->
                item(key = "unit-${group.id}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = group.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${group.rows.size} 课",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkFaint
                        )
                    }
                }
                items(group.rows, key = { it.lesson.id }) { row ->
                    LessonRowItem(
                        row = row,
                        accent = accent,
                        onClick = { onOpenLesson(row.lesson.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BookProgressHeader(
    completed: Int,
    total: Int,
    percent: Int,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "学习进度",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$completed / $total",
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(10.dp))
            ThinProgress(fraction = percent / 100f, color = accent)
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (completed == 0) "还没开始，点第一课试试" else "已完成 $percent%，继续加油",
                style = MaterialTheme.typography.bodySmall,
                color = InkFaint
            )
        }
    }
}

@Composable
private fun LessonRowItem(
    row: LessonRowUi,
    accent: Color,
    onClick: () -> Unit
) {
    val done = row.status == 2
    val learning = row.status == 1
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        color = when {
                            done -> BrandGreenLight
                            learning -> accent.copy(alpha = 0.12f)
                            else -> SoftBg
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    done -> Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = BrandGreen,
                        modifier = Modifier.size(20.dp)
                    )

                    learning -> Text(
                        text = "${row.percent}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )

                    else -> Text(
                        text = "${row.lesson.number}",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSoft
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = row.lesson.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = row.lesson.titleZh,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            if (learning) {
                Pill(text = "继续", container = accent.copy(alpha = 0.12f), content = accent)
            } else if (!done) {
                Icon(
                    Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = InkFaint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
