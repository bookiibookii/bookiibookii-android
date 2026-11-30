package com.bookiibookii.bookiibookii.group.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bookiibookii.bookiibookii.R
import com.bookiibookii.bookiibookii.ui.a11y.A11yLabels
import com.bookiibookii.bookiibookii.ui.a11y.a11yLabel
import com.bookiibookii.bookiibookii.ui.preview.BookiiPreview
import com.bookiibookii.bookiibookii.ui.theme.BookiiBookiiTheme

// 인라인 검색 입력바. 제출(키보드 검색 액션 / 돋보기 아이콘) 시 onSearch 호출
// autoFocus는 검색 전용 화면에서만 켤 것. 목록·탐색 화면에서 켜면 진입/뒤로가기마다 키보드가 목록을 덮음
@Composable
fun SearchInputField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    hint: String = "그룹명, 도서명, 저자로 검색",
    autoFocus: Boolean = false,
    // 입력칸 읽기 이름. 다른 화면에서 쓰면 그 화면에 맞는 이름을 넘긴다
    inputLabel: String = A11yLabels.GROUP_SEARCH_INPUT,
) {
    val shape = RoundedCornerShape(
        topStart = 20.dp,
        bottomStart = 20.dp,
        topEnd = 30.dp,
        bottomEnd = 30.dp,
    )
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val submit = {
        focusManager.clearFocus()
        onSearch()
    }

    LaunchedEffect(autoFocus) {
        if (autoFocus) focusRequester.requestFocus()
    }

    Row(
        modifier = modifier
            .clip(shape)
            .background(BookiiBookiiTheme.colors.white)
            .border(width = 1.dp, color = BookiiBookiiTheme.colors.grey200, shape = shape)
            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = BookiiBookiiTheme.typography.regular15.copy(
                color = BookiiBookiiTheme.colors.grey900,
            ),
            cursorBrush = SolidColor(BookiiBookiiTheme.colors.uiMain),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submit() }),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .a11yLabel(inputLabel),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = hint,
                            style = BookiiBookiiTheme.typography.regular15,
                            color = BookiiBookiiTheme.colors.grey500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
            },
        )
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(BookiiBookiiTheme.shape.round50)
                .background(
                    color = if (query.isEmpty()) {
                        BookiiBookiiTheme.colors.grey300
                    } else {
                        BookiiBookiiTheme.colors.grey900
                    },
                )
                .clickable(role = Role.Button) { submit() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = A11yLabels.SEARCH,
                tint = BookiiBookiiTheme.colors.white,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Preview
@Composable
private fun SearchInputFieldPreview() {
    BookiiPreview {
        SearchInputField(query = "", onQueryChange = {}, onSearch = {})
    }
}
