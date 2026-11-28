package com.xiaobu.nce.ui.lesson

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaobu.nce.data.local.Note
import com.xiaobu.nce.data.model.Line
import com.xiaobu.nce.data.model.Sentence
import com.xiaobu.nce.data.model.Vocab
import com.xiaobu.nce.nceApp
import com.xiaobu.nce.ui.AppVmFactory
import com.xiaobu.nce.ui.components.NceTopBar
import com.xiaobu.nce.ui.components.Pill
import com.xiaobu.nce.ui.components.ThinProgress
import com.xiaobu.nce.ui.theme.BrandAmber
import com.xiaobu.nce.ui.theme.BrandAmberLight
import com.xiaobu.nce.ui.theme.BrandBlue
import com.xiaobu.nce.ui.theme.BrandBlueLight
import com.xiaobu.nce.ui.theme.BrandGreen
import com.xiaobu.nce.ui.theme.BrandGreenLight
import com.xiaobu.nce.ui.theme.CardWhite
import com.xiaobu.nce.ui.theme.Ink
import com.xiaobu.nce.ui.theme.InkFaint
import com.xiaobu.nce.ui.theme.InkSoft
import com.xiaobu.nce.ui.theme.LineColor
import com.xiaobu.nce.ui.theme.PageBg
import com.xiaobu.nce.ui.theme.SoftBg
import com.xiaobu.nce.ui.theme.toAccentColor

private val TABS = listOf("课文", "单词", "句子")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    lessonId: String,
    onBack: () -> Unit,
    onOpenPractice: () -> Unit
) {
    val app = LocalContext.current.nceApp
    val viewModel: LessonViewModel = viewModel(
        key = "lesson-$lessonId",
        factory = AppVmFactory { LessonViewModel(app, lessonId) }
    )
    val state by viewModel.ui.collectAsStateWithLifecycle()

    var tab by remember { mutableStateOf(0) }
    var showNotes by remember { mutableStateOf(false) }

    DisposableEffect(viewModel) {
        onDispose { viewModel.stopPlayback() }
    }

    val lesson = state.lesson

    if (state.loading || lesson == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = BrandBlue)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
    ) {
        NceTopBar(
            title = "第 ${lesson.number} 课",
            subtitle = lesson.title,
            onBack = onBack,
            actions = {
                IconButton(onClick = viewModel::toggleLessonFavorite) {
                    Icon(
                        imageVector = if (state.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "收藏本课",
                        tint = if (state.isFavorite) BrandAmber else InkSoft
                    )
                }
                IconButton(onClick = { showNotes = true }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "笔记", tint = InkSoft)
                }
            }
        )

        TabRow(
            selectedTabIndex = tab,
            containerColor = Color.Transparent,
            contentColor = BrandBlue,
            divider = {}
        ) {
            TABS.forEachIndexed { index, label ->
                Tab(
                    selected = tab == index,
                    onClick = { tab = index },
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (tab == index) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (tab) {
                0 -> DialogueTab(state = state, viewModel = viewModel, onOpenPractice = onOpenPractice)
                1 -> VocabTab(state = state, viewModel = viewModel)
                else -> SentenceTab(state = state, viewModel = viewModel)
            }
        }

        PlayerBar(state = state, viewModel = viewModel)
    }

    if (showNotes) {
        NoteSheet(
            notes = state.notes,
            onDismiss = { showNotes = false },
            onSave = { viewModel.saveNote(it) },
            onUpdate = { id, text -> viewModel.updateNote(id, text) },
            onDelete = { viewModel.deleteNote(it) }
        )
    }
}

// ---------------- 课文 ----------------

@Composable
private fun DialogueTab(
    state: LessonUiState,
    viewModel: LessonViewModel,
    onOpenPractice: () -> Unit
) {
    val lesson = state.lesson ?: return
    val accent = state.book?.accent?.toAccentColor() ?: BrandBlue

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            SceneCard(
                scene = lesson.scene,
                grammar = lesson.grammar,
                accent = accent
            )
            Spacer(Modifier.height(4.dp))
        }

        itemsIndexed(lesson.dialogue, key = { index, _ -> "line-$index" }) { index, line ->
            DialogueLine(
                line = line,
                index = index,
                active = index == state.activeLine,
                showTranslation = state.showTranslation,
                accent = accent,
                onSpeak = {
                    viewModel.tapLine(index)
                }
            )
        }

        item {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenPractice,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("做本课练习")
                }
                Button(
                    onClick = { viewModel.markComplete() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.status == 2) BrandGreenLight else CardWhite,
                        contentColor = if (state.status == 2) BrandGreen else InkSoft
                    )
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.status == 2) "已完成" else "标记完成")
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (state.hasAudio) {
                    "提示：点任意一句，录音会从那句开始播放，并自动高亮当前句。"
                } else {
                    "提示：本课暂无录音，点任意一句由系统语音朗读。"
                },
                style = MaterialTheme.typography.labelMedium,
                color = InkFaint
            )
        }
    }
}

@Composable
private fun SceneCard(scene: String, grammar: String, accent: Color) {
    if (scene.isBlank() && grammar.isBlank()) return
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            if (scene.isNotBlank()) {
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(accent.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = scene,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoft,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (grammar.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pill(text = "语法点", container = SoftBg, content = InkSoft)
                    Text(
                        text = grammar,
                        style = MaterialTheme.typography.bodySmall,
                        color = Ink,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogueLine(
    line: Line,
    index: Int,
    active: Boolean,
    showTranslation: Boolean,
    accent: Color,
    onSpeak: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (active) accent.copy(alpha = 0.08f) else CardWhite,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSpeak)
    ) {
        Row(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(
                        color = if (active) accent else SoftBg,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (line.speaker.isNotBlank()) line.speaker.take(1) else "${index + 1}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) Color.White else InkSoft
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = line.speaker.ifBlank { "第 ${index + 1} 句" },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) accent else InkFaint
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = line.en,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Ink,
                    fontWeight = if (active) FontWeight.Medium else FontWeight.Normal
                )
                if (showTranslation && line.zh.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = line.zh,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkFaint
                    )
                }
            }
            Icon(
                Icons.Rounded.VolumeUp,
                contentDescription = "朗读",
                tint = if (active) accent else InkFaint,
                modifier = Modifier
                    .size(18.dp)
                    .padding(top = 6.dp)
            )
        }
    }
}

// ---------------- 单词 ----------------

@Composable
private fun VocabTab(state: LessonUiState, viewModel: LessonViewModel) {
    val lesson = state.lesson ?: return
    if (lesson.vocab.isEmpty()) {
        EmptyHint("本课暂无单词")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(lesson.vocab, key = { it.word }) { vocab ->
            val fav = state.favoriteKeys.contains("word:${viewModel.wordRefId(vocab.word)}")
            VocabCard(
                vocab = vocab,
                favorite = fav,
                onSpeak = { viewModel.speakWord(vocab.word) },
                onToggleFavorite = { viewModel.toggleWordFavorite(vocab) }
            )
        }
    }
}

@Composable
private fun VocabCard(
    vocab: Vocab,
    favorite: Boolean,
    onSpeak: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = vocab.word,
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink
                )
                Spacer(Modifier.width(8.dp))
                if (vocab.phonetic.isNotBlank()) {
                    Text(
                        text = vocab.phonetic,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkFaint
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onSpeak, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Rounded.VolumeUp,
                        contentDescription = "朗读",
                        tint = BrandBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (favorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "收藏单词",
                        tint = if (favorite) BrandAmber else InkFaint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (vocab.pos.isNotBlank()) {
                    Pill(text = vocab.pos, container = BrandBlueLight, content = BrandBlue)
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = vocab.meaning,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink
                )
            }
            if (vocab.example.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = vocab.example,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkFaint
                )
            }
        }
    }
}

// ---------------- 句子 ----------------

@Composable
private fun SentenceTab(state: LessonUiState, viewModel: LessonViewModel) {
    val lesson = state.lesson ?: return
    if (lesson.sentences.isEmpty()) {
        EmptyHint("本课暂无重点句")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(lesson.sentences, key = { it.en }) { sentence ->
            val fav = state.favoriteKeys.contains("sentence:${viewModel.sentenceRefId(sentence.en)}")
            SentenceCard(
                sentence = sentence,
                favorite = fav,
                onSpeak = { viewModel.speakWord(sentence.en) },
                onToggleFavorite = { viewModel.toggleSentenceFavorite(sentence) }
            )
        }
    }
}

@Composable
private fun SentenceCard(
    sentence: Sentence,
    favorite: Boolean,
    onSpeak: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSpeak)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = sentence.en,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Ink,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (favorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "收藏句子",
                        tint = if (favorite) BrandAmber else InkFaint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (sentence.zh.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(sentence.zh, style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }
            if (sentence.tip.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Row {
                    Pill(text = "要点", container = BrandAmberLight, content = BrandAmber)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = sentence.tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = InkFaint)
    }
}

// ---------------- 播放条 ----------------

@Composable
private fun PlayerBar(state: LessonUiState, viewModel: LessonViewModel) {
    val lines = state.lesson?.dialogue.orEmpty()
    if (lines.isEmpty()) return
    val current = lines.getOrNull(state.activeLine)
    val fraction = (state.activeLine + 1).toFloat() / lines.size

    Surface(color = CardWhite, shadowElevation = 10.dp) {
        Column(Modifier.fillMaxWidth()) {
            ThinProgress(fraction = fraction, height = 3, color = BrandBlue)
            Row(
                modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "第 ${state.activeLine + 1}/${lines.size} 句",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkFaint
                    )
                    Text(
                        text = current?.en.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(onClick = viewModel::cycleRate, modifier = Modifier.width(56.dp)) {
                    Text(
                        text = "${state.rate}x",
                        fontSize = 12.sp,
                        color = InkSoft,
                        fontWeight = FontWeight.Medium
                    )
                }
                IconButton(onClick = viewModel::previousLine, modifier = Modifier.size(38.dp)) {
                    Icon(
                        Icons.Rounded.SkipPrevious,
                        contentDescription = "上一句",
                        tint = InkSoft
                    )
                }
                FilledIconButton(
                    onClick = viewModel::togglePlay,
                    modifier = Modifier.size(46.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = BrandBlue)
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "播放",
                        tint = Color.White
                    )
                }
                IconButton(onClick = viewModel::nextLine, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "下一句", tint = InkSoft)
                }
            }
        }
    }
}

// ---------------- 笔记面板 ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteSheet(
    notes: List<Note>,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onUpdate: (Long, String) -> Unit,
    onDelete: (Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var text by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf(0L) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
        ) {
            Text("本课笔记", style = MaterialTheme.typography.titleLarge, color = Ink)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                placeholder = {
                    Text("记下生词、句型、没听懂的地方…", style = MaterialTheme.typography.bodySmall)
                },
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (editingId != 0L) {
                    TextButton(onClick = {
                        editingId = 0L
                        text = ""
                    }) { Text("取消编辑", color = InkSoft) }
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        if (text.isBlank()) return@Button
                        if (editingId != 0L) onUpdate(editingId, text) else onSave(text)
                        editingId = 0L
                        text = ""
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) { Text("保存笔记") }
            }

            if (notes.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = LineColor)
                Spacer(Modifier.height(10.dp))
                notes.forEach { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingId = note.id
                                text = note.content
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onDelete(note.id) }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "删除笔记",
                                tint = InkFaint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
