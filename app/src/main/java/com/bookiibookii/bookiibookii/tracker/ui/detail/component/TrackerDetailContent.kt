package com.bookiibookii.bookiibookii.tracker.ui.detail.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.bookiibookii.bookiibookii.R
import com.bookiibookii.bookiibookii.tracker.model.TrackerProfileItem
import com.bookiibookii.bookiibookii.tracker.model.TrackerStepLabelStyle
import com.bookiibookii.bookiibookii.tracker.ui.component.TrackerBookCover
import com.bookiibookii.bookiibookii.tracker.ui.component.dDayA11y
import com.bookiibookii.bookiibookii.tracker.ui.component.readingProgressA11y
import com.bookiibookii.bookiibookii.ui.a11y.A11yLabels
import com.bookiibookii.bookiibookii.ui.a11y.a11yHeading
import com.bookiibookii.bookiibookii.ui.a11y.a11yState
import com.bookiibookii.bookiibookii.ui.component.BookiiBackButton
import com.bookiibookii.bookiibookii.ui.component.BottomSheetBtnStyle
import com.bookiibookii.bookiibookii.ui.component.BottomSheetTwoBtnShort
import com.bookiibookii.bookiibookii.ui.component.ProfilePlaceholder
import com.bookiibookii.bookiibookii.ui.preview.BookiiPreview
import com.bookiibookii.bookiibookii.common.stripBookSubtitle
import com.bookiibookii.bookiibookii.ui.theme.BookiiBookiiTheme

private val OuterCardPadding = 20.dp

// 트래커 상세 본문 (택배/직접교환 공통)
// 헤더 + 그룹 정보 카드 + 단계 리스트
@Composable
fun TrackerDetailContent(
    groupName: String,
    dDay: String,
    statusLabel: String,
    currentStepLabel: String,
    currentStepLabelStyle: TrackerStepLabelStyle,
    currentStepPosition: Int,
    myProfile: TrackerProfileItem,
    partnerProfile: TrackerProfileItem,
    exchangeLabel: String,
    secondaryActionLabel: String,
    primaryActionLabel: String,
    steps: List<TrackerStep>,
    isHost: Boolean,
    onBackClick: () -> Unit,
    onMessageClick: () -> Unit,
    onEditPeriodClick: () -> Unit,
    onGoToLibraryClick: () -> Unit,
    onReportClick: () -> Unit,
    onSecondaryActionClick: () -> Unit,
    onPrimaryActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    primaryActionEnabled: Boolean = true,
    secondaryActionEnabled: Boolean = true,
    showReadingProgress: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BookiiBookiiTheme.colors.uiBg),
    ) {
        TrackerDetailHeader(
            isHost = isHost,
            onBackClick = onBackClick,
            onMessageClick = onMessageClick,
            onEditPeriodClick = onEditPeriodClick,
            onGoToLibraryClick = onGoToLibraryClick,
            onReportClick = onReportClick,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BookiiBookiiTheme.colors.white)
                    .padding(OuterCardPadding),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                GroupInfoSection(
                    groupName = groupName,
                    dDay = dDay,
                    statusLabel = statusLabel,
                    currentStepLabel = currentStepLabel,
                    currentStepLabelStyle = currentStepLabelStyle,
                    currentStepPosition = currentStepPosition,
                )
                TwoProfileSection(
                    myProfile = myProfile,
                    partnerProfile = partnerProfile,
                    exchangeLabel = exchangeLabel,
                    showReadingProgress = showReadingProgress,
                )
                ActionButtonsRow(
                    secondaryLabel = secondaryActionLabel,
                    primaryLabel = primaryActionLabel,
                    onSecondaryClick = onSecondaryActionClick,
                    onPrimaryClick = onPrimaryActionClick,
                    primaryEnabled = primaryActionEnabled,
                    secondaryEnabled = secondaryActionEnabled,
                )
            }
            TrackerStepList(
                steps = steps,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun TrackerDetailHeader(
    isHost: Boolean,
    onBackClick: () -> Unit,
    onMessageClick: () -> Unit,
    onEditPeriodClick: () -> Unit,
    onGoToLibraryClick: () -> Unit,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BookiiBookiiTheme.colors.white),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            // 제목은 화면 정중앙 고정, 버튼들은 양 끝에 오버레이
            Text(
                text = "교환 현황",
                style = BookiiBookiiTheme.typography.medium20,
                color = BookiiBookiiTheme.colors.grey900,
                textAlign = TextAlign.Center,
                modifier = Modifier.a11yHeading(),
            )
            BookiiBackButton(
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart),
                tint = Color.Unspecified,
            )
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconCircleButton(
                    iconRes = R.drawable.ic_message,
                    contentDescription = A11yLabels.MESSAGE,
                    onClick = onMessageClick,
                )
                // 미트볼 + 더보기 드롭다운
                Box {
                    var expanded by remember { mutableStateOf(false) }
                    val popupOffsetY = with(LocalDensity.current) { 60.dp.roundToPx() }
                    IconCircleButton(
                        iconRes = R.drawable.ic_meetball,
                        contentDescription = A11yLabels.MORE_MENU,
                        onClick = { expanded = true },
                        stateDescription = if (expanded) A11yLabels.EXPANDED else A11yLabels.COLLAPSED,
                    )
                    if (expanded) {
                        Popup(
                            alignment = Alignment.TopEnd,
                            offset = IntOffset(x = 0, y = popupOffsetY),
                            onDismissRequest = { expanded = false },
                            properties = PopupProperties(focusable = true),
                        ) {
                            TrackerMoreMenuDropdown(
                                isHost = isHost,
                                onEditPeriodClick = {
                                    expanded = false
                                    onEditPeriodClick()
                                },
                                onGoToLibraryClick = {
                                    expanded = false
                                    onGoToLibraryClick()
                                },
                                onReportClick = {
                                    expanded = false
                                    onReportClick()
                                },
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = BookiiBookiiTheme.colors.grey200,
        )
    }
}

@Composable
private fun IconCircleButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 32.dp,
    stateDescription: String? = null,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .a11yState(stateDescription),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
            tint = Color.Unspecified,
        )
    }
}

@Composable
private fun GroupInfoSection(
    groupName: String,
    dDay: String,
    statusLabel: String,
    currentStepLabel: String,
    currentStepLabelStyle: TrackerStepLabelStyle,
    currentStepPosition: Int,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = groupName,
            style = BookiiBookiiTheme.typography.medium16,
            color = BookiiBookiiTheme.colors.grey900,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DDayChip(text = dDay)
                    Text(
                        text = statusLabel,
                        style = BookiiBookiiTheme.typography.regular16,
                        color = BookiiBookiiTheme.colors.grey800,
                    )
                }
                StatusProgressBar(
                    currentStepLabel = currentStepLabel,
                    style = currentStepLabelStyle,
                    position = currentStepPosition,
                )
            }
            HorizontalDivider(
                thickness = 0.8.dp,
                color = BookiiBookiiTheme.colors.grey100,
            )
        }
    }
}

@Composable
private fun DDayChip(text: String) {
    Box(
        modifier = Modifier
            .background(
                color = BookiiBookiiTheme.colors.grey100,
                shape = BookiiBookiiTheme.shape.round8,
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = BookiiBookiiTheme.typography.medium11,
            color = BookiiBookiiTheme.colors.grey700,
            modifier = Modifier.dDayA11y(text),
        )
    }
}

@Composable
private fun StatusProgressBar(
    currentStepLabel: String,
    style: TrackerStepLabelStyle,
    position: Int,
) {
    val bg = when (style) {
        TrackerStepLabelStyle.Main -> BookiiBookiiTheme.colors.uiMainPale
        TrackerStepLabelStyle.Sub -> BookiiBookiiTheme.colors.uiMainSubPale
    }
    val fg = when (style) {
        TrackerStepLabelStyle.Main -> BookiiBookiiTheme.colors.uiMain
        TrackerStepLabelStyle.Sub -> BookiiBookiiTheme.colors.uiMainSub
    }
    val safePos = position.coerceIn(1, 4)
    Row(
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = A11yLabels.STEP_POSITION_OF.format(safePos, 4, currentStepLabel)
        },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 칩 앞 dot 개수 = position - 1
        repeat(safePos - 1) {
            ProgressDot()
        }
        Box(
            modifier = Modifier
                .background(color = bg, shape = BookiiBookiiTheme.shape.round8)
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            Text(
                text = currentStepLabel,
                style = BookiiBookiiTheme.typography.regular10,
                color = fg,
            )
        }
        // 칩 뒤 dot 개수 = 4 - position
        repeat(4 - safePos) {
            ProgressDot()
        }
    }
}

@Composable
private fun ProgressDot() {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(BookiiBookiiTheme.colors.grey100),
    )
}

@Composable
private fun TwoProfileSection(
    myProfile: TrackerProfileItem,
    partnerProfile: TrackerProfileItem,
    exchangeLabel: String,
    showReadingProgress: Boolean,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        ExchangeConnector(
            label = exchangeLabel,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 52.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ProfileColumn(
                profile = myProfile,
                showProgress = showReadingProgress,
                modifier = Modifier.weight(1f),
            )
            ProfileColumn(
                profile = partnerProfile,
                showProgress = showReadingProgress,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ProfileColumn(
    profile: TrackerProfileItem,
    showProgress: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.readingProgressA11y(profile, showProgress)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TrackerBookCover(
                modifier = Modifier.size(width = 80.dp, height = 104.dp),
                imageUrl = profile.bookCoverUrl,
                isOwnerBook = profile.isOwnerBook,
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = profile.nickname,
                        style = BookiiBookiiTheme.typography.regular14,
                        color = BookiiBookiiTheme.colors.grey700,
                    )
                    Text(
                        text = profile.bookTitle.stripBookSubtitle(),
                        style = BookiiBookiiTheme.typography.medium16,
                        color = BookiiBookiiTheme.colors.grey800,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (showProgress) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        TrackerProgressBar(percent = profile.progressPercent)
                        Text(
                            text = profile.progressLabelOverride
                                ?: "${profile.progressPercent}%",
                            style = BookiiBookiiTheme.typography.regular14,
                            color = BookiiBookiiTheme.colors.grey800,
                        )
                    }
                }
            }
        }
        ProfilePlaceholder(
            modifier = Modifier
                .offset(x = 27.dp, y = 0.dp)
                .size(44.dp),
            imageUrl = profile.profileImageUrl,
            innerStroke = true,
        )
    }
}

@Composable
private fun TrackerProgressBar(percent: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(BookiiBookiiTheme.shape.round4)
            .background(BookiiBookiiTheme.colors.grey200),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = (percent / 100f).coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(BookiiBookiiTheme.colors.grey800),
        )
    }
}

@Composable
private fun ExchangeConnector(
    label: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.width(113.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp),
        ) {
            val dash = 4.dp.toPx()
            drawLine(
                color = Color(0xFFC6C5C2),
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
            )
        }
        Box(
            modifier = Modifier
                .background(
                    color = BookiiBookiiTheme.colors.white,
                    shape = BookiiBookiiTheme.shape.round8,
                )
                .border(
                    width = 1.dp,
                    color = BookiiBookiiTheme.colors.grey200,
                    shape = BookiiBookiiTheme.shape.round8,
                )
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                text = label,
                style = BookiiBookiiTheme.typography.medium11,
                color = BookiiBookiiTheme.colors.grey400,
            )
        }
    }
}

@Composable
private fun ActionButtonsRow(
    secondaryLabel: String,
    primaryLabel: String,
    onSecondaryClick: () -> Unit,
    onPrimaryClick: () -> Unit,
    primaryEnabled: Boolean = true,
    secondaryEnabled: Boolean = true,
) {
    // secondary가 없으면 primary 단일 풀폭 버튼 (예: 교환독서 후기 작성)
    if (secondaryLabel.isBlank()) {
        BottomSheetTwoBtnShort(
            text = primaryLabel,
            style = BottomSheetBtnStyle.Orange,
            onClick = onPrimaryClick,
            enabled = primaryEnabled,
            modifier = Modifier.fillMaxWidth(),
        )
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BottomSheetTwoBtnShort(
            text = secondaryLabel,
            style = BottomSheetBtnStyle.White,
            onClick = onSecondaryClick,
            modifier = Modifier.weight(1f),
            enabled = secondaryEnabled,
        )
        BottomSheetTwoBtnShort(
            text = primaryLabel,
            style = BottomSheetBtnStyle.Orange,
            onClick = onPrimaryClick,
            modifier = Modifier.weight(1f),
            enabled = primaryEnabled,
        )
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun TrackerDetailContentPreview() {
    BookiiPreview {
        TrackerDetailContent(
            groupName = "김영하 도장깨기 하실 분",
            dDay = "D-2",
            statusLabel = "살인자의 기억법... · 운송장 등록",
            currentStepLabel = "내 책 읽기",
            currentStepLabelStyle = TrackerStepLabelStyle.Main,
            currentStepPosition = 1,
            myProfile = TrackerProfileItem(
                nickname = "나",
                bookTitle = "살인자의 기억법",
                bookCoverUrl = null,
                profileImageUrl = null,
                progressPercent = 100,
                isOwnerBook = true,
            ),
            partnerProfile = TrackerProfileItem(
                nickname = "noshel",
                bookTitle = "작별인사",
                bookCoverUrl = null,
                profileImageUrl = null,
                progressPercent = 0,
                isOwnerBook = false,
            ),
            exchangeLabel = "택배 교환",
            secondaryActionLabel = "독서카드 작성",
            primaryActionLabel = "책 후기 작성",
            steps = listOf(
                TrackerStep(
                    title = "반납",
                    description = "파트너에게 책을 돌려보내주세요",
                    status = TrackerStepStatus.Pending,
                ),
                TrackerStep(
                    title = "파트너 책 읽기",
                    description = "작별인사를 읽고 진행률을 기록해주세요",
                    status = TrackerStepStatus.InProgress(chipText = "D-2"),
                ),
                TrackerStep(
                    title = "교환",
                    description = "파트너와 책을 교환해주세요",
                    status = TrackerStepStatus.Completed,
                ),
                TrackerStep(
                    title = "살인자의 기억법 읽기",
                    description = "독서카드를 작성하면 교환독서가 더 즐거워져요",
                    status = TrackerStepStatus.Completed,
                ),
            ),
            isHost = true,
            onBackClick = {},
            onMessageClick = {},
            onEditPeriodClick = {},
            onGoToLibraryClick = {},
            onReportClick = {},
            onSecondaryActionClick = {},
            onPrimaryActionClick = {},
        )
    }
}
