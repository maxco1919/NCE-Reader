package com.xiaobu.nce.ui.theme

import androidx.compose.ui.graphics.Color

/** 把 "#3A6DF0" 这类色值转成 Compose Color，解析失败时用兜底色 */
fun String.toAccentColor(fallback: Color = BrandBlue): Color =
    runCatching { Color(android.graphics.Color.parseColor(this)) }.getOrDefault(fallback)
