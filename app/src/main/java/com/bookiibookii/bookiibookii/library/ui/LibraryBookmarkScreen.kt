package com.bookiibookii.bookiibookii.library.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import com.bookiibookii.bookiibookii.ui.a11y.A11yLabels
import com.bookiibookii.bookiibookii.ui.a11y.a11yHeading
import com.bookiibookii.bookiibookii.ui.a11y.a11yHidden
import com.bookiibookii.bookiibookii.ui.a11y.a11yHiddenIf
import com.bookiibookii.bookiibookii.ui.a11y.a11yLabel
import com.bookiibookii.bookiibookii.ui.component.BookiiBackButton
import com.bookiibookii.bookiibookii.ui.component.ProfilePlaceholder
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bookiibookii.bookiibookii.R
import com.bookiibookii.bookiibookii.ui.preview.BookiiPreview
import com.bookiibookii.bookiibookii.ui.theme.BookiiBookiiTheme

private enum class BookmarkSortType { RECENT, OLDEST }

@Composable
fun LibraryBookmarkRoute(
    onBackClick: () -> Unit,
    onCardClick: (initialIndex: Int, sortByLatest: Boolean, cards: List<ReadingCard>) -> Unit,
    viewModel: com.bookiibookii.bookiibookii.library.vm.LibraryBookmarkViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        viewModel.fetchBookmarkedCards()
    }

    LibraryBookmarkScreen(
        cards = state.cards,
        isLatest = state.isLatest,
        isLoading = state.isLoading,
        onSortChange = { isLatest -> viewModel.sortByLatest(isLatest) },
        onBackClick = onBackClick,
        onMoveToLibrary = onBackClick,
        onCardClick = { index, isLatest, bookmarkedCards -> onCardClick(index, isLatest, bookmarkedCards) },
    )
}

@Composable
fun LibraryBookmarkScreen(
    cards: List<ReadingCard> = emptyList(),
    isLatest: Boolean = true,
    isLoading: Boolean = false,
    onSortChange: (isLatest: Boolean) -> Unit = {},
    onBackClick: () -> Unit = {},
    onCardClick: (index: Int, isLatest: Boolean, bookmarkedCards: List<ReadingCard>) -> Unit = { _, _, _ -> },
    onMoveToLibrary: () -> Unit = {},
) {
    val sortType = if (isLatest) BookmarkSortType.RECENT else BookmarkSortType.OLDEST
    val bookmarkedCards = cards
    val rows = remember(bookmarkedCards) { bookmarkedCards.chunked(2) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BookiiBookiiTheme.colors.uiBg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BookiiBookiiTheme.colors.white),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BookiiBackButton(onClick = onBackClick)
                Text(text = "북마크", style = BookiiBookiiTheme.typography.medium20, color = BookiiBookiiTheme.colors.grey900, modifier = Modifier.a11yHeading())
                Box(modifier = Modifier.size(40.dp))
            }
            HorizontalDivider(color = BookiiBookiiTheme.colors.grey200, thickness = 1.dp)
        }

        if (!isLoading && bookmarkedCards.isEmpty()) {
            BookmarkEmptyContent(onMoveToLibrary = onMoveToLibrary)
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${bookmarkedCards.size} 개",
                    style = BookiiBookiiTheme.typography.medium16,
                    color = BookiiBookiiTheme.colors.grey900,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "최신순",
                        style = if (sortType == BookmarkSortType.RECENT) BookiiBookiiTheme.typography.semibold14 else BookiiBookiiTheme.typography.regular14,
                        color = if (sortType == BookmarkSortType.RECENT) BookiiBookiiTheme.colors.grey800 else BookiiBookiiTheme.colors.grey500,
                        modifier = Modifier.selectable(
                            selected = sortType == BookmarkSortType.RECENT,
                            role = Role.RadioButton,
                            onClick = { onSortChange(true) },
                        ),
                    )
                    Text(text = " | ", style = BookiiBookiiTheme.typography.regular14, color = BookiiBookiiTheme.colors.grey300, modifier = Modifier.a11yHidden())
                    Text(
                        text = "과거순",
                        style = if (sortType == BookmarkSortType.OLDEST) BookiiBookiiTheme.typography.semibold14 else BookiiBookiiTheme.typography.regular14,
                        color = if (sortType == BookmarkSortType.OLDEST) BookiiBookiiTheme.colors.grey800 else BookiiBookiiTheme.colors.grey500,
                        modifier = Modifier.selectable(
                            selected = sortType == BookmarkSortType.OLDEST,
                            role = Role.RadioButton,
                            onClick = { onSortChange(false) },
                        ),
                    )
                }
            }

            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // cardId가 겹쳐도 크래시하지 않도록 key에 index를 섞는다
                itemsIndexed(rows, key = { index, row -> "card-$index-${row.first().cardId}" }) { rowIndex, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        row.forEachIndexed { colIndex, card ->
                            BookmarkCardItem(
                                card = card,
                                onClick = { onCardClick(rowIndex * 2 + colIndex, isLatest, bookmarkedCards) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (row.size == 1) Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun BookmarkEmptyContent(
    onMoveToLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp)
            .clip(BookiiBookiiTheme.shape.round24)
            .background(BookiiBookiiTheme.colors.white)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            text = "아직 저장된 독서카드가 없어요.\n공감되는 독서카드를 저장해보세요.",
            style = BookiiBookiiTheme.typography.medium16,
            color = BookiiBookiiTheme.colors.grey900,
            textAlign = TextAlign.Center,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(BookiiBookiiTheme.shape.round16)
                .background(BookiiBookiiTheme.colors.uiMain)
                .clickable(role = Role.Button) { onMoveToLibrary() },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "서재로 이동하기",
                style = BookiiBookiiTheme.typography.regular15,
                color = BookiiBookiiTheme.colors.white,
            )
        }
    }
}

@Composable
private fun BookmarkCardItem(
    card: ReadingCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .height(275.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(BookiiBookiiTheme.colors.white)
            .clickable(role = Role.Button) { onClick() }
            .a11yLabel(A11yLabels.READING_CARD_OF.format(card.username)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(147.dp)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProfilePlaceholder(
                        imageUrl = card.creatorProfileImageUrl,
                        modifier = Modifier.size(24.dp),
                        onClick = null,
                    )
                    Text(text = card.username, style = BookiiBookiiTheme.typography.medium14, color = BookiiBookiiTheme.colors.grey800)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BookiiBookiiTheme.colors.uiMainPale)
                        .border(0.5.dp, BookiiBookiiTheme.colors.uiMain, CircleShape)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_bookmark_fill),
                        contentDescription = null,
                        tint = BookiiBookiiTheme.colors.uiMain,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = card.content,
                style = BookiiBookiiTheme.typography.regular14,
                color = BookiiBookiiTheme.colors.grey800,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                    card.reactionCounts.filter { it.value > 0 }.keys.forEach { apiKey ->
                        com.bookiibookii.bookiibookii.library.ui.reactionIconByApiKey[apiKey]?.let { iconRes ->
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = reactionLabelByApiKey[apiKey],
                                tint = Color.Unspecified,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
                Text(
                    text = if (card.page.isNotBlank() && card.page != "0") "p.${card.page}" else "",
                    style = BookiiBookiiTheme.typography.regular14,
                    color = BookiiBookiiTheme.colors.grey400,
                )
            }
        }

        when (card.type) {
            ReadingCardType.PHOTO -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(BookiiBookiiTheme.colors.grey200),
            ) {
                if (!card.imageUrl.isNullOrBlank()) {
                    coil.compose.AsyncImage(
                        model              = readingCardImageRequest(LocalContext.current, card.imageUrl, card.s3Key),
                        contentDescription = null,
                        contentScale       = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier           = Modifier.matchParentSize(),
                    )
                }
            }
            ReadingCardType.QUOTE -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFFF4E18), Color(0xFFFF7618), Color(0xFFFFC9A4)),
                            start = Offset(0f, Float.POSITIVE_INFINITY),
                            end = Offset(Float.POSITIVE_INFINITY, 0f),
                        )
                    )
                    .padding(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_quote),
                        contentDescription = null,
                        tint = BookiiBookiiTheme.colors.white,
                        modifier = Modifier.size(16.dp),
                    )
                    val displayText = card.quotation.ifBlank { card.content }
                    if (displayText.isNotBlank()) {
                        Text(
                            text = displayText,
                            style = BookiiBookiiTheme.typography.regular12,
                            color = BookiiBookiiTheme.colors.white,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            // 인용구가 비어 본문을 다시 보여 줄 때는 두 번 읽지 않게 숨긴다
                            modifier = Modifier.a11yHiddenIf(card.quotation.isBlank()),
                        )
                    }
                }
            }
        }
    }
}

// 목록 key가 cardId라 미리보기 카드도 서로 다른 id가 필요하다 (같으면 크래시)
private val previewBookmarkCards = listOf(
    ReadingCard(
        cardId = 1L,
        username = "북이",
        content = "새는 알에서 나오려고 투쟁한다. 알은 세계다.",
        page = "123",
        type = ReadingCardType.QUOTE,
        bookTitle = "데미안",
        reactionCounts = mapOf("LIKE" to 3, "FUN" to 1),
    ),
    ReadingCard(
        cardId = 2L,
        username = "부키",
        content = "이 장면이 특히 인상 깊었어요.",
        page = "45",
        type = ReadingCardType.PHOTO,
        bookTitle = "데미안",
    ),
    ReadingCard(
        cardId = 3L,
        username = "초록",
        content = "오래 남는 문장이었다.",
        page = "0",
        type = ReadingCardType.QUOTE,
        bookTitle = "어린 왕자",
    ),
)

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun LibraryBookmarkScreenPreview() {
    BookiiPreview {
        LibraryBookmarkScreen(cards = previewBookmarkCards)
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun LibraryBookmarkScreenEmptyPreview() {
    BookiiPreview {
        LibraryBookmarkScreen(cards = emptyList())
    }
}
