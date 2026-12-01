package com.bookiibookii.bookiibookii.mypage.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bookiibookii.bookiibookii.R
import com.bookiibookii.bookiibookii.common.GroupTagMapper
import com.bookiibookii.bookiibookii.data.model.mypage.CompletedBook
import com.bookiibookii.bookiibookii.ui.a11y.A11yLabels
import com.bookiibookii.bookiibookii.ui.preview.BookiiPreview
import com.bookiibookii.bookiibookii.common.stripBookSubtitle
import com.bookiibookii.bookiibookii.ui.theme.BookiiBookiiTheme
import kotlin.math.roundToInt

@Composable
internal fun BookGridView(
    books: List<CompletedBook>,
    representativeTitles: Set<String>,
    // null 이면 책을 눌러도 아무 일이 없으니 클릭 자체를 두지 않는다(남의 책장)
    onBookClick: ((CompletedBook) -> Unit)? = null,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        books.chunked(3).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEach { book ->
                    BookGridItem(book = book, isRepresentative = book.title in representativeTitles, modifier = Modifier.weight(1f), onClick = onBookClick?.let { click -> { click(book) } })
                }
                repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun BookGridItem(
    book: CompletedBook,
    isRepresentative: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier = if (onClick != null) {
            modifier.clickable(role = Role.Button) { onClick() }
        } else {
            // 누를 수 없을 때도 표지 · 제목 · 별점을 한 덩어리로 읽는다
            modifier.semantics(mergeDescendants = true) { }
        },
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(119f / 170f)) {
            if (book.image != null) {
                AsyncImage(model = book.image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize().clip(RoundedCornerShape(10.dp)))
            } else {
                Box(modifier = Modifier.matchParentSize().clip(RoundedCornerShape(10.dp)).background(BookiiBookiiTheme.colors.grey200))
            }
            if (isRepresentative) {
                Box(
                    modifier = Modifier.padding(6.dp).clip(RoundedCornerShape(8.dp)).background(BookiiBookiiTheme.colors.uiMainPale).padding(horizontal = 8.dp, vertical = 4.dp).align(Alignment.TopStart),
                ) {
                    Text(text = "대표", style = BookiiBookiiTheme.typography.medium11, color = BookiiBookiiTheme.colors.uiMain)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (book.completedAt != null) {
            Text(text = book.completedAt, style = BookiiBookiiTheme.typography.regular12, color = BookiiBookiiTheme.colors.grey700)
        }
        Text(text = book.title.stripBookSubtitle(), style = BookiiBookiiTheme.typography.semibold14, color = BookiiBookiiTheme.colors.grey900, maxLines = 1, overflow = TextOverflow.Ellipsis)
        val gridCategory = book.category?.let { GroupTagMapper.toKoreanTag(it).removePrefix("#") }
        Text(
            text = if (book.author != null && gridCategory != null) "${book.author} ($gridCategory)"
                   else book.author ?: gridCategory ?: "",
            style = BookiiBookiiTheme.typography.regular14,
            color = BookiiBookiiTheme.colors.grey700,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        BookshelfStarRatingRow(rating = book.rating)
    }
}

@Composable
internal fun BookListView(
    books: List<CompletedBook>,
    representativeTitles: Set<String>,
    onBookClick: (CompletedBook) -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        books.forEach { book ->
            BookListItem(book = book, isRepresentative = book.title in representativeTitles, onClick = { onBookClick(book) })
        }
    }
}

@Composable
private fun BookListItem(
    book: CompletedBook,
    isRepresentative: Boolean,
    onClick: () -> Unit = {},
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = BookiiBookiiTheme.colors.white,
        border = BorderStroke(1.dp, BookiiBookiiTheme.colors.grey100),
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) { onClick() },
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    if (isRepresentative) {
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(BookiiBookiiTheme.colors.uiMainPale).padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(text = "대표", style = BookiiBookiiTheme.typography.regular11, color = BookiiBookiiTheme.colors.uiMain)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(text = book.title.stripBookSubtitle(), style = BookiiBookiiTheme.typography.semibold14, color = BookiiBookiiTheme.colors.grey900, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                BookshelfStarRatingRow(rating = book.rating)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                val listCategory = book.category?.let { GroupTagMapper.toKoreanTag(it).removePrefix("#") }
                Text(
                    text = if (book.author != null && listCategory != null) "${book.author} ($listCategory)"
                           else book.author ?: listCategory ?: "",
                    style = BookiiBookiiTheme.typography.regular14,
                    color = BookiiBookiiTheme.colors.grey700,
                )
                if (book.completedAt != null) {
                    Text(text = book.completedAt, style = BookiiBookiiTheme.typography.regular12, color = BookiiBookiiTheme.colors.grey500)
                }
            }
        }
    }
}

@Composable
internal fun BookshelfStarRatingRow(rating: Double) {
    Row(modifier = Modifier.semantics { contentDescription = A11yLabels.RATING_OF.format(ratingText(rating)) }) {
        for (i in 1..5) {
            BookshelfStarIcon(starValue = (rating - (i - 1)).coerceIn(0.0, 1.0))
        }
    }
}

/** 별점 읽기용 숫자. 4.0 → "4", 3.5 → "3.5" */
internal fun ratingText(rating: Double): String {
    val rounded = (rating * 10).roundToInt() / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}

@Composable
private fun BookshelfStarIcon(starValue: Double) {
    val colors = BookiiBookiiTheme.colors
    when {
        starValue >= 0.75 -> Icon(painter = painterResource(R.drawable.ic_star_fill), contentDescription = null, tint = colors.uiMainSub, modifier = Modifier.size(16.dp))
        starValue >= 0.25 -> Box(modifier = Modifier.size(16.dp)) {
            Icon(painter = painterResource(R.drawable.ic_star_fill), contentDescription = null, tint = colors.uiMainSubPale, modifier = Modifier.size(16.dp))
            Icon(painter = painterResource(R.drawable.ic_star), contentDescription = null, tint = colors.uiMainSub, modifier = Modifier.size(16.dp))
        }
        else -> Icon(painter = painterResource(R.drawable.ic_star), contentDescription = null, tint = colors.grey300, modifier = Modifier.size(16.dp))
    }
}

private val previewBooks = listOf(
    CompletedBook(memberBookId = 1, groupId = 1, title = "데미안", author = "헤르만 헤세", image = null, category = "(소설)", rating = 4.5, completedAt = "2026-05-01"),
    CompletedBook(memberBookId = 2, groupId = 2, title = "1984", author = "조지 오웰", image = null, category = "(소설)", rating = 5.0, completedAt = "2026-04-20"),
    CompletedBook(memberBookId = 3, groupId = 3, title = "사피엔스", author = "유발 하라리", image = null, category = "(인문)", rating = 4.0, completedAt = "2026-04-10"),
)

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun BookGridViewPreview() {
    BookiiPreview {
        BookGridView(books = previewBooks, representativeTitles = setOf("데미안"))
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun BookListViewPreview() {
    BookiiPreview {
        BookListView(books = previewBooks, representativeTitles = setOf("데미안"))
    }
}
