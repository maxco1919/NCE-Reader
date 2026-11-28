package com.xiaobu.nce.ui.home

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaobu.nce.data.model.Book
import com.xiaobu.nce.data.model.Lesson
import com.xiaobu.nce.nceApp
import com.xiaobu.nce.ui.AppVmFactory
import com.xiaobu.nce.ui.components.Pill
import com.xiaobu.nce.ui.components.SectionHeader
import com.xiaobu.nce.ui.components.ThinProgress
import com.xiaobu.nce.ui.theme.BrandAmber
import com.xiaobu.nce.ui.theme.BrandBlue
import com.xiaobu.nce.ui.theme.BrandBlueLight
import com.xiaobu.nce.ui.theme.BrandGreen
import com.xiaobu.nce.ui.theme.CardWhite
import com.xiaobu.nce.ui.theme.Ink
import com.xiaobu.nce.ui.theme.InkFaint
import com.xiaobu.nce.ui.theme.InkSoft
import com.xiaobu.nce.ui.theme.LineColor
import com.xiaobu.nce.ui.theme.SoftBg
import com.xiaobu.nce.ui.theme.toAccentColor
import com.xiaobu.nce.util.Dates

@Composable
fun HomeScreen(
    onOpenBook: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val app = LocalContext.current.nceApp
    val viewModel: HomeViewModel = viewModel(factory = AppVmFactory { HomeViewModel(app) })
    val state by viewModel.ui.collectAsStateWithLifecycle()

    if (state.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = BrandBlue)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ---------- 问候 ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "${Dates.greeting()}，同学",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${Dates.monthDay()} · 已学 ${state.totalCompleted}/${state.totalLessons} 课",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkFaint
                )
            }
            Row(
                modifier = Modifier
                    .background(BrandAmber.copy(alpha = 0.14f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = BrandAmber,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = "${state.streak} 天",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandAmber
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // ---------- 继续学习 ----------
        val lesson = state.continueLesson
        if (lesson != null) {
            ContinueCard(
                lesson = lesson,
                bookTitle = state.continueBook?.title.orEmpty(),
                percent = state.continuePercent,
                onClick = { onOpenLesson(lesson.id) }
            )
        } else {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = BrandBlue,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("全部课程已学完", color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "去收藏夹复习生词，或重读喜欢的课文吧",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ---------- 快捷入口 ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickTile(
                icon = Icons.Rounded.MenuBook,
                label = "全部课程",
                tint = BrandBlue,
                modifier = Modifier.weight(1f),
                onClick = onOpenLibrary
            )
            QuickTile(
                icon = Icons.Rounded.BookmarkBorder,
                label = "我的收藏",
                tint = BrandAmber,
                modifier = Modifier.weight(1f),
                onClick = onOpenFavorites
            )
            QuickTile(
                icon = Icons.Rounded.Edit,
                label = "学习笔记",
                tint = BrandGreen,
                modifier = Modifier.weight(1f),
                onClick = onOpenNotes
            )
            QuickTile(
                icon = Icons.Rounded.BarChart,
                label = "学习统计",
                tint = Color(0xFF8B5CF6),
                modifier = Modifier.weight(1f),
                onClick = onOpenProfile
            )
        }

        Spacer(Modifier.height(22.dp))

        // ---------- 教材 ----------
        SectionHeader(title = "教材", actionText = "全部", onAction = onOpenLibrary)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.books, key = { it.id }) { book ->
                BookMiniCard(
                    book = book,
                    completed = state.completedByBook[book.id] ?: 0,
                    onClick = { onOpenBook(book.id) }
                )
            }
        }

        // ---------- 最近学习 ----------
        if (state.recent.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            SectionHeader(title = "最近学习")
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.recent.forEach { item ->
                    RecentRow(item = item, onClick = { onOpenLesson(item.lessonId) })
                }
            }
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun ContinueCard(
    lesson: Lesson,
    bookTitle: String,
    percent: Int,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = BrandBlue,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill(
                    text = "继续学习",
                    container = Color.White.copy(alpha = 0.18f),
                    content = Color.White
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = bookTitle,
                    color = Color.White.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "第 ${lesson.number} 课 · ${lesson.title}",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (lesson.titleZh.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = lesson.titleZh,
                    color = Color.White.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.height(16.dp))
            ThinProgress(
                fraction = percent / 100f,
                color = Color.White,
                track = Color.White.copy(alpha = 0.24f)
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (percent == 0) "还没开始，从第一句听起" else "已读 $percent%",
                    color = Color.White.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    modifier = Modifier.clickable(onClick = onClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = BrandBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "去点读",
                            color = BrandBlue,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .background(CardWhite, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(tint.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = InkSoft)
    }
}

@Composable
private fun BookMiniCard(
    book: Book,
    completed: Int,
    onClick: () -> Unit
) {
    val accent = book.accent.toAccentColor()
    val total = book.lessonTotal.coerceAtLeast(1)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        modifier = Modifier
            .width(158.dp)
            .clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(accent.copy(alpha = 0.12f), RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = book.id.takeLast(1),
                        color = accent,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (book.level.isNotBlank()) {
                    Pill(text = book.level, container = SoftBg, content = InkSoft)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = book.subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = InkFaint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(12.dp))
            ThinProgress(fraction = completed.toFloat() / total, color = accent, height = 5)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "已学 $completed/${book.lessonTotal} 课",
                style = MaterialTheme.typography.labelMedium,
                color = InkFaint
            )
        }
    }
}

@Composable
private fun RecentRow(item: RecentItem, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(SoftBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (item.status == 2) "✓" else "${item.percent}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (item.status == 2) BrandGreen else InkSoft,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.bookTitle} · ${item.titleZh}",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = InkFaint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
