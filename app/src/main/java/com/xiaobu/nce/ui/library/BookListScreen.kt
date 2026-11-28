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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.xiaobu.nce.ui.theme.BrandBlue
import com.xiaobu.nce.ui.theme.CardWhite
import com.xiaobu.nce.ui.theme.Ink
import com.xiaobu.nce.ui.theme.InkFaint
import com.xiaobu.nce.ui.theme.InkSoft
import com.xiaobu.nce.ui.theme.SoftBg
import com.xiaobu.nce.ui.theme.toAccentColor

@Composable
fun BookListScreen(onOpenBook: (String) -> Unit) {
    val app = LocalContext.current.nceApp
    val viewModel: BookListViewModel = viewModel(factory = AppVmFactory { BookListViewModel(app) })
    val state by viewModel.ui.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        NceTopBar(title = "书架", subtitle = "选一册，从第一课慢慢读")

        if (state.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BrandBlue)
            }
            return@Column
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.items, key = { it.book.id }) { item ->
                BookRowCard(item = item, onClick = { onOpenBook(item.book.id) })
            }
        }
    }
}

@Composable
private fun BookRowCard(item: BookCardUi, onClick: () -> Unit) {
    val accent = item.book.accent.toAccentColor()
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(16.dp)) {
            // 左侧书脊
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(112.dp)
                    .background(accent, RoundedCornerShape(3.dp))
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.book.level.isNotBlank()) {
                        Pill(text = item.book.level, container = accent.copy(alpha = 0.12f), content = accent)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = "共 ${item.book.lessonTotal} 课",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkFaint
                    )
                    Spacer(Modifier.weight(1f))
                    if (item.learning > 0) {
                        Pill(
                            text = "在学 ${item.learning}",
                            container = SoftBg,
                            content = InkSoft
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = item.book.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.book.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.book.description.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.book.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ThinProgress(
                        fraction = item.percent / 100f,
                        color = accent,
                        height = 5,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "${item.completed}/${item.book.lessonTotal}",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSoft,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = InkFaint,
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.CenterVertically)
            )
        }
    }
}
