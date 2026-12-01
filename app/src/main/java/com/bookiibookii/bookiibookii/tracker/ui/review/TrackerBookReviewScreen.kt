package com.bookiibookii.bookiibookii.tracker.ui.review

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bookiibookii.bookiibookii.R
import com.bookiibookii.bookiibookii.tracker.vm.TrackerBookReviewViewModel
import com.bookiibookii.bookiibookii.ui.a11y.A11yLabels
import com.bookiibookii.bookiibookii.ui.a11y.a11yHeading
import com.bookiibookii.bookiibookii.ui.a11y.a11yLabel
import com.bookiibookii.bookiibookii.ui.component.BookCover
import com.bookiibookii.bookiibookii.ui.component.BookiiBackButton
import com.bookiibookii.bookiibookii.ui.component.FooterButton
import com.bookiibookii.bookiibookii.ui.preview.BookiiPreview
import com.bookiibookii.bookiibookii.ui.theme.BookiiBookiiTheme
import kotlin.math.roundToInt

private enum class StarState { Empty, SubPale, Sub }

// 별 인덱스(0~4)의 현재 시각 상태를 0~10 점수로부터 계산.
private fun starStateFor(score: Int, index: Int): StarState {
    val halfPos = (index + 1) * 2 - 1
    val fullPos = (index + 1) * 2
    return when {
        fullPos <= score -> StarState.Sub
        halfPos == score -> StarState.SubPale
        else -> StarState.Empty
    }
}

// 클릭 시 새 점수 계산.
// Empty   -> SubPale (앞 별 자동 Sub 채움)
// SubPale -> Sub
// Sub     -> SubPale (뒤 별 비워짐)
// 0~10 점수 → 읽을 별점 문자열("3", "3.5")
private fun ratingText(score: Int): String =
    if (score % 2 == 0) "${score / 2}" else "${score / 2}.5"

private fun nextScoreAfterClick(score: Int, index: Int): Int {
    val halfPos = (index + 1) * 2 - 1
    val fullPos = (index + 1) * 2
    return when {
        score < halfPos -> halfPos
        score == halfPos -> fullPos
        else -> halfPos
    }
}

@Composable
fun TrackerBookReviewRoute(
    groupId: Long,
    onBackClick: () -> Unit,
    isEdit: Boolean = false,
    viewModel: TrackerBookReviewViewModel = viewModel(
        factory = TrackerBookReviewViewModel.factory(
            groupId = groupId,
            isEdit = isEdit,
        )
    ),
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()

    TrackerBookReviewScreen(
        bookTitle = uiState.bookTitle,
        bookImageUrl = uiState.bookImageUrl,
        initialStar = uiState.initialStar,
        initialComment = uiState.initialComment,
        submitting = uiState.submitting,
        onBackClick = onBackClick,
        onSubmit = { star, comment ->
            viewModel.submitReview(star, comment, onSuccess = onBackClick)
        },
    )
}

@Composable
fun TrackerBookReviewScreen(
    bookTitle: String,
    bookImageUrl: String?,
    onBackClick: () -> Unit,
    onSubmit: (star: Double, comment: String?) -> Unit,
    initialStar: Double = 0.0,
    initialComment: String = "",
    submitting: Boolean = false,
) {
    // rating: 0~10 (별 5개 × 2단계 — half=1, full=2)
    // 수정 모드 프리필: 별점(0~5)·내용이 비동기로 도착하면 key 변경으로 초기값 반영
    var rating by remember(initialStar) { mutableStateOf((initialStar * 2).roundToInt()) }
    var commentInput by remember(initialComment) { mutableStateOf(initialComment) }

    Scaffold(
        topBar = { TrackerBookReviewHeader(onBackClick = onBackClick) },
        bottomBar = {
            TrackerBookReviewFooter(
                enabled = rating > 0 && !submitting,
                onSubmit = {
                    val star = rating / 2.0
                    val comment = commentInput.takeIf { it.isNotBlank() }
                    onSubmit(star, comment)
                },
            )
        },
        containerColor = BookiiBookiiTheme.colors.uiBg,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
        ) {
            TrackerBookReviewCard(
                bookTitle = bookTitle,
                bookImageUrl = bookImageUrl,
                rating = rating,
                onRatingChange = { rating = it },
                comment = commentInput,
                onCommentChange = { commentInput = it.take(500) },
            )
        }
    }
}

// 별점 별에 테스트용 식별자(testTagsAsResourceId)를 노출하려고 쓴다
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun TrackerBookReviewCard(
    bookTitle: String,
    bookImageUrl: String?,
    rating: Int,
    onRatingChange: (Int) -> Unit,
    comment: String,
    onCommentChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = BookiiBookiiTheme.colors.white,
                shape = BookiiBookiiTheme.shape.round20,
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BookCover(
            modifier = Modifier.size(width = 122.dp, height = 180.dp),
            imageUrl = bookImageUrl,
        )
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = BookiiBookiiTheme.colors.uiMain)) {
                    append(bookTitle)
                }
                withStyle(SpanStyle(color = BookiiBookiiTheme.colors.grey900)) {
                    append("에 대한 평가를 남겨주세요!")
                }
            },
            style = BookiiBookiiTheme.typography.medium16,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                // 별 5개를 0.5 단위 값 조절 요소 하나로 읽고 조절한다.
                // 별 하나하나는 스크린리더에는 안 읽히고, 테스트 도구가 누를 수 있게 식별자(resource-id)만 둔다
                .semantics(mergeDescendants = true) {
                    testTagsAsResourceId = true
                    contentDescription = A11yLabels.RATING
                    stateDescription = A11yLabels.RATING_OF.format(ratingText(rating))
                    progressBarRangeInfo = ProgressBarRangeInfo(rating / 2f, 0f..5f, steps = 9)
                    setProgress { value ->
                        onRatingChange((value * 2).roundToInt().coerceIn(0, 10))
                        true
                    }
                },
            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(5) { i ->
                StarItem(
                    position = i + 1,
                    state = starStateFor(rating, i),
                    onClick = { onRatingChange(nextScoreAfterClick(rating, i)) },
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    color = BookiiBookiiTheme.colors.grey100,
                    shape = BookiiBookiiTheme.shape.round20,
                )
                .padding(20.dp),
            contentAlignment = Alignment.TopStart,
        ) {
            if (comment.isEmpty()) {
                Text(
                    text = "감상평을 자유롭게 남겨주세요.",
                    style = BookiiBookiiTheme.typography.medium16,
                    color = BookiiBookiiTheme.colors.grey500,
                )
            }
            BasicTextField(
                value = comment,
                onValueChange = onCommentChange,
                modifier = Modifier
                    .fillMaxSize()
                    .a11yLabel(A11yLabels.REVIEW_INPUT),
                textStyle = BookiiBookiiTheme.typography.medium16.copy(
                    color = BookiiBookiiTheme.colors.grey900,
                ),
                cursorBrush = SolidColor(BookiiBookiiTheme.colors.uiMain),
            )
        }
    }
}

@Composable
private fun StarItem(
    position: Int,
    state: StarState,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clearAndSetSemantics { testTag = A11yLabels.RATE_STAR_OF.format(position) }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            StarState.Empty -> {
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = null,
                    tint = BookiiBookiiTheme.colors.grey300,
                    modifier = Modifier.size(40.dp),
                )
            }
            StarState.SubPale -> {
                Icon(
                    painter = painterResource(R.drawable.ic_star_fill),
                    contentDescription = null,
                    tint = BookiiBookiiTheme.colors.uiMainSubPale,
                    modifier = Modifier.size(40.dp),
                )
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = null,
                    tint = BookiiBookiiTheme.colors.uiMainSub,
                    modifier = Modifier.size(40.dp),
                )
            }
            StarState.Sub -> {
                Icon(
                    painter = painterResource(R.drawable.ic_star_fill),
                    contentDescription = null,
                    tint = BookiiBookiiTheme.colors.uiMainSub,
                    modifier = Modifier.size(40.dp),
                )
            }
        }
    }
}

@Composable
private fun TrackerBookReviewHeader(
    onBackClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .background(BookiiBookiiTheme.colors.white)
                .padding(horizontal = 16.dp),
        ) {
            BookiiBackButton(
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            Text(
                text = "책 리뷰",
                style = BookiiBookiiTheme.typography.medium20,
                color = BookiiBookiiTheme.colors.grey900,
                modifier = Modifier
                    .align(Alignment.Center)
                    .a11yHeading(),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BookiiBookiiTheme.colors.grey200),
        )
    }
}

@Composable
private fun TrackerBookReviewFooter(
    enabled: Boolean,
    onSubmit: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        FooterButton(
            text = "등록하기",
            onClick = onSubmit,
            enabled = enabled,
        )
    }
}

@Preview(widthDp = 412, heightDp = 900, showBackground = true)
@Composable
private fun TrackerBookReviewScreenPreview() {
    BookiiPreview {
        TrackerBookReviewScreen(
            bookTitle = "살인자의 기억법",
            bookImageUrl = null,
            onBackClick = {},
            onSubmit = { _, _ -> },
        )
    }
}
