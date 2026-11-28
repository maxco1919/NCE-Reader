package com.xiaobu.nce.ui.practice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiaobu.nce.nceApp
import com.xiaobu.nce.ui.AppVmFactory
import com.xiaobu.nce.ui.components.NceTopBar
import com.xiaobu.nce.ui.components.Pill
import com.xiaobu.nce.ui.components.ThinProgress
import com.xiaobu.nce.ui.theme.BrandBlue
import com.xiaobu.nce.ui.theme.BrandBlueLight
import com.xiaobu.nce.ui.theme.BrandGreen
import com.xiaobu.nce.ui.theme.BrandGreenLight
import com.xiaobu.nce.ui.theme.CardWhite
import com.xiaobu.nce.ui.theme.ErrorRed
import com.xiaobu.nce.ui.theme.ErrorRedLight
import com.xiaobu.nce.ui.theme.Ink
import com.xiaobu.nce.ui.theme.InkFaint
import com.xiaobu.nce.ui.theme.InkSoft
import com.xiaobu.nce.ui.theme.LineColor
import com.xiaobu.nce.ui.theme.PageBg
import com.xiaobu.nce.ui.theme.SoftBg

@Composable
fun PracticeScreen(lessonId: String, onBack: () -> Unit) {
    val app = LocalContext.current.nceApp
    val viewModel: PracticeViewModel = viewModel(
        key = "practice-$lessonId",
        factory = AppVmFactory { PracticeViewModel(app, lessonId) }
    )
    val state by viewModel.ui.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
    ) {
        NceTopBar(
            title = "本课练习",
            subtitle = if (state.lessonTitle.isBlank()) null else state.lessonTitle,
            onBack = onBack
        )

        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BrandBlue)
            }

            state.quizzes.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("本课还没有可练习的内容", color = InkFaint)
            }

            state.finished -> ResultView(state = state, onRetry = viewModel::restart, onBack = onBack)

            else -> QuizView(state = state, viewModel = viewModel)
        }
    }
}

@Composable
private fun QuizView(state: PracticeUiState, viewModel: PracticeViewModel) {
    val quiz = state.current ?: return
    val isChoice = quiz is Quiz.Choice

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pill(
                text = if (isChoice) "单词选择" else "连词成句",
                container = BrandBlueLight,
                content = BrandBlue
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${state.index + 1} / ${state.total}",
                style = MaterialTheme.typography.labelLarge,
                color = InkSoft
            )
        }
        Spacer(Modifier.height(10.dp))
        ThinProgress(
            fraction = (state.index + 1).toFloat() / state.total,
            height = 5
        )
        Spacer(Modifier.height(22.dp))

        when (quiz) {
            is Quiz.Choice -> ChoiceBody(
                quiz = quiz,
                chosen = state.chosen,
                checked = state.checked,
                onChoose = viewModel::choose
            )
            is Quiz.Build -> BuildBody(quiz = quiz, picked = state.picked, checked = state.checked, viewModel = viewModel)
        }

        Spacer(Modifier.height(24.dp))

        if (state.checked) {
            FeedbackBanner(correct = state.correct, answerText = answerOf(quiz))
            Spacer(Modifier.height(12.dp))
        }

        Button(
            onClick = {
                when {
                    !state.checked && quiz is Quiz.Build -> viewModel.checkBuild()
                    state.checked -> viewModel.next()
                    else -> Unit
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = if (quiz is Quiz.Build) state.checked || state.picked.isNotEmpty() else state.checked,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandBlue,
                disabledContainerColor = SoftBg,
                disabledContentColor = InkFaint
            )
        ) {
            Text(
                text = when {
                    !state.checked && quiz is Quiz.Build -> "检查答案"
                    state.checked && state.index + 1 >= state.total -> "查看结果"
                    state.checked -> "下一题"
                    else -> "请选择答案"
                },
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ChoiceBody(
    quiz: Quiz.Choice,
    chosen: Int,
    checked: Boolean,
    onChoose: (Int) -> Unit
) {
    Text(
        text = quiz.prompt,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        color = Ink
    )
    if (quiz.hint.isNotBlank()) {
        Spacer(Modifier.height(4.dp))
        Text(quiz.hint, style = MaterialTheme.typography.bodySmall, color = InkFaint)
    }
    Spacer(Modifier.height(6.dp))
    Text("选出正确的中文意思", style = MaterialTheme.typography.bodySmall, color = InkSoft)
    Spacer(Modifier.height(18.dp))

    quiz.options.forEachIndexed { index, option ->
        val isAnswer = index == quiz.answerIndex
        val isPicked = index == chosen
        val container = when {
            checked && isAnswer -> BrandGreenLight
            checked && isPicked && !isAnswer -> ErrorRedLight
            else -> CardWhite
        }
        val border = when {
            checked && isAnswer -> BrandGreen
            checked && isPicked && !isAnswer -> ErrorRed
            else -> LineColor
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = container,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .border(1.dp, border, RoundedCornerShape(14.dp))
                .clickable(enabled = !checked) { onChoose(index) }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(
                            color = when {
                                checked && isAnswer -> BrandGreen
                                checked && isPicked -> ErrorRed
                                else -> SoftBg
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ('A' + index).toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (checked && (isAnswer || isPicked)) Color.White else InkSoft
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Ink,
                    modifier = Modifier.weight(1f)
                )
                if (checked && isAnswer) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                } else if (checked && isPicked) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuildBody(
    quiz: Quiz.Build,
    picked: List<Int>,
    checked: Boolean,
    viewModel: PracticeViewModel
) {
    Text("连词成句", style = MaterialTheme.typography.headlineSmall, color = Ink)
    Spacer(Modifier.height(6.dp))
    Text(quiz.translation, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
    Spacer(Modifier.height(18.dp))

    // 已选区域
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (checked) {
                    if (quiz.answerWords == picked.map { quiz.tokens[it] }) BrandGreenLight else ErrorRedLight
                } else CardWhite,
                shape = RoundedCornerShape(14.dp)
            )
            .border(1.dp, LineColor, RoundedCornerShape(14.dp))
            .padding(12.dp)
            .height(72.dp)
    ) {
        if (picked.isEmpty()) {
            Text(
                text = "点下面的单词，按顺序排好",
                style = MaterialTheme.typography.bodySmall,
                color = InkFaint
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                picked.forEachIndexed { order, position ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BrandBlueLight,
                        modifier = Modifier.clickable(enabled = !checked) { viewModel.removePicked(order) }
                    ) {
                        Text(
                            text = quiz.tokens[position],
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrandBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(18.dp))
    Text("可选单词", style = MaterialTheme.typography.labelMedium, color = InkFaint)
    Spacer(Modifier.height(8.dp))

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        quiz.tokens.forEachIndexed { position, token ->
            val used = picked.contains(position)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (used) SoftBg else CardWhite,
                modifier = Modifier
                    .border(1.dp, LineColor, RoundedCornerShape(10.dp))
                    .clickable(enabled = !used && !checked) { viewModel.pickToken(position) }
            ) {
                Text(
                    text = token,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (used) InkFaint else Ink,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun FeedbackBanner(correct: Boolean, answerText: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (correct) BrandGreenLight else ErrorRedLight,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (correct) Icons.Rounded.Check else Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = if (correct) BrandGreen else ErrorRed,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = if (correct) "答对了" else "再想想",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (correct) BrandGreen else ErrorRed
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (correct) answerText else "正确答案：$answerText",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft
                )
            }
        }
    }
}

@Composable
private fun ResultView(state: PracticeUiState, onRetry: () -> Unit, onBack: () -> Unit) {
    val rate = if (state.total == 0) 0 else state.score * 100 / state.total

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .size(140.dp)
                .background(BrandBlueLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${state.score}/${state.total}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BrandBlue,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "正确率 $rate%",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrandBlue
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = when {
                rate >= 90 -> "很棒，这课基本掌握了"
                rate >= 70 -> "不错，把错题再过一遍"
                else -> "别急，回课文多听两遍"
            },
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
            textAlign = TextAlign.Center
        )

        if (state.wrong.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "需要复习（${state.wrong.size}）",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    Spacer(Modifier.height(8.dp))
                    state.wrong.forEach { item ->
                        Text(
                            text = "· $item",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) { Text("返回课文") }
            Button(
                onClick = onRetry,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) { Text("再练一次") }
        }
        Spacer(Modifier.height(30.dp))
    }
}

private fun answerOf(quiz: Quiz): String = when (quiz) {
    is Quiz.Choice -> quiz.options.getOrNull(quiz.answerIndex).orEmpty()
    is Quiz.Build -> quiz.answer
}
