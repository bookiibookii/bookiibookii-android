package com.bookiibookii.bookiibookii.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bookiibookii.bookiibookii.R
import com.bookiibookii.bookiibookii.ui.a11y.A11yLabels
import com.bookiibookii.bookiibookii.ui.a11y.a11yState
import com.bookiibookii.bookiibookii.ui.preview.BookiiPreview
import com.bookiibookii.bookiibookii.ui.theme.BookiiBookiiTheme

enum class BottomSheetBtnStyle { White, Dark, Orange, Grey, Red }
@Composable
fun BottomSheetTwoBtnShort(
    text: String,
    style: BottomSheetBtnStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = BookiiBookiiTheme.typography.medium16,
    enabled: Boolean = true,
) {
    val shape = BookiiBookiiTheme.shape.round16
    val containerColor: Color
    val contentColor: Color
    val borderColor: Color?
    // 비활성
    if (!enabled) {
        containerColor = BookiiBookiiTheme.colors.grey200
        contentColor = BookiiBookiiTheme.colors.grey500
        borderColor = null
    } else when (style) {
        BottomSheetBtnStyle.White -> {
            containerColor = BookiiBookiiTheme.colors.white
            contentColor = BookiiBookiiTheme.colors.grey900
            borderColor = BookiiBookiiTheme.colors.grey200
        }
        BottomSheetBtnStyle.Dark -> {
            containerColor = BookiiBookiiTheme.colors.grey900
            contentColor = BookiiBookiiTheme.colors.white
            borderColor = null
        }
        BottomSheetBtnStyle.Orange -> {
            containerColor = BookiiBookiiTheme.colors.uiMain
            contentColor = BookiiBookiiTheme.colors.white
            borderColor = null
        }
        BottomSheetBtnStyle.Grey -> {
            containerColor = BookiiBookiiTheme.colors.grey200
            contentColor = BookiiBookiiTheme.colors.grey500
            borderColor = null
        }
        BottomSheetBtnStyle.Red -> {
            containerColor = BookiiBookiiTheme.colors.uiPointRed
            contentColor = BookiiBookiiTheme.colors.white
            borderColor = null
        }
    }
    val debouncedClick = rememberDebouncedClick(onClick = onClick)
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(shape)
            .background(containerColor)
            .then(
                if (borderColor != null) {
                    Modifier.border(width = 1.dp, color = borderColor, shape = shape)
                } else {
                    Modifier
                },
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = debouncedClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = textStyle,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Preview
@Composable
private fun BottomSheetTwoBtnShortPreview() {
    BookiiPreview {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BottomSheetTwoBtnShort(
                text = "취소",
                style = BottomSheetBtnStyle.White,
                onClick = {},
                modifier = Modifier.weight(1f),
            )
            BottomSheetTwoBtnShort(
                text = "적용",
                style = BottomSheetBtnStyle.Dark,
                onClick = {},
                modifier = Modifier.weight(1f),
                textStyle = BookiiBookiiTheme.typography.regular16
            )
        }
    }
}

enum class FooterButtonStyle { Dark, Grey }

@Composable
fun FooterButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: FooterButtonStyle = FooterButtonStyle.Dark,
    // 비활성 버튼을 눌렀을 때 이유를 알려주려면 넘긴다. 없으면 비활성 버튼은 탭을 받지 않는다
    onDisabledClick: (() -> Unit)? = null,
) {
    val shape = BookiiBookiiTheme.shape.round20
    val containerColor: Color
    val contentColor: Color
    when {
        !enabled -> {
            containerColor = BookiiBookiiTheme.colors.grey200
            contentColor = BookiiBookiiTheme.colors.grey500
        }
        style == FooterButtonStyle.Grey -> {
            containerColor = BookiiBookiiTheme.colors.grey200
            contentColor = BookiiBookiiTheme.colors.grey900
        }
        else -> {
            containerColor = BookiiBookiiTheme.colors.grey900
            contentColor = BookiiBookiiTheme.colors.white
        }
    }
    val debouncedClick = rememberDebouncedClick(onClick = onClick)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(shape)
            .background(containerColor)
            .then(
                if (!enabled && onDisabledClick != null) {
                    // 눌리는 효과 없이 탭만 받는다. disabled() 를 주면 스크린리더가 누르기 자체를 막아 안내가 안 나오므로
                    // 노드는 누를 수 있게 두고 상태 문구로 비활성임을 알린다
                    Modifier
                        .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onDisabledClick)
                        .a11yState(A11yLabels.DISABLED)
                } else {
                    Modifier.clickable(enabled = enabled, role = Role.Button, onClick = debouncedClick)
                },
            )
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = BookiiBookiiTheme.typography.medium18,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Preview
@Composable
private fun FooterButtonPreview() {
    BookiiPreview {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FooterButton(
                text = "그룹 만들기",
                onClick = {},
            )
            FooterButton(
                text = "그룹 만들기",
                onClick = {},
                enabled = false,
            )
        }
    }
}

enum class CardButtonStyle { Main, MainPale, Grey, White }

@Composable
fun CardButton(
    text: String,
    style: CardButtonStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    shape: Shape = BookiiBookiiTheme.shape.round16,
    textStyle: TextStyle = BookiiBookiiTheme.typography.regular16,
    contentColorOverride: Color? = null,
    // false 면 탭을 받지 않고 접근성에 비활성으로 알린다. 모양은 style 이 정한다
    enabled: Boolean = true,
) {
    val containerColor: Color
    val contentColor: Color
    val borderColor: Color?
    when (style) {
        CardButtonStyle.Main -> {
            containerColor = BookiiBookiiTheme.colors.uiMain
            contentColor = BookiiBookiiTheme.colors.white
            borderColor = null
        }
        CardButtonStyle.MainPale -> {
            containerColor = BookiiBookiiTheme.colors.uiMainPale
            contentColor = BookiiBookiiTheme.colors.uiMain
            borderColor = null
        }
        CardButtonStyle.Grey -> {
            containerColor = BookiiBookiiTheme.colors.grey200
            contentColor = BookiiBookiiTheme.colors.grey500
            borderColor = null
        }
        CardButtonStyle.White -> {
            containerColor = BookiiBookiiTheme.colors.white
            contentColor = BookiiBookiiTheme.colors.grey900
            borderColor = BookiiBookiiTheme.colors.grey200
        }
    }
    val debouncedClick = rememberDebouncedClick(onClick = onClick)
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(containerColor)
            .then(
                if (borderColor != null) {
                    Modifier.border(width = 1.dp, color = borderColor, shape = shape)
                } else {
                    Modifier
                },
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = debouncedClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = textStyle,
            color = contentColorOverride ?: contentColor,
            maxLines = 1,
        )
    }
}

@Preview
@Composable
private fun CardButtonPreview() {
    BookiiPreview {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CardButton(
                text = "Main",
                style = CardButtonStyle.Main,
                onClick = {},
                modifier = Modifier.weight(1f),
            )
            CardButton(
                text = "MainPale",
                style = CardButtonStyle.MainPale,
                onClick = {},
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun CloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = A11yLabels.CLOSE,
) {
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(BookiiBookiiTheme.colors.grey100)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_x),
            contentDescription = contentDescription,
            tint = BookiiBookiiTheme.colors.grey900,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Preview
@Composable
private fun CloseButtonPreview() {
    BookiiPreview {
        CloseButton(onClick = {})
    }
}
