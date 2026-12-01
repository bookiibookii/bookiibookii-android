package com.bookiibookii.bookiibookii.tracker.ui.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import com.bookiibookii.bookiibookii.common.stripBookSubtitle
import com.bookiibookii.bookiibookii.tracker.model.TrackerProfileItem
import com.bookiibookii.bookiibookii.ui.a11y.A11yLabels

private val D_DAY_NUMBER_REGEX = Regex("""^D-(\d+)$""")

// "D-5" → "5일 남음", "D-0" · "D-Day" → "오늘 마감". 그 밖의 문구("진행 중" 등)는 그대로 읽는다.
internal fun dDayA11yLabel(text: String): String {
    val trimmed = text.trim()
    if (trimmed.equals("D-Day", ignoreCase = true)) return A11yLabels.D_DAY_TODAY
    val days = D_DAY_NUMBER_REGEX.find(trimmed)?.groupValues?.get(1)?.toIntOrNull() ?: return text
    return if (days == 0) A11yLabels.D_DAY_TODAY else A11yLabels.D_DAY_OF.format(days)
}

// D-day 글자에 붙인다. 묶인 부모 안에서도 다른 글자와 함께 읽히도록 이름 대신 읽을 글자를 바꾼다.
internal fun Modifier.dDayA11y(text: String): Modifier =
    clearAndSetSemantics { this.text = AnnotatedString(dDayA11yLabel(text)) }

// 프로필 칸(읽는 사람 · 책 · 진행률)을 한 번에 읽을 라벨. 진행률을 숨기는 단계면 사람과 책만 읽는다.
internal fun TrackerProfileItem.readingProgressA11yLabel(showProgress: Boolean): String {
    val reader = if (isMe) A11yLabels.ME else A11yLabels.PERSON_OF.format(nickname)
    val title = bookTitle.stripBookSubtitle()
    if (!showProgress) return A11yLabels.READING_BOOK_OF.format(reader, title)
    val progress = progressLabelOverride ?: "$progressPercent%"
    return A11yLabels.READING_PROGRESS_OF.format(reader, title, progress)
}

// 프로필 칸을 한 노드로 묶고 READING_PROGRESS_OF(진행률을 숨기는 단계면 READING_BOOK_OF)로 읽는다.
internal fun Modifier.readingProgressA11y(profile: TrackerProfileItem, showProgress: Boolean): Modifier {
    val label = profile.readingProgressA11yLabel(showProgress)
    return clearAndSetSemantics { contentDescription = label }
}
