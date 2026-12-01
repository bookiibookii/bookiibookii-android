package com.bookiibookii.bookiibookii.mypage.ui.main

import android.net.Uri
import com.bookiibookii.bookiibookii.ui.theme.BookiiBookiiTheme
import com.bookiibookii.bookiibookii.ui.component.BookiiBackButton
import com.bookiibookii.bookiibookii.ui.component.FooterButton
import com.bookiibookii.bookiibookii.ui.component.ProfilePlaceholder

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bookiibookii.bookiibookii.R
import com.bookiibookii.bookiibookii.ui.component.showCustomToast
import com.bookiibookii.bookiibookii.data.model.mypage.MypageReqDTO
import com.bookiibookii.bookiibookii.data.model.mypage.UserProfileResDTO
import com.bookiibookii.bookiibookii.onboarding.steps.model.NicknameCheckState
import com.bookiibookii.bookiibookii.onboarding.steps.ui.component.ProfilePhotoBottomSheet
import com.bookiibookii.bookiibookii.ui.a11y.A11yLabels
import com.bookiibookii.bookiibookii.ui.a11y.a11yHeading
import com.bookiibookii.bookiibookii.ui.a11y.a11yLabel
import com.bookiibookii.bookiibookii.ui.a11y.a11yPolite
import com.bookiibookii.bookiibookii.ui.a11y.a11yState
import com.bookiibookii.bookiibookii.common.copyUriToCacheFile
import java.util.Calendar
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private val nicknameAllowedCharRegex = Regex("[가-힣ㄱ-ㅎㅏ-ㅣA-Za-z0-9._\\-_/()\\[\\]:!?]")
private val nicknameAllowedRegex = Regex("^[가-힣A-Za-z0-9._\\-_/()\\[\\]:!?]+$")

private fun validateNickname(nickname: String): Boolean {
    if (nickname.isBlank() || nickname.length > 10) return false
    if (nickname.any { it.isWhitespace() || Character.isSurrogate(it) }) return false
    return nicknameAllowedRegex.matches(nickname)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingRoute(
    viewModel: com.bookiibookii.bookiibookii.mypage.vm.MypageViewModel,
    onBackClick: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val profile by viewModel.profileData.observeAsState()
    val nicknameCheckState by viewModel.nicknameCheckState.observeAsState()

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageFile by remember { mutableStateOf<java.io.File?>(null) }
    var isDefaultImageSelected by remember { mutableStateOf(false) }
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }
    var cameraFile by remember { mutableStateOf<java.io.File?>(null) }

    // 복사 중에는 저장을 막는다. 화면을 떠나면 scope와 함께 복사가 취소되고 만들던 파일은 지워진다.
    val scope = rememberCoroutineScope()
    var copyJob by remember { mutableStateOf<Job?>(null) }
    var isImageProcessing by remember { mutableStateOf(false) }

    // 더 쓰지 않는 사진 복사본은 바로 지운다. 저장 업로드 중인 파일이면 ViewModel이 업로드 뒤에 지운다.
    fun replaceImageFile(file: java.io.File?) {
        selectedImageFile?.takeIf { it != file }?.let(viewModel::discardProfileImageFile)
        selectedImageFile = file
    }

    DisposableEffect(Unit) {
        onDispose {
            selectedImageFile?.let(viewModel::discardProfileImageFile)
            cameraFile?.delete()
        }
    }

    fun selectImage(uri: Uri, sourceToDelete: java.io.File? = null) {
        copyJob?.cancel()
        selectedImageUri = uri
        replaceImageFile(null)
        isDefaultImageSelected = false
        isImageProcessing = true
        copyJob = scope.launch {
            val file = try {
                copyUriToCacheFile(context.contentResolver, uri, context.cacheDir)
            } finally {
                // 촬영 원본은 복사본을 만든 뒤에는 쓰지 않는다
                sourceToDelete?.delete()
            }
            isImageProcessing = false
            if (file != null) {
                replaceImageFile(file)
            } else {
                // 미리보기만 바뀌고 저장 시 반영되지 않는 상태를 막는다
                selectedImageUri = null
                context.showCustomToast("이미지를 불러오지 못했습니다.", false)
            }
        }
    }

    val takePictureLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.TakePicture(),
    ) { success ->
        val shot = cameraFile
        cameraFile = null
        val uri = cameraImageUri
        if (success && uri != null) selectImage(uri, sourceToDelete = shot) else shot?.delete()
    }

    fun createCameraUri(): Uri? = try {
        val cameraDir = java.io.File(context.cacheDir, "camera").apply { mkdirs() }
        val file = java.io.File(cameraDir, "profile_${System.currentTimeMillis()}.jpg")
        cameraFile?.delete()
        cameraFile = file
        androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    } catch (e: Exception) {
        null
    }

    fun launchCamera() {
        val uri = createCameraUri()
        if (uri == null) {
            context.showCustomToast("카메라를 실행할 수 없습니다. 잠시 후 다시 시도해주세요.", false)
            return
        }
        cameraImageUri = uri
        val captureIntent = android.content.Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
        context.packageManager
            .queryIntentActivities(captureIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
            .forEach { info ->
                context.grantUriPermission(
                    info.activityInfo.packageName,
                    uri,
                    android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION or android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { granted -> if (granted) launchCamera() }

    val pickMediaLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent(),
    ) { uri -> uri?.let(::selectImage) }

    LaunchedEffect(Unit) { viewModel.resetNicknameCheckState() }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is com.bookiibookii.bookiibookii.mypage.vm.MypageViewModel.Event.NavigateBack -> onBackClick()
                is com.bookiibookii.bookiibookii.mypage.vm.MypageViewModel.Event.ShowToast ->
                    context.showCustomToast(event.message, event.isSuccess)
                else -> {}
            }
        }
    }

    ProfileSettingScreen(
        profile = profile,
        profileImageUri = selectedImageUri,
        nicknameCheckState = nicknameCheckState,
        onBackClick = onBackClick,
        onOpenCamera = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
        onOpenGallery = { pickMediaLauncher.launch("image/*") },
        onClearProfileImage = {
            copyJob?.cancel()
            isImageProcessing = false
            selectedImageUri = null
            replaceImageFile(null)
            isDefaultImageSelected = true
        },
        isDefaultImageSelected = isDefaultImageSelected,
        isImageProcessing = isImageProcessing,
        onCheckNickname = { nickname -> viewModel.checkNickname(nickname) },
        onSaveClick = { request ->
            val finalRequest = when {
                isDefaultImageSelected -> request.copy(s3Key = "DEFAULT")
                else -> request.copy(s3Key = null)
            }
            viewModel.updateProfile(finalRequest, selectedImageFile)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingScreen(
    profile: UserProfileResDTO? = null,
    profileImageUri: Uri? = null,
    isDefaultImageSelected: Boolean = false,
    isImageProcessing: Boolean = false,
    nicknameCheckState: NicknameCheckState? = NicknameCheckState.Idle,
    onBackClick: () -> Unit = {},
    onOpenCamera: () -> Unit = {},
    onOpenGallery: () -> Unit = {},
    onClearProfileImage: () -> Unit = {},
    onCheckNickname: (String) -> Unit = {},
    onSaveClick: (MypageReqDTO) -> Unit = {},
) {
    val originalNickname = profile?.nickname ?: ""

    var nickname by remember(profile?.nickname) { mutableStateOf(profile?.nickname ?: "") }
    var selectedGenderIndex by remember(profile?.gender) { mutableStateOf(genderIndexFromCode(profile?.gender)) }
    val parsedBirth = remember(profile?.birthDate) { parseBirthDate(profile?.birthDate) }
    var birthYear by remember(profile?.birthDate) { mutableStateOf(parsedBirth?.first) }
    var birthMonth by remember(profile?.birthDate) { mutableStateOf(parsedBirth?.second) }
    var birthDay by remember(profile?.birthDate) { mutableStateOf(parsedBirth?.third) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showPhotoSheet by remember { mutableStateOf(false) }

    val nicknameChanged = nickname != originalNickname
    val isCheckEnabled = nicknameChanged && validateNickname(nickname) &&
            nicknameCheckState !is NicknameCheckState.Loading

    val canSave = if (nicknameChanged) {
        nicknameCheckState is NicknameCheckState.Available
    } else {
        true
    }

    val genderOptions = listOf("FEMALE", "MALE", "NONE")
    val birthDateDisplay = if (birthYear != null && birthMonth != null && birthDay != null) {
        "%04d.%02d.%02d".format(birthYear!!, birthMonth!!, birthDay!!)
    } else ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BookiiBookiiTheme.colors.uiBg)
    ) {
        Column(modifier = Modifier.fillMaxWidth().background(BookiiBookiiTheme.colors.white)) {
            Row(
                modifier = Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BookiiBackButton(onClick = onBackClick)
                Text(
                    text = "내 프로필",
                    style = BookiiBookiiTheme.typography.medium20,
                    color = BookiiBookiiTheme.colors.grey900,
                    modifier = Modifier.weight(1f).a11yHeading(),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.size(40.dp))
            }
            HorizontalDivider(color = BookiiBookiiTheme.colors.grey200, thickness = 1.dp)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(modifier = Modifier.size(128.dp)) {
                    if (profileImageUri != null) {
                        AsyncImage(
                            model = profileImageUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(128.dp).clip(
                                androidx.compose.foundation.shape.GenericShape { size, _ ->
                                    val s = size.width / 128f
                                    moveTo(0f, 64f * s)
                                    cubicTo(0f, 11.296f * s, 11.296f * s, 0f, 64f * s, 0f)
                                    cubicTo(116.704f * s, 0f, size.width, 11.296f * s, size.width, 64f * s)
                                    cubicTo(size.width, 116.704f * s, 116.704f * s, size.height, 64f * s, size.height)
                                    cubicTo(11.296f * s, size.height, 0f, 116.704f * s, 0f, 64f * s)
                                    close()
                                }
                            ),
                        )
                    } else {
                        ProfilePlaceholder(
                            imageUrl = if (isDefaultImageSelected) null else profile?.profileImageUrl,
                            modifier = Modifier.size(128.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(BookiiBookiiTheme.colors.grey600)
                            .clickable(role = Role.Button) { showPhotoSheet = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_camera),
                            contentDescription = A11yLabels.CHANGE_PROFILE_PHOTO,
                            tint = BookiiBookiiTheme.colors.white,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                NicknameFieldWithCheck(
                    value = nickname,
                    onValueChange = { filtered ->
                        val clean = filtered
                            .filter { ch -> !ch.isWhitespace() && !Character.isSurrogate(ch) && nicknameAllowedCharRegex.matches(ch.toString()) }
                            .take(10)
                        nickname = clean
                    },
                    nicknameCheckState = nicknameCheckState ?: NicknameCheckState.Idle,
                    isCheckEnabled = isCheckEnabled,
                    onCheckClick = { onCheckNickname(nickname.trim()) },
                )

                GenderField(selectedIndex = selectedGenderIndex, onSelect = { selectedGenderIndex = it })
                BirthDateField(value = birthDateDisplay, onClick = { showDatePicker = true })
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        FooterButton(
            text = "수정하기",
            onClick = {
                if (canSave && !isImageProcessing) {
                    val finalNickname = if (nicknameChanged) nickname else originalNickname
                    val gender = selectedGenderIndex?.let { genderOptions.getOrNull(it) }
                    val birth = if (birthYear != null && birthMonth != null && birthDay != null) {
                        "%04d-%02d-%02d".format(birthYear!!, birthMonth!!, birthDay!!)
                    } else null
                    onSaveClick(MypageReqDTO(nickname = finalNickname, gender = gender, birth = birth))
                }
            },
            enabled = canSave && !isImageProcessing,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .navigationBarsPadding(),
        )
    }

    if (showDatePicker) {
        DatePickerBottomSheet(
            initialYear = birthYear ?: 1997,
            initialMonth = birthMonth ?: 1,
            initialDay = birthDay ?: 1,
            onConfirm = { y, m, d ->
                birthYear = y; birthMonth = m; birthDay = d
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }

    if (showPhotoSheet) {
        ProfilePhotoBottomSheet(
            onCamera = { onOpenCamera(); showPhotoSheet = false },
            onGallery = { onOpenGallery(); showPhotoSheet = false },
            onDefaultImage = { onClearProfileImage(); showPhotoSheet = false },
            onDismiss = { showPhotoSheet = false },
        )
    }
}

@Composable
private fun NicknameFieldWithCheck(
    value: String,
    onValueChange: (String) -> Unit,
    nicknameCheckState: NicknameCheckState,
    isCheckEnabled: Boolean,
    onCheckClick: () -> Unit,
) {
    val colors = BookiiBookiiTheme.colors
    val typography = BookiiBookiiTheme.typography

    val (validationText, validationColor) = when (nicknameCheckState) {
        is NicknameCheckState.Available -> nicknameCheckState.message to colors.uiPointGreen200
        is NicknameCheckState.Duplicated -> nicknameCheckState.message to colors.uiPointRed
        else -> null to colors.uiPointRed
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "닉네임", style = typography.medium16, color = colors.grey900)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, colors.grey300, RoundedCornerShape(16.dp))
                .background(colors.white)
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f).fillMaxHeight().a11yLabel(A11yLabels.NICKNAME_INPUT),
                textStyle = TextStyle(
                    fontFamily = typography.regular16.fontFamily,
                    fontSize = 16.sp,
                    color = colors.grey900,
                ),
                cursorBrush = SolidColor(colors.grey900),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                ),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.fillMaxHeight()) {
                        if (value.isEmpty()) {
                            Text("닉네임을 입력하세요", style = typography.regular16, color = colors.grey400)
                        }
                        innerTextField()
                    }
                },
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isCheckEnabled) colors.grey900 else colors.grey400)
                    .clickable(enabled = isCheckEnabled, role = Role.Button, onClick = onCheckClick)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "중복 확인",
                    style = typography.medium14,
                    color = if (isCheckEnabled) colors.white else colors.grey100,
                )
            }
        }
        Text(
            text = "한글, 영문, 숫자 공백 포함 10자 이내",
            style = typography.regular12,
            color = colors.grey500,
        )
        if (validationText != null) {
            Text(
                text = validationText,
                style = typography.regular12,
                color = validationColor,
                modifier = Modifier.a11yPolite(),
            )
        }
    }
}

@Composable
private fun GenderField(selectedIndex: Int?, onSelect: (Int) -> Unit) {
    val options = listOf("여성", "남성", "선택 안함")
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "성별", style = BookiiBookiiTheme.typography.medium16, color = BookiiBookiiTheme.colors.grey900)
        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = selectedIndex == index
                val modifier = Modifier.weight(1f)
                Box(
                    modifier = modifier
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) BookiiBookiiTheme.colors.uiMainPale else BookiiBookiiTheme.colors.white)
                        .border(
                            1.dp,
                            if (isSelected) BookiiBookiiTheme.colors.uiMain150 else BookiiBookiiTheme.colors.grey300,
                            RoundedCornerShape(16.dp),
                        )
                        .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = BookiiBookiiTheme.typography.regular15,
                        color = if (isSelected) BookiiBookiiTheme.colors.uiMain else BookiiBookiiTheme.colors.grey500,
                    )
                }
            }
        }
    }
}

private fun genderIndexFromCode(code: String?): Int? = when (code) {
    "FEMALE" -> 0
    "MALE" -> 1
    "NONE" -> 2
    else -> null
}

private fun parseBirthDate(birthDate: String?): Triple<Int, Int, Int>? {
    val parts = birthDate?.split("-") ?: return null
    if (parts.size != 3) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val day = parts[2].toIntOrNull() ?: return null
    return Triple(year, month, day)
}

@Composable
private fun BirthDateField(value: String, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "생년월일", style = BookiiBookiiTheme.typography.medium16, color = BookiiBookiiTheme.colors.grey900)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BookiiBookiiTheme.colors.white)
                .border(1.dp, BookiiBookiiTheme.colors.grey300, RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onClick)
                .a11yLabel(A11yLabels.SELECT_BIRTHDATE)
                .a11yState(value.ifEmpty { null })
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (value.isEmpty()) "0000.00.00." else value,
                    style = BookiiBookiiTheme.typography.regular16,
                    color = if (value.isEmpty()) BookiiBookiiTheme.colors.grey400 else BookiiBookiiTheme.colors.grey900,
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_calender),
                contentDescription = null,
                tint = BookiiBookiiTheme.colors.grey500,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerBottomSheet(
    initialYear: Int,
    initialMonth: Int,
    initialDay: Int,
    onConfirm: (year: Int, month: Int, day: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val today = remember { Calendar.getInstance() }
    val currentYear = today.get(Calendar.YEAR)
    val years = remember { (1900..currentYear).toList() }
    val months = remember { (1..12).toList() }

    val yearState = rememberLazyListState(initialFirstVisibleItemIndex = (initialYear - 1900).coerceIn(0, years.lastIndex))
    val monthState = rememberLazyListState(initialFirstVisibleItemIndex = (initialMonth - 1).coerceIn(0, 11))

    val selectedYear by remember { derivedStateOf { years.getOrElse(yearState.firstVisibleItemIndex) { currentYear } } }
    val selectedMonth by remember { derivedStateOf { monthState.firstVisibleItemIndex + 1 } }
    val daysInMonth by remember {
        derivedStateOf {
            Calendar.getInstance().apply { set(selectedYear, selectedMonth - 1, 1) }
                .getActualMaximum(Calendar.DAY_OF_MONTH)
        }
    }
    val days = remember(daysInMonth) { (1..daysInMonth).toList() }
    val dayState = rememberLazyListState(initialFirstVisibleItemIndex = (initialDay - 1).coerceIn(0, 30))
    val selectedDay by remember { derivedStateOf { (dayState.firstVisibleItemIndex + 1).coerceAtMost(daysInMonth) } }

    LaunchedEffect(daysInMonth) {
        if (dayState.firstVisibleItemIndex >= daysInMonth) dayState.scrollToItem(daysInMonth - 1)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = BookiiBookiiTheme.colors.white,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 4.dp)
                        .clip(RoundedCornerShape(300.dp))
                        .background(BookiiBookiiTheme.colors.grey200),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "생년월일", style = BookiiBookiiTheme.typography.semibold20, color = BookiiBookiiTheme.colors.grey900, modifier = Modifier.a11yHeading())
                Text(
                    text = "완료",
                    style = BookiiBookiiTheme.typography.regular20,
                    color = BookiiBookiiTheme.colors.grey500,
                    modifier = Modifier.clickable(role = Role.Button) { onConfirm(selectedYear, selectedMonth, selectedDay) },
                )
            }

            val itemHeightDp = 41.dp
            Row(
                modifier = Modifier.fillMaxWidth().height(itemHeightDp * 5),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                WheelPickerColumn(items = years.map { "${it}년" }, label = A11yLabels.PICKER_YEAR, listState = yearState, itemHeight = itemHeightDp, modifier = Modifier.weight(1f), highlightShape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                WheelPickerColumn(items = months.map { "${it}월" }, label = A11yLabels.PICKER_MONTH, listState = monthState, itemHeight = itemHeightDp, modifier = Modifier.weight(1f), highlightShape = RoundedCornerShape(0.dp))
                WheelPickerColumn(items = days.map { "${it}일" }, label = A11yLabels.PICKER_DAY, listState = dayState, itemHeight = itemHeightDp, modifier = Modifier.weight(1f), highlightShape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun WheelPickerColumn(
    items: List<String>,
    label: String,
    listState: LazyListState,
    itemHeight: Dp,
    modifier: Modifier = Modifier,
    highlightShape: Shape = RoundedCornerShape(20.dp),
) {
    val snapBehavior = rememberSnapFlingBehavior(listState)
    val selectedIndex by remember { derivedStateOf { listState.firstVisibleItemIndex } }
    val scope = rememberCoroutineScope()
    val lastIndex = items.lastIndex.coerceAtLeast(0)
    val currentIndex = selectedIndex.coerceIn(0, lastIndex)

    // 스크롤 위치로만 고르는 휠이라, 접근성에서는 값 조절 요소 하나로 보이게 한다(터치는 그대로)
    Box(
        modifier = modifier
            .height(itemHeight * 5)
            .clearAndSetSemantics {
                contentDescription = label
                stateDescription = items.getOrElse(currentIndex) { "" }
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = currentIndex.toFloat(),
                    range = 0f..lastIndex.toFloat(),
                    steps = (lastIndex - 1).coerceAtLeast(0),
                )
                setProgress { v ->
                    val target = v.roundToInt().coerceIn(0, lastIndex)
                    scope.launch { listState.scrollToItem(target) }
                    true
                }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .align(Alignment.Center)
                .clip(highlightShape)
                .background(BookiiBookiiTheme.colors.uiMainPale),
        )
        LazyColumn(state = listState, flingBehavior = snapBehavior, modifier = Modifier.fillMaxSize()) {
            items(count = 2) { Spacer(modifier = Modifier.height(itemHeight)) }
            itemsIndexed(items) { index, text ->
                val isSelected = index == selectedIndex
                Box(modifier = Modifier.fillMaxWidth().height(itemHeight), contentAlignment = Alignment.Center) {
                    Text(
                        text = text,
                        style = if (isSelected) BookiiBookiiTheme.typography.semibold18 else BookiiBookiiTheme.typography.regular18,
                        color = if (isSelected) BookiiBookiiTheme.colors.uiMain else BookiiBookiiTheme.colors.grey900,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            items(count = 2) { Spacer(modifier = Modifier.height(itemHeight)) }
        }
    }
}

private val previewProfile = UserProfileResDTO(
    userId = 1L,
    profileImageUrl = null,
    nickname = "부키",
    introduction = "매일 한 챕터씩 읽는 중입니다.",
    userBooks = emptyList(),
    bookReviewCount = 0,
    recentBookReviews = emptyList(),
    boomUpCount = 0,
    recentReceivedReviews = emptyList(),
)

@Preview(name = "프로필 수정 - 닉네임 사용가능", showBackground = true, widthDp = 412, heightDp = 900)
@Composable
private fun ProfileSettingScreenPreview() {
    BookiiBookiiTheme {
        ProfileSettingScreen(
            profile = previewProfile,
            nicknameCheckState = NicknameCheckState.Available("사용 가능한 닉네임이에요"),
        )
    }
}

@Preview(name = "프로필 수정 - 빈 상태", showBackground = true, widthDp = 412, heightDp = 900)
@Composable
private fun ProfileSettingScreenEmptyPreview() {
    BookiiBookiiTheme {
        ProfileSettingScreen()
    }
}
