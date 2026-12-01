package com.bookiibookii.bookiibookii.group.ui.editor

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.heightIn
import com.bookiibookii.bookiibookii.R
import com.bookiibookii.bookiibookii.ui.a11y.A11yLabels
import com.bookiibookii.bookiibookii.ui.a11y.a11yHeading
import com.bookiibookii.bookiibookii.ui.a11y.a11yHidden
import com.bookiibookii.bookiibookii.ui.a11y.a11yLabel
import com.bookiibookii.bookiibookii.ui.a11y.a11yPolite
import com.bookiibookii.bookiibookii.ui.a11y.a11yState
import com.bookiibookii.bookiibookii.ui.component.showCustomToast
import com.bookiibookii.bookiibookii.data.model.group.BookItem
import com.bookiibookii.bookiibookii.group.model.ExchangeType
import com.bookiibookii.bookiibookii.group.model.GroupEditorUiState
import com.bookiibookii.bookiibookii.group.model.ReadingStyle
import com.bookiibookii.bookiibookii.group.model.SelectablePlace
import com.bookiibookii.bookiibookii.common.stripBookSubtitle
import com.bookiibookii.bookiibookii.group.ui.component.BookSearchDropdown
import com.bookiibookii.bookiibookii.group.vm.GroupEditorViewModel
import com.bookiibookii.bookiibookii.ui.component.AddressButton
import com.bookiibookii.bookiibookii.ui.component.BookiiBackButton
import com.bookiibookii.bookiibookii.ui.component.FooterButton
import com.bookiibookii.bookiibookii.ui.preview.BookiiPreview
import com.bookiibookii.bookiibookii.ui.theme.BookiiBookiiTheme

// 그룹 생성/수정 화면
@Composable
fun GroupEditorRoute(
    onBack: () -> Unit,
    onCreated: (Long?) -> Unit,
    onUpdated: (Long) -> Unit,
    onManageAddress: (ExchangeType) -> Unit = {},
    viewModel: GroupEditorViewModel = viewModel(),
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var submitError by remember { mutableStateOf<String?>(null) }

    // 주소지 관리 화면 등에서 복귀할 때마다 주소 목록 재조회 (교환 유형 미선택이면 내부에서 no-op)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.reloadPlaces()
    }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is GroupEditorViewModel.Event.Created -> onCreated(event.groupId)
                is GroupEditorViewModel.Event.Updated -> onUpdated(event.groupId)
                is GroupEditorViewModel.Event.ShowError -> submitError = event.message
                // 프리필 실패 — 토스트 + 자동 뒤로가기 (빈 폼으로 PATCH 못 누르게)
                is GroupEditorViewModel.Event.PrefillFailed -> {
                    context.showCustomToast(event.message, isSuccess = false)
                    onBack()
                }
            }
        }
    }

    GroupEditorScreen(
        uiState = uiState,
        onBookSearchQueryChange = viewModel::onBookSearchQueryChange,
        onSearchBooks = viewModel::searchBooks,
        // 책을 바꾸면 이전 책의 제출 오류는 더 이상 맞지 않는다
        onClearBookSearch = {
            submitError = null
            viewModel.onClearBookSearch()
        },
        onDismissBookDropdown = viewModel::onDismissBookDropdown,
        onBookFieldFocused = viewModel::onBookFieldFocused,
        onBookSelect = { book ->
            submitError = null
            viewModel.onBookSelect(book)
        },
        onGroupNameChange = viewModel::onGroupNameChange,
        onTradeTypeSelect = viewModel::onTradeTypeSelect,
        onPlaceSelect = viewModel::onPlaceSelect,
        onReadingPeriodSelect = viewModel::onReadingPeriodSelect,
        onRuleStyleSelect = viewModel::onRuleStyleSelect,
        onGroupCommentChange = viewModel::onGroupCommentChange,
        onAddCustomRule = viewModel::onAddCustomRule,
        onCustomRuleChange = viewModel::onCustomRuleChange,
        onRemoveCustomRule = viewModel::onRemoveCustomRule,
        onBack = onBack,
        onSubmit = {
            if (uiState.groupName.length > 20) {
                context.showCustomToast(
                    message = "그룹명은 20자 이하로 작성해주세요",
                    isSuccess = false,
                )
            } else {
                submitError = null
                viewModel.submit()
            }
        },
        // 비활성 버튼을 누르면 화면 위쪽부터 따져 처음 빠진 필수값 하나만 알린다
        onDisabledSubmit = {
            uiState.missingRequirement?.let { context.showCustomToast(message = it, isSuccess = false) }
        },
        onManageAddress = onManageAddress,
        submitError = submitError,
    )
}

// 그룹 생성/수정 화면 (stateless: 상태·콜백을 파라미터로 받음)
@Composable
fun GroupEditorScreen(
    uiState: GroupEditorUiState,
    onBookSearchQueryChange: (String) -> Unit,
    onSearchBooks: () -> Unit,
    onClearBookSearch: () -> Unit,
    onDismissBookDropdown: () -> Unit = {},
    onBookFieldFocused: () -> Unit = {},
    onBookSelect: (BookItem) -> Unit,
    onGroupNameChange: (String) -> Unit,
    onTradeTypeSelect: (ExchangeType) -> Unit,
    onPlaceSelect: (Long) -> Unit,
    onReadingPeriodSelect: (Int) -> Unit,
    onRuleStyleSelect: (ReadingStyle) -> Unit,
    onGroupCommentChange: (String) -> Unit,
    onAddCustomRule: () -> Unit,
    onCustomRuleChange: (Int, String) -> Unit,
    onRemoveCustomRule: (Int) -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
    onDisabledSubmit: () -> Unit = {},
    onManageAddress: (ExchangeType) -> Unit = {},
    submitError: String? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BookiiBookiiTheme.colors.white)
            // 키보드가 올라오면 폼 전체를 그만큼 위로 올림
            .imePadding(),
    ) {
        GroupEditorHeader(
            title = if (uiState.isEdit) "그룹 수정" else "그룹 만들기",
            onBack = onBack,
        )

        // 폼 빈 곳을 누르면 포커스를 놓아 키보드와 도서 검색 드롭다운을 함께 닫는다
        val formFocusManager = LocalFocusManager.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { formFocusManager.clearFocus() })
                }
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 수정 모드이면 도서 검색 섹션 숨김
                if (!uiState.isEdit) {
                    BookSearchSection(
                        query = uiState.bookSearchQuery,
                        onQueryChange = onBookSearchQueryChange,
                        onSearchClick = onSearchBooks,
                        onClearClick = onClearBookSearch,
                        results = uiState.bookSearchResults,
                        showDropdown = uiState.showBookDropdown,
                        onDismissDropdown = onDismissBookDropdown,
                        onFieldFocused = onBookFieldFocused,
                        onBookSelect = onBookSelect,
                        bookSelected = uiState.isbn13 != null,
                        loading = uiState.bookSearchLoading,
                        error = uiState.bookSearchError,
                        hint = uiState.bookSearchHint,
                    )
                }
                GroupNameSection(
                    value = uiState.groupName,
                    onValueChange = onGroupNameChange,
                )
            }
            // 수정 모드에서는 교환 유형, 주소를 바꿀 수 없어 섹션째 숨김
            if (!uiState.isEdit) {
                SectionDivider()
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ExchangeTypeSection(
                        selected = uiState.tradeType,
                        onSelect = onTradeTypeSelect,
                    )
                    uiState.tradeType?.let { type ->
                        AddressSection(
                            tradeType = type,
                            places = uiState.places,
                            selectedPlaceId = uiState.selectedPlaceId,
                            onPlaceSelect = onPlaceSelect,
                            onManageAddress = onManageAddress,
                        )
                    }
                }
            }
            SectionDivider()
            ReadingPeriodSection(
                selectedIndex = uiState.readingPeriodIndex,
                onSelect = onReadingPeriodSelect,
            )
            SectionDivider()
            GroupRuleSection(
                selectedRule = uiState.ruleStyle,
                onRuleSelect = onRuleStyleSelect,
                customRules = uiState.customRules,
                onAddCustomRule = onAddCustomRule,
                onCustomRuleChange = onCustomRuleChange,
                onRemoveCustomRule = onRemoveCustomRule,
            )
            SectionDivider()
            GroupIntroSection(
                value = uiState.groupComment,
                onValueChange = onGroupCommentChange,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (submitError != null) {
                Text(
                    text = submitError,
                    style = BookiiBookiiTheme.typography.regular14,
                    color = BookiiBookiiTheme.colors.uiPointRed,
                    modifier = Modifier.a11yPolite(),
                )
            }
            FooterButton(
                text = if (uiState.submitting) "저장 중…" else if (uiState.isEdit) "그룹 수정" else "그룹 만들기",
                onClick = onSubmit,
                // 수정 모드는 변경사항이 있을 때만 활성화(isDirty). 비활성 시 FooterButton이 자동 grey 처리
                enabled = uiState.canSubmit && uiState.isDirty && !uiState.submitting,
                onDisabledClick = onDisabledSubmit.takeUnless { uiState.submitting },
            )
        }
    }
}

@Composable
private fun GroupEditorHeader(
    title: String,
    onBack: () -> Unit,
) {
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .background(BookiiBookiiTheme.colors.white)
                .padding(horizontal = 16.dp),
        ) {
            BookiiBackButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            Text(
                text = title,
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

// 입력 섹션 공통 라벨
@Composable
private fun FieldLabel(
    text: String,
    required: Boolean = false,
) {
    Row(
        // "*" 대신 "필수" 로 읽는다
        modifier = Modifier
            .padding(bottom = 8.dp)
            .semantics(mergeDescendants = true) {}
            .a11yHeading()
            .a11yState(if (required) A11yLabels.REQUIRED else null),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = BookiiBookiiTheme.typography.medium16,
            color = BookiiBookiiTheme.colors.grey900,
        )
        if (required) {
            Text(
                text = "*",
                style = BookiiBookiiTheme.typography.medium16,
                color = BookiiBookiiTheme.colors.uiMain,
                modifier = Modifier.a11yHidden(),
            )
        }
    }
}

// 도서 검색 섹션
@Composable
private fun BookSearchSection(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onClearClick: () -> Unit,
    results: List<BookItem>,
    showDropdown: Boolean,
    onDismissDropdown: () -> Unit,
    onFieldFocused: () -> Unit,
    onBookSelect: (BookItem) -> Unit,
    bookSelected: Boolean = false,
    loading: Boolean = false,
    error: String? = null,
    hint: String? = null,
) {
    var fieldSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    // 책 선택 시 키보드를 내리기 위한 포커스 매니저
    val focusManager = LocalFocusManager.current
    // 커서 제어를 위해 TextFieldValue 사용. 외부 query 변경(도서 선택/초기화) 시 동기화하며 커서를 맨 앞으로
    // (긴 책 제목도 처음부터 보이도록)
    // 선택 후에는 드롭다운에서 본 것과 같은 표시용 제목(부제 제거)을 보여준다.
    // 선택 상태에서는 입력이 잠기므로 이 값이 상태로 되돌아갈 일은 없다
    val displayedQuery = if (bookSelected) query.stripBookSubtitle() else query
    var fieldValue by remember { mutableStateOf(TextFieldValue(displayedQuery)) }
    LaunchedEffect(displayedQuery) {
        if (fieldValue.text != displayedQuery) {
            fieldValue = TextFieldValue(text = displayedQuery, selection = TextRange(0))
        }
    }
    // 도서 선택 시 검색 필드를 한 번 하이라이트
    var selectTick by remember { mutableStateOf(0) }
    val highlight = remember { Animatable(0f) }
    LaunchedEffect(selectTick) {
        if (selectTick == 0) return@LaunchedEffect
        highlight.snapTo(1f) // 메인색으로 즉시 점등
        highlight.animateTo(0f, animationSpec = tween(durationMillis = 600)) // 부드럽게 원복
    }
    val fraction = highlight.value
    val fieldBorderColor = lerp(BookiiBookiiTheme.colors.grey300, BookiiBookiiTheme.colors.uiMain, fraction)
    val fieldBgColor = lerp(BookiiBookiiTheme.colors.white, BookiiBookiiTheme.colors.uiMainPale, fraction)
    Column {
        FieldLabel(text = "도서 검색", required = true)
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { fieldSize = it }
                    .clip(BookiiBookiiTheme.shape.round16)
                    .background(fieldBgColor)
                    .border(
                        width = 1.dp,
                        color = fieldBorderColor,
                        shape = BookiiBookiiTheme.shape.round16,
                    )
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (loading) {
                    // 검색 아이콘과 같은 24dp라 자리 이동 없이 바뀐다
                    Box(
                        modifier = Modifier.size(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = BookiiBookiiTheme.colors.uiMain,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp).a11yLabel(A11yLabels.LOADING),
                        )
                    }
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = A11yLabels.SEARCH,
                        tint = BookiiBookiiTheme.colors.grey500,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(role = Role.Button) { onSearchClick() },
                    )
                }
                BasicTextField(
                    value = fieldValue,
                    onValueChange = { newValue ->
                        val textChanged = fieldValue.text != newValue.text
                        fieldValue = newValue
                        // 커서 이동·IME 조합 종료는 검색어 수정이 아니다.
                        if (textChanged && !bookSelected) onQueryChange(newValue.text)
                    },
                    // 책을 고르면 더 이상 텍스트를 입력/수정할 수 없게 함 (초기화는 X 버튼으로)
                    enabled = !bookSelected,
                    singleLine = true,
                    textStyle = BookiiBookiiTheme.typography.regular16.copy(
                        color = BookiiBookiiTheme.colors.grey900,
                    ),
                    cursorBrush = SolidColor(BookiiBookiiTheme.colors.uiMain),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchClick() }),
                    // 포커스를 잃으면(다른 필드 탭·바깥 탭·키보드 내림) 목록을 접고,
                    // 다시 누르면 남아 있는 결과로 편다
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { if (it.isFocused) onFieldFocused() else onDismissDropdown() }
                        .a11yLabel(A11yLabels.BOOK_SEARCH_INPUT),
                    decorationBox = { innerTextField ->
                        Box {
                            if (fieldValue.text.isEmpty()) {
                                Text(
                                    text = "어떤 책을 읽어볼까요?",
                                    style = BookiiBookiiTheme.typography.regular16,
                                    color = BookiiBookiiTheme.colors.grey500,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
                Icon(
                    painter = painterResource(R.drawable.ic_x),
                    // 고른 책이 있으면 그 선택까지 지운다
                    contentDescription = if (bookSelected) {
                        A11yLabels.DELETE_OF.format(displayedQuery)
                    } else {
                        A11yLabels.CLEAR_TEXT
                    },
                    tint = BookiiBookiiTheme.colors.black,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(role = Role.Button) { onClearClick() },
                )
            }
            if (showDropdown) {
                // 목록이 열려 있는 동안은 뒤로가기가 화면을 벗어나지 않고 목록만 닫는다
                BackHandler(onBack = onDismissDropdown)
                Popup(
                    alignment = Alignment.TopStart,
                    offset = IntOffset(
                        x = 0,
                        y = fieldSize.height + with(density) { 8.dp.roundToPx() },
                    ),
                    onDismissRequest = onDismissDropdown,
                    properties = PopupProperties(focusable = false),
                ) {
                    BookSearchDropdown(
                        books = results,
                        onBookClick = { book ->
                            selectTick++
                            onBookSelect(book)
                            // 책 선택 시 키보드 내림
                            focusManager.clearFocus()
                        },
                        modifier = Modifier
                            .width(with(density) { fieldSize.width.toDp() })
                            .heightIn(max = 320.dp),
                    )
                }
            }
        }
        if (error != null && results.isEmpty()) {
            Text(
                text = error,
                style = BookiiBookiiTheme.typography.regular14,
                color = BookiiBookiiTheme.colors.uiPointRed,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .a11yPolite(),
            )
        } else if (hint != null) {
            // 텍스트만 채우고 목록에서 고르지 않으면 isbn13이 없어 제출 버튼이 계속 비활성이다
            Text(
                text = hint,
                style = BookiiBookiiTheme.typography.regular14,
                color = BookiiBookiiTheme.colors.grey600,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .a11yPolite(),
            )
        }
    }
}

// 그룹명 섹션
@Composable
private fun GroupNameSection(
    value: String,
    onValueChange: (String) -> Unit,
) {
    Column {
        FieldLabel(text = "그룹명", required = true)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = BookiiBookiiTheme.typography.regular16.copy(
                color = BookiiBookiiTheme.colors.grey900,
            ),
            cursorBrush = SolidColor(BookiiBookiiTheme.colors.uiMain),
            modifier = Modifier
                .fillMaxWidth()
                .clip(BookiiBookiiTheme.shape.round16)
                .background(BookiiBookiiTheme.colors.white)
                .border(
                    width = 1.dp,
                    color = BookiiBookiiTheme.colors.grey300,
                    shape = BookiiBookiiTheme.shape.round16,
                )
                .padding(16.dp)
                .a11yLabel(A11yLabels.GROUP_NAME_INPUT),
            decorationBox = { innerTextField ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(modifier = Modifier.weight(1f)) {  // placeholder 겹치기는 Box 유지
                        if (value.isEmpty()) {
                            Text(
                                text = "그룹명을 입력해주세요",
                                style = BookiiBookiiTheme.typography.regular16,
                                color = BookiiBookiiTheme.colors.grey500,
                            )
                        }
                        innerTextField()
                    }
                    Icon(
                        painter = painterResource(R.drawable.ic_x),
                        contentDescription = A11yLabels.CLEAR_TEXT,
                        tint = BookiiBookiiTheme.colors.black,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(role = Role.Button) { onValueChange("") },
                    )
                }
            },
        )
    }
}

// 교환 유형 섹션. 단일 선택
@Composable
private fun ExchangeTypeSection(
    selected: ExchangeType?,
    onSelect: (ExchangeType) -> Unit,
) {
    Column {
        FieldLabel(text = "교환 유형", required = true)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ExchangeTypeCard(
                title = "택배 교환",
                description = "책을 택배로 교환해요",
                selected = selected == ExchangeType.DELIVERY,
                onClick = { onSelect(ExchangeType.DELIVERY) },
                modifier = Modifier.weight(1f),
            )
            ExchangeTypeCard(
                title = "직접 교환",
                description = "책을 직접 만나서 교환해요",
                selected = selected == ExchangeType.DIRECT,
                onClick = { onSelect(ExchangeType.DIRECT) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ExchangeTypeCard(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = BookiiBookiiTheme.shape.round20
    val containerColor = if (selected) {
        BookiiBookiiTheme.colors.uiMainPale
    } else {
        BookiiBookiiTheme.colors.white
    }
    val borderColor = if (selected) {
        BookiiBookiiTheme.colors.uiMain150
    } else {
        BookiiBookiiTheme.colors.grey200
    }
    val titleColor = if (selected) {
        BookiiBookiiTheme.colors.uiMain
    } else {
        BookiiBookiiTheme.colors.grey600
    }
    val descriptionColor = if (selected) {
        BookiiBookiiTheme.colors.uiMain
    } else {
        BookiiBookiiTheme.colors.grey500
    }
    Column(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(16.dp),
        // 디자인: 텍스트 왼끝정렬 + 텍스트간 세로간격 2 + height hug(내용 높이만큼)
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = BookiiBookiiTheme.typography.medium16,
            color = titleColor,
        )
        Text(
            text = description,
            style = BookiiBookiiTheme.typography.regular12,
            color = descriptionColor,
        )
    }
}

// 주소 섹션. 주소가 없으면 등록 안내, 있으면 카드 1~2개 중 선택
@Composable
private fun AddressSection(
    tradeType: ExchangeType,
    places: List<SelectablePlace>,
    selectedPlaceId: Long?,
    onPlaceSelect: (Long) -> Unit,
    onManageAddress: (ExchangeType) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (places.isEmpty()) {
            AddressEmpty(tradeType = tradeType, onManageAddress = onManageAddress)
        } else {
            AddressList(
                tradeType = tradeType,
                places = places,
                selectedPlaceId = selectedPlaceId,
                onPlaceSelect = onPlaceSelect,
            )
        }
        ManageAddressLink(tradeType = tradeType, onManageAddress = onManageAddress)
    }
}

// "주소지 관리" 링크
@Composable
private fun ManageAddressLink(
    tradeType: ExchangeType,
    onManageAddress: (ExchangeType) -> Unit,
) {
    Text(
        text = "주소지 관리",
        style = BookiiBookiiTheme.typography.regular14,
        color = BookiiBookiiTheme.colors.grey400,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.clickable(role = Role.Button) { onManageAddress(tradeType) },
    )
}

private fun addressLabel(tradeType: ExchangeType) = when (tradeType) {
    ExchangeType.DIRECT -> "희망 교환 장소"
    ExchangeType.DELIVERY -> "배송지"
}

// 주소 미등록: 등록 안내 placeholder + 주소지 관리 링크
@Composable
private fun AddressEmpty(
    tradeType: ExchangeType,
    onManageAddress: (ExchangeType) -> Unit,
) {
    val placeholder = when (tradeType) {
        ExchangeType.DIRECT -> "희망 교환 장소를 등록해주세요"
        ExchangeType.DELIVERY -> "배송지를 등록해주세요"
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        FieldLabel(text = addressLabel(tradeType), required = true)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BookiiBookiiTheme.shape.round16)
                .background(BookiiBookiiTheme.colors.grey200)
                .border(
                    width = 1.dp,
                    color = BookiiBookiiTheme.colors.grey300,
                    shape = BookiiBookiiTheme.shape.round16,
                )
                .clickable(role = Role.Button) { onManageAddress(tradeType) }
                .padding(16.dp),
        ) {
            Text(
                text = placeholder,
                style = BookiiBookiiTheme.typography.regular16,
                color = BookiiBookiiTheme.colors.grey400,
            )
        }
    }
}

// 주소 등록됨: 카드 1~2개 중 하나 선택
@Composable
private fun AddressList(
    tradeType: ExchangeType,
    places: List<SelectablePlace>,
    selectedPlaceId: Long?,
    onPlaceSelect: (Long) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        FieldLabel(text = addressLabel(tradeType), required = true)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            places.forEach { place ->
                AddressButton(
                    title = place.placeName,
                    address = place.address,
                    selected = place.id == selectedPlaceId,
                    onClick = { onPlaceSelect(place.id) },
                )
            }
        }
    }
}

// 예상 독서 기간 섹션
@Composable
private fun ReadingPeriodSection(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val periods = GroupEditorUiState.PERIODS
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .semantics(mergeDescendants = true) {}
                .a11yHeading(),
            // 디자인: 값("14일")을 제목 옆이 아니라 행 오른쪽 끝에 정렬
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "예상 독서 기간",
                style = BookiiBookiiTheme.typography.medium16,
                color = BookiiBookiiTheme.colors.grey900,
            )
            Text(
                text = "${periods[selectedIndex]}일",
                style = BookiiBookiiTheme.typography.medium16,
                color = BookiiBookiiTheme.colors.uiMain,
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReadingPeriodTrack(
                count = periods.size,
                selectedIndex = selectedIndex,
                onSelect = onSelect,
            )
            // 접근성은 이 라벨 줄을 선택지로 쓰고, 위 트랙의 점은 숨긴다
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                periods.forEachIndexed { index, days ->
                    val isSelected = index == selectedIndex
                    val isFilled = index <= selectedIndex
                    Text(
                        text = "${days}일",
                        style = if (isSelected) {
                            BookiiBookiiTheme.typography.medium14
                        } else {
                            BookiiBookiiTheme.typography.regular14
                        },
                        color = if (isFilled) {
                            BookiiBookiiTheme.colors.uiMain
                        } else {
                            BookiiBookiiTheme.colors.grey400
                        },
                        modifier = Modifier
                            .selectable(
                                selected = isSelected,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.RadioButton,
                            ) { onSelect(index) }
                            .a11yLabel(A11yLabels.READING_PERIOD_OF.format(days)),
                    )
                }
            }
        }
    }
}

// 트랙 선택 지점까지 주황 채움 + 균등 배치 점. 점 탭 시 선택
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun ReadingPeriodTrack(
    count: Int,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val dotSize = 16.dp
    BoxWithConstraints(
        // 아래 라벨 줄과 같은 선택지라 트리에서 뺀다(터치는 그대로)
        modifier = Modifier
            .fillMaxWidth()
            .height(dotSize)
            .a11yHidden(),
    ) {
        val trackLength = maxWidth - dotSize
        val fraction = if (count <= 1) {
            0f
        } else {
            selectedIndex.toFloat() / (count - 1)
        }
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = dotSize / 2)
                .fillMaxWidth()
                .height(6.dp)
                .background(BookiiBookiiTheme.colors.grey100),
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = dotSize / 2)
                .width(trackLength * fraction)
                .height(6.dp)
                .background(BookiiBookiiTheme.colors.uiMain),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(count) { index ->
                val isFilled = index <= selectedIndex
                Box(
                    modifier = Modifier
                        .size(dotSize)
                        .clip(BookiiBookiiTheme.shape.round50)
                        .background(
                            if (isFilled) {
                                BookiiBookiiTheme.colors.uiMain
                            } else {
                                BookiiBookiiTheme.colors.grey100
                            },
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    // 채워진 점(선택 지점까지)은 모두 가운데 흰 원 표시
                    if (isFilled) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(BookiiBookiiTheme.shape.round50)
                                .background(BookiiBookiiTheme.colors.white),
                        )
                    }
                }
            }
        }
    }
}

// 그룹 규칙 섹션
@Composable
private fun GroupRuleSection(
    selectedRule: ReadingStyle?,
    onRuleSelect: (ReadingStyle) -> Unit,
    customRules: List<String>,
    onAddCustomRule: () -> Unit,
    onCustomRuleChange: (Int, String) -> Unit,
    onRemoveCustomRule: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var fieldSize by remember { mutableStateOf(IntSize.Zero) }
    val listShape = BookiiBookiiTheme.shape.round24
    val density = LocalDensity.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabel(text = "그룹 규칙", required = true)
        // 드롭다운 필드 + 펼침 리스트 Popup
        Box(modifier = Modifier.fillMaxWidth()) {
            // 독서 스타일 드롭다운 (탭 시 펼침, 바깥 탭/뒤로가기로 닫힘)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .onSizeChanged { fieldSize = it }
                    .clip(BookiiBookiiTheme.shape.round20)
                    .background(BookiiBookiiTheme.colors.white)
                    .border(
                        width = 1.dp,
                        color = BookiiBookiiTheme.colors.grey200,
                        shape = BookiiBookiiTheme.shape.round20,
                    )
                    .clickable(enabled = !expanded, role = Role.Button) { expanded = true }
                    .a11yState(if (expanded) A11yLabels.EXPANDED else A11yLabels.COLLAPSED)
                    .padding(start = 20.dp, end = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = selectedRule?.label ?: "독서 스타일을 선택해주세요",
                    style = BookiiBookiiTheme.typography.regular16,
                    color = if (selectedRule != null) {
                        BookiiBookiiTheme.colors.grey900
                    } else {
                        BookiiBookiiTheme.colors.grey400
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    painter = painterResource(R.drawable.ic_chevron),
                    contentDescription = null,
                    tint = BookiiBookiiTheme.colors.grey500,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(if (expanded) 90f else -90f),
                )
            }
            if (expanded) {
                Popup(
                    alignment = Alignment.TopStart,
                    offset = IntOffset(
                        x = 0,
                        y = fieldSize.height + with(density) { 8.dp.roundToPx() },
                    ),
                    onDismissRequest = { expanded = false },
                    properties = PopupProperties(focusable = true),
                ) {
                    Column(
                        modifier = Modifier
                            .width(with(density) { fieldSize.width.toDp() })
                            .shadow(elevation = 4.dp, shape = listShape)
                            .clip(listShape)
                            .background(BookiiBookiiTheme.colors.white)
                            .border(
                                width = 1.dp,
                                color = BookiiBookiiTheme.colors.grey200,
                                shape = listShape,
                            )
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        val styles = ReadingStyle.values()
                        styles.forEachIndexed { index, style ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = style == selectedRule,
                                        role = Role.RadioButton,
                                    ) {
                                        onRuleSelect(style)
                                        expanded = false
                                    }
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(BookiiBookiiTheme.shape.round50)
                                        .background(BookiiBookiiTheme.colors.uiMainPale),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(style.iconRes),
                                        contentDescription = null,
                                        tint = BookiiBookiiTheme.colors.uiMain,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Text(
                                    text = style.label,
                                    style = BookiiBookiiTheme.typography.regular14,
                                    color = BookiiBookiiTheme.colors.grey900,
                                )
                            }
                            if (index < styles.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(BookiiBookiiTheme.colors.grey100),
                                )
                            }
                        }
                    }
                }
            }
        }
        customRules.forEachIndexed { index, rule ->
            CustomRuleRow(
                value = rule,
                onValueChange = { onCustomRuleChange(index, it) },
                onRemove = { onRemoveCustomRule(index) },
            )
        }
        // 규칙 추가 버튼 (커스텀 규칙 4개면 숨김)
        if (customRules.size < GroupEditorUiState.MAX_CUSTOM_RULES) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(BookiiBookiiTheme.shape.round20)
                    .background(BookiiBookiiTheme.colors.grey100)
                    .border(
                        width = 1.dp,
                        color = BookiiBookiiTheme.colors.grey200,
                        shape = BookiiBookiiTheme.shape.round20,
                    )
                    .clickable(role = Role.Button) { onAddCustomRule() }
                    .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_plus),
                    contentDescription = null,
                    tint = BookiiBookiiTheme.colors.grey600,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "규칙 추가",
                    style = BookiiBookiiTheme.typography.regular16,
                    color = BookiiBookiiTheme.colors.grey600,
                )
            }
        }
        Text(
            text = "최소 1개, 최대 5개까지 입력 가능합니다",
            style = BookiiBookiiTheme.typography.regular14,
            color = BookiiBookiiTheme.colors.grey500,
        )
    }
}

// 커스텀 규칙 입력 행
@Composable
private fun CustomRuleRow(
    value: String,
    onValueChange: (String) -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(BookiiBookiiTheme.shape.round20)
            .background(BookiiBookiiTheme.colors.white)
            .border(
                width = 1.dp,
                color = BookiiBookiiTheme.colors.grey200,
                shape = BookiiBookiiTheme.shape.round20,
            )
            .padding(start = 20.dp, end = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = BookiiBookiiTheme.typography.regular16.copy(
                color = BookiiBookiiTheme.colors.grey900,
            ),
            cursorBrush = SolidColor(BookiiBookiiTheme.colors.uiMain),
            modifier = Modifier
                .weight(1f)
                .a11yLabel(A11yLabels.GROUP_RULE_INPUT),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = "독서 규칙을 입력해주세요",
                            style = BookiiBookiiTheme.typography.regular16,
                            color = BookiiBookiiTheme.colors.grey400,
                        )
                    }
                    innerTextField()
                }
            },
        )
        Icon(
            painter = painterResource(R.drawable.ic_x),
            // 규칙 행이 여러 개일 수 있어 내용을 넣는다. 비어 있으면 "규칙 삭제"
            contentDescription = if (value.isBlank()) {
                A11yLabels.DELETE_RULE
            } else {
                A11yLabels.DELETE_OF.format(value)
            },
            tint = BookiiBookiiTheme.colors.grey500,
            modifier = Modifier
                .size(24.dp)
                .clickable(role = Role.Button) { onRemove() },
        )
    }
}

// 그룹 소개 섹션
@Composable
private fun GroupIntroSection(
    value: String,
    onValueChange: (String) -> Unit,
) {
    Column {
        FieldLabel(text = "그룹 소개")
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = BookiiBookiiTheme.typography.regular16.copy(
                color = BookiiBookiiTheme.colors.grey900,
            ),
            cursorBrush = SolidColor(BookiiBookiiTheme.colors.uiMain),
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
                .clip(BookiiBookiiTheme.shape.round20)
                .background(BookiiBookiiTheme.colors.white)
                .border(
                    width = 1.dp,
                    color = BookiiBookiiTheme.colors.grey200,
                    shape = BookiiBookiiTheme.shape.round20,
                )
                .padding(20.dp)
                .a11yLabel(A11yLabels.GROUP_INTRODUCTION_INPUT),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopStart,
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = "게스트가 꼭 지켜야 할 규칙을 적어주세요.",
                            style = BookiiBookiiTheme.typography.regular16,
                            color = BookiiBookiiTheme.colors.grey500,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

// 섹션 구분선
@Composable
private fun SectionDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(BookiiBookiiTheme.colors.grey100),
    )
}

@Preview(widthDp = 412, heightDp = 917, showBackground = true)
@Composable
private fun GroupEditorScreenPreview() {
    BookiiPreview {
        GroupEditorScreen(
            uiState = GroupEditorUiState(),
            onBookSearchQueryChange = {},
            onSearchBooks = {},
            onClearBookSearch = {},
            onBookSelect = {},
            onGroupNameChange = {},
            onTradeTypeSelect = {},
            onPlaceSelect = {},
            onReadingPeriodSelect = {},
            onRuleStyleSelect = {},
            onGroupCommentChange = {},
            onAddCustomRule = {},
            onCustomRuleChange = { _, _ -> },
            onRemoveCustomRule = {},
            onBack = {},
            onSubmit = {},
        )
    }
}

// 수정 모드 Preview — 도서 검색·교환 유형·주소 숨김, 헤더 "그룹 수정"
@Preview(widthDp = 412, heightDp = 917, showBackground = true)
@Composable
private fun GroupEditorScreenEditPreview() {
    BookiiPreview {
        GroupEditorScreen(
            uiState = GroupEditorUiState(
                isEdit = true,
                groupName = "아자스",
                readingPeriodIndex = 2,
                ruleStyle = ReadingStyle.COMMENT,
                customRules = listOf("끝까지 함께하실 분!"),
                groupComment = "안녕하세요:)",
            ),
            onBookSearchQueryChange = {},
            onSearchBooks = {},
            onClearBookSearch = {},
            onBookSelect = {},
            onGroupNameChange = {},
            onTradeTypeSelect = {},
            onPlaceSelect = {},
            onReadingPeriodSelect = {},
            onRuleStyleSelect = {},
            onGroupCommentChange = {},
            onAddCustomRule = {},
            onCustomRuleChange = { _, _ -> },
            onRemoveCustomRule = {},
            onBack = {},
            onSubmit = {},
        )
    }
}

// BookSearchSection 에러 상태 Preview
@Preview(widthDp = 360, showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun BookSearchSectionWithErrorPreview() {
    BookiiPreview {
        Box(modifier = Modifier.padding(16.dp)) {
            BookSearchSection(
                query = "살인자",
                onQueryChange = {},
                onSearchClick = {},
                onClearClick = {},
                results = emptyList(),
                showDropdown = false,
                onDismissDropdown = {},
                onFieldFocused = {},
                onBookSelect = {},
                error = "네트워크 오류가 발생했어요",
            )
        }
    }
}
