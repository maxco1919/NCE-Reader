package com.xiaobu.nce.ui.collect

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
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaobu.nce.data.local.Favorite
import com.xiaobu.nce.nceApp
import com.xiaobu.nce.ui.AppVmFactory
import com.xiaobu.nce.ui.components.EmptyState
import com.xiaobu.nce.ui.components.NceTopBar
import com.xiaobu.nce.ui.components.Pill
import com.xiaobu.nce.ui.theme.BrandAmber
import com.xiaobu.nce.ui.theme.BrandAmberLight
import com.xiaobu.nce.ui.theme.BrandBlue
import com.xiaobu.nce.ui.theme.BrandBlueLight
import com.xiaobu.nce.ui.theme.CardWhite
import com.xiaobu.nce.ui.theme.Ink
import com.xiaobu.nce.ui.theme.InkFaint
import com.xiaobu.nce.ui.theme.InkSoft
import com.xiaobu.nce.ui.theme.SoftBg

private val FILTERS = listOf(
    "all" to "全部",
    "word" to "单词",
    "sentence" to "句子",
    "lesson" to "课文"
)

@Composable
fun FavoritesScreen(onOpenLesson: (String) -> Unit) {
    val app = LocalContext.current.nceApp
    val viewModel: FavoritesViewModel = viewModel(factory = AppVmFactory { FavoritesViewModel(app) })
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf("all") }

    val shown = if (filter == "all") favorites else favorites.filter { it.refType == filter }

    Column(Modifier.fillMaxSize()) {
        NceTopBar(title = "我的收藏", subtitle = "生词、句子和课文都在这里")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FILTERS.forEach { (key, label) ->
                val selected = filter == key
                FilterChip(
                    selected = selected,
                    onClick = { filter = key },
                    label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandBlue,
                        selectedLabelColor = CardWhite,
                        containerColor = CardWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = if (selected) BrandBlue else SoftBg,
                        selectedBorderColor = BrandBlue
                    )
                )
            }
        }

        if (shown.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.BookmarkBorder,
                title = "还没有收藏",
                description = "在课文页点单词或句子旁的星标，就能把它们收进来"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shown, key = { it.id }) { item ->
                    FavoriteCard(
                        favorite = item,
                        onClick = { if (item.lessonId.isNotBlank()) onOpenLesson(item.lessonId) },
                        onDelete = { viewModel.remove(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteCard(favorite: Favorite, onClick: () -> Unit, onDelete: () -> Unit) {
    val (label, container, content) = when (favorite.refType) {
        "word" -> Triple("单词", BrandBlueLight, BrandBlue)
        "sentence" -> Triple("句子", BrandAmberLight, BrandAmber)
        else -> Triple("课文", SoftBg, InkSoft)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(text = label, container = container, content = content)
                    if (favorite.extra.isNotBlank()) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = favorite.extra,
                            style = MaterialTheme.typography.labelMedium,
                            color = InkFaint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = favorite.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (favorite.content.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = favorite.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = "取消收藏",
                    tint = InkFaint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
