package com.bookiibookii.bookiibookii.library.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bookiibookii.bookiibookii.R
import com.bookiibookii.bookiibookii.ui.a11y.A11yLabels
import com.bookiibookii.bookiibookii.ui.a11y.a11yHeading
import com.bookiibookii.bookiibookii.ui.a11y.a11yLabel
import com.bookiibookii.bookiibookii.ui.component.showCustomToast
import com.bookiibookii.bookiibookii.ui.component.BookiiBackButton
import com.bookiibookii.bookiibookii.ui.component.ProfilePlaceholder
import com.bookiibookii.bookiibookii.ui.theme.BookiiBookiiTheme
import kotlin.math.roundToInt

private val reviewInputBg = Color(0xFFF4F3F1)

data class ReviewBookInfo(val title: String, val author: String, val genre: String, val coverUrl: String? = null)

@Composable
fun ReviewEditRoute(
    groupId: Int,
    groupName: String,
    dateRange: String,
    partnerName: String,
    onBackClick: () -> Unit,
    viewModel: com.bookiibookii.bookiibookii.library.vm.ReviewEditViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val state by viewModel.uiState.collectAsState()

    androidx.compose.runtime.LaunchedEffect(groupId) { viewModel.load(groupId) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is com.bookiibookii.bookiibookii.library.vm.ReviewEditViewModel.ReviewEditEvent.Success -> {
                    context.showCustomToast("후기가 저장되었습니다.", true)
                    onBackClick()
                }
                is com.bookiibookii.bookiibookii.library.vm.ReviewEditViewModel.ReviewEditEvent.Error -> {
                    context.showCustomToast(event.message, false)
                }
            }
        }
    }

    ReviewEditScreen(
        groupName = groupName,
        dateRange = dateRange,
        partnerName = partnerName,
        books = state.books,
        initialRatings = state.initialRatings,
        initialComments = state.initialComments,
        initialIsPartnerGood = state.initialIsPartnerGood,
        initialPartnerComment = state.initialPartnerComment,
        onBackClick = onBackClick,
        onSubmit = { ratings, bookComments, isPartnerGood, partnerComment ->
            if (groupId == -1) {
                context.showCustomToast("그룹 정보를 찾을 수 없습니다.", false)
                return@ReviewEditScreen
            }
            viewModel.submit(
                groupId = groupId,
                ratings = ratings,
                bookComments = bookComments,
                isPartnerGood = isPartnerGood,
                partnerComment = partnerComment,
            )
        },
    )
}

// 별점 별에 테스트용 식별자(testTagsAsResourceId)를 노출하려고 쓴다
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ReviewEditScreen(
    groupName: String = "",
    dateRange: String = "",
    partnerName: String = "",
    books: List<ReviewBookInfo> = emptyList(),
    initialRatings: List<Double> = emptyList(),
    initialComments: List<String> = emptyList(),
    initialIsPartnerGood: Boolean? = null,
    initialPartnerComment: String = "",
    onBackClick: () -> Unit = {},
    onSubmit: (ratings: List<Double>, bookComments: List<String>, isPartnerGood: Boolean?, partnerComment: String) -> Unit = { _, _, _, _ -> },
) {
    val ratings = remember(books) {
        mutableStateListOf(*Array(books.size) { i -> initialRatings.getOrElse(i) { 0.0 } })
    }
    val bookComments = remember(books) {
        mutableStateListOf(*Array(books.size) { i -> initialComments.getOrElse(i) { "" } })
    }
    var isPartnerGood by remember(initialIsPartnerGood) { mutableStateOf(initialIsPartnerGood) }
    var partnerComment by remember(initialPartnerComment) { mutableStateOf(initialPartnerComment) }

    val baseRatings = remember(books) { List(books.size) { i -> initialRatings.getOrElse(i) { 0.0 } } }
    val baseComments = remember(books) { List(books.size) { i -> initialComments.getOrElse(i) { "" } } }
    val isModified = ratings.toList() != baseRatings ||
        bookComments.toList() != baseComments ||
        isPartnerGood != initialIsPartnerGood ||
        partnerComment != initialPartnerComment

    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BookiiBookiiTheme.colors.uiBg),
        ) {
            Column(modifier = Modifier.fillMaxWidth().background(BookiiBookiiTheme.colors.white)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    BookiiBackButton(onClick = onBackClick)
                    Text(text = "후기 수정", style = BookiiBookiiTheme.typography.medium20, color = BookiiBookiiTheme.colors.grey900, modifier = Modifier.a11yHeading())
                    Spacer(modifier = Modifier.size(40.dp))
                }
                HorizontalDivider(color = BookiiBookiiTheme.colors.grey200, thickness = 1.dp)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BookiiBookiiTheme.colors.white)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(text = groupName, style = BookiiBookiiTheme.typography.medium16, color = BookiiBookiiTheme.colors.grey800)
                    Text(text = dateRange, style = BookiiBookiiTheme.typography.regular14, color = BookiiBookiiTheme.colors.grey500)
                }

                books.forEachIndexed { index, book ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(BookiiBookiiTheme.colors.white)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(122.dp)
                                .height(180.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BookiiBookiiTheme.colors.grey200),
                        ) {
                            if (!book.coverUrl.isNullOrBlank()) {
                                coil.compose.AsyncImage(
                                    model = book.coverUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }

                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = BookiiBookiiTheme.colors.uiMain)) { append(book.title) }
                                withStyle(SpanStyle(color = BookiiBookiiTheme.colors.grey900)) { append("에 대한 평가를 남겨주세요!") }
                            },
                            style = BookiiBookiiTheme.typography.medium16,
                        )

                        val currentRating = ratings[index]
                        // 별 다섯 개를 0.5 단위로 조절하는 요소 하나로 읽게 한다.
                        // 별 하나하나는 스크린리더에는 안 읽히고, 테스트 도구가 누를 수 있게 식별자(resource-id)만 둔다
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.semantics(mergeDescendants = true) {
                                testTagsAsResourceId = true
                                contentDescription = A11yLabels.RATING
                                stateDescription = A11yLabels.RATING_OF.format(formatRatingForA11y(currentRating))
                                progressBarRangeInfo = ProgressBarRangeInfo(currentRating.toFloat(), 0f..5f, steps = 9)
                                setProgress { v ->
                                    ratings[index] = ((v * 2).roundToInt() / 2.0).coerceIn(0.5, 5.0)
                                    true
                                }
                            },
                        ) {
                            for (i in 1..5) {
                                val rating = ratings[index]
                                val isFull = i.toDouble() <= rating
                                val isHalf = (i - 0.5) == rating
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clearAndSetSemantics { testTag = A11yLabels.RATE_STAR_OF.format(i) }
                                        .clickable {
                                        ratings[index] = if (rating == (i - 0.5)) i.toDouble() else i - 0.5
                                    },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isFull) {
                                        Icon(painter = painterResource(R.drawable.ic_star_fill), contentDescription = null, tint = BookiiBookiiTheme.colors.uiMainSub, modifier = Modifier.size(36.dp))
                                    } else if (isHalf) {
                                        Icon(painter = painterResource(R.drawable.ic_star_fill), contentDescription = null, tint = BookiiBookiiTheme.colors.uiMainSubPale, modifier = Modifier.size(36.dp))
                                        Icon(painter = painterResource(R.drawable.ic_star), contentDescription = null, tint = BookiiBookiiTheme.colors.uiMainSub, modifier = Modifier.size(36.dp))
                                    } else {
                                        Icon(painter = painterResource(R.drawable.ic_star), contentDescription = null, tint = BookiiBookiiTheme.colors.grey200, modifier = Modifier.size(36.dp))
                                    }
                                }
                            }
                        }

                        BasicTextField(
                            value = bookComments[index],
                            onValueChange = { bookComments[index] = it },
                            textStyle = BookiiBookiiTheme.typography.regular16.copy(color = BookiiBookiiTheme.colors.grey900),
                            modifier = Modifier
                                .fillMaxWidth()
                                .a11yLabel(A11yLabels.REVIEW_INPUT)
                                .defaultMinSize(minHeight = 160.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(reviewInputBg)
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.TopStart) {
                                    if (bookComments[index].isEmpty()) {
                                        Text("감상평을 자유롭게 남겨주세요.", style = BookiiBookiiTheme.typography.regular16, color = BookiiBookiiTheme.colors.grey400)
                                    }
                                    inner()
                                }
                            },
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BookiiBookiiTheme.colors.white)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProfilePlaceholder(modifier = Modifier.size(20.dp))
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = BookiiBookiiTheme.colors.uiMain)) { append(partnerName) }
                                withStyle(SpanStyle(color = BookiiBookiiTheme.colors.grey900)) { append("님과의 교환독서는 어떠셨나요?") }
                            },
                            style = BookiiBookiiTheme.typography.medium16,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        EvaluationButton(
                            text = "좋았어요",
                            iconRes = R.drawable.ic_hand_thumbs_up,
                            isSelected = isPartnerGood == true,
                            onClick = { isPartnerGood = true },
                            modifier = Modifier.weight(1f),
                        )
                        EvaluationButton(
                            text = "별로였어요",
                            iconRes = R.drawable.ic_hand_thumbs_down,
                            isSelected = isPartnerGood == false,
                            onClick = { isPartnerGood = false },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    BasicTextField(
                        value = partnerComment,
                        onValueChange = { partnerComment = it },
                        textStyle = BookiiBookiiTheme.typography.regular16.copy(color = BookiiBookiiTheme.colors.grey900),
                        modifier = Modifier
                            .fillMaxWidth()
                            .a11yLabel(A11yLabels.PARTNER_REVIEW_INPUT)
                            .defaultMinSize(minHeight = 120.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(reviewInputBg)
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.TopStart) {
                                if (partnerComment.isEmpty()) {
                                    Text("부키메이트에 대한 솔직한 후기를 남겨주세요.", style = BookiiBookiiTheme.typography.regular16, color = BookiiBookiiTheme.colors.grey400)
                                }
                                inner()
                            }
                        },
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .height(72.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(if (isModified) BookiiBookiiTheme.colors.grey900 else BookiiBookiiTheme.colors.grey200)
                .then(
                    if (isModified) Modifier.clickable(role = Role.Button) {
                        onSubmit(ratings.toList(), bookComments.toList(), isPartnerGood, partnerComment)
                    } else Modifier.semantics(mergeDescendants = true) {
                        role = Role.Button
                        disabled()
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "수정",
                style = BookiiBookiiTheme.typography.medium18,
                color = if (isModified) BookiiBookiiTheme.colors.white else BookiiBookiiTheme.colors.grey500,
            )
        }
    }
}

@Composable
private fun EvaluationButton(
    text: String,
    iconRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor     = if (isSelected) BookiiBookiiTheme.colors.uiMainPale else BookiiBookiiTheme.colors.white
    val borderColor = if (isSelected) BookiiBookiiTheme.colors.uiMain else BookiiBookiiTheme.colors.grey200
    val textColor   = if (isSelected) BookiiBookiiTheme.colors.uiMain     else BookiiBookiiTheme.colors.grey500
    val iconTint    = if (isSelected) BookiiBookiiTheme.colors.uiMain     else BookiiBookiiTheme.colors.grey500

    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp),
            )
            Text(text = text, style = BookiiBookiiTheme.typography.regular16, color = textColor)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ReviewEditScreenPreview() {
    BookiiBookiiTheme {
        ReviewEditScreen(
            groupName       = "김영하 도장깨기 하실 분",
            dateRange       = "2025. 12. 18. ~ 2026. 01. 12.",
            partnerName     = "김스카이",
            books           = listOf(
                ReviewBookInfo("프로젝트 헤일메리", "앤디 위어", "SF"),
                ReviewBookInfo("나는 당신을 편애합니다", "김영하", "소설"),
            ),
            initialRatings  = listOf(3.0, 3.5),
            initialComments = listOf("미쳤어요.", ""),
        )
    }
}
