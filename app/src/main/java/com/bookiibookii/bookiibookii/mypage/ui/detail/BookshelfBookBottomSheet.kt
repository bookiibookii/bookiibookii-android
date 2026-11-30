package com.bookiibookii.bookiibookii.mypage.ui.detail

import com.bookiibookii.bookiibookii.common.stripBookSubtitle
import com.bookiibookii.bookiibookii.ui.a11y.A11yLabels
import com.bookiibookii.bookiibookii.ui.a11y.a11yActions
import com.bookiibookii.bookiibookii.ui.a11y.a11yHeading
import com.bookiibookii.bookiibookii.ui.a11y.a11yHidden
import com.bookiibookii.bookiibookii.ui.theme.BookiiBookiiTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bookiibookii.bookiibookii.ui.preview.BookiiPreview

@Composable
fun BookshelfBookBottomSheet(
    title: String = "괴테는 모든 것을 말했다",
    author: String = "스즈키 유이",
    genre: String = "소설",
    memberBookId: Long = 0L,
    representativeUserBookId: Long? = null,
    onDismiss: () -> Unit = {},
    onReviewClick: () -> Unit = {},
    onAddRepresentativeClick: (Long) -> Unit = {},
    onRemoveRepresentativeClick: (Long) -> Unit = {},
    onLibraryClick: () -> Unit = {},
    onAladinClick: () -> Unit = {},
) {
    val isRepresentative = representativeUserBookId != null
    val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x73000000))
                .a11yHidden()
                .clickable { onDismiss() },
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(BookiiBookiiTheme.colors.white, sheetShape)
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(4.dp)
                            .background(BookiiBookiiTheme.colors.grey200, RoundedCornerShape(300.dp)),
                    )
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    // 닫기 버튼이 없는 시트라, 포커스가 먼저 닿는 제목 묶음에 닫기 동작을 단다
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics(mergeDescendants = true) { }
                            .a11yActions(A11yLabels.CLOSE to onDismiss),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = title.stripBookSubtitle(),
                            style = BookiiBookiiTheme.typography.semibold20,
                            color = BookiiBookiiTheme.colors.grey900,
                            modifier = Modifier.a11yHeading(),
                        )
                        Text(
                            text = "$author ($genre)",
                            style = BookiiBookiiTheme.typography.regular16,
                            color = BookiiBookiiTheme.colors.grey700,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BookiiBookiiTheme.colors.grey200)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                BottomSheetMenuItem(
                    label = "교환독서 리뷰 확인",
                    color = BookiiBookiiTheme.colors.grey800,
                    onClick = onReviewClick,
                )
                BottomSheetMenuItem(
                    label = if (isRepresentative) "대표 도서 등록 해제" else "대표 도서 등록",
                    color = if (isRepresentative) BookiiBookiiTheme.colors.uiPointRed else BookiiBookiiTheme.colors.grey800,
                    onClick = {
                        if (isRepresentative) {
                            onRemoveRepresentativeClick(representativeUserBookId!!)
                        } else {
                            onAddRepresentativeClick(memberBookId)
                        }
                    },
                )
                BottomSheetMenuItem(
                    label = "서재로 이동",
                    color = BookiiBookiiTheme.colors.grey800,
                    onClick = onLibraryClick,
                )
                BottomSheetMenuItem(
                    label = "알라딘으로 이동",
                    color = BookiiBookiiTheme.colors.grey800,
                    onClick = onAladinClick,
                )
            }
        }
    }
}

@Composable
private fun BottomSheetMenuItem(
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = BookiiBookiiTheme.typography.regular18,
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { onClick() },
    )
}

@Preview(showBackground = true, widthDp = 412, heightDp = 500)
@Composable
private fun BookshelfBookBottomSheetNotRepresentativePreview() {
    BookiiPreview {
        BookshelfBookBottomSheet(representativeUserBookId = null)
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 500)
@Composable
private fun BookshelfBookBottomSheetRepresentativePreview() {
    BookiiPreview {
        BookshelfBookBottomSheet(representativeUserBookId = 1L)
    }
}
