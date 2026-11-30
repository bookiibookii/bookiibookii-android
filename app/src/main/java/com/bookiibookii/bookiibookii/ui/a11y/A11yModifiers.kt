package com.bookiibookii.bookiibookii.ui.a11y

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription

// 접근성 Modifier 도우미. 라벨 문구는 A11yLabels 상수를 넘긴다.
//
// 순서 주의: Compose 는 한 노드의 semantics 를 안쪽(체인 뒤)부터 모은다.
// a11yHidden() 을 .clickable 보다 앞(바깥)에 두면 클릭 동작까지 트리에서 빠지고,
// 뒤(안쪽)에 두면 클릭 동작은 남는다. 터치는 둘 다 그대로 동작한다.

/** 이 요소의 읽기 이름. 클릭 요소에 붙이면 안쪽 글자 대신 이 라벨을 읽는다. */
fun Modifier.a11yLabel(label: String): Modifier = semantics { contentDescription = label }

/** 이 요소와 안쪽 전부를 접근성 트리에서 뺀다(장식 · 바깥 어두운 영역 등). */
fun Modifier.a11yHidden(): Modifier = clearAndSetSemantics { }

/** [hidden] 일 때만 접근성 트리에서 뺀다. 오버레이가 열려 있는 동안 뒤 화면을 숨길 때 쓴다. */
fun Modifier.a11yHiddenIf(hidden: Boolean): Modifier = if (hidden) a11yHidden() else this

/** 화면 · 섹션 제목. */
fun Modifier.a11yHeading(): Modifier = semantics { heading() }

/** 시스템에 없는 상태 문구(A11yLabels 의 상태 문구). null 이면 붙이지 않는다. */
fun Modifier.a11yState(state: String?): Modifier =
    if (state == null) this else semantics { stateDescription = state }

/** 나타날 때 읽히는 영역(토스트 · 안내 배너). */
fun Modifier.a11yPolite(): Modifier = semantics { liveRegion = LiveRegionMode.Polite }

/** 드래그 · 스와이프로만 되는 조작을 대신할 접근성 동작. (라벨, 동작) 쌍을 넘긴다. */
fun Modifier.a11yActions(vararg actions: Pair<String, () -> Unit>): Modifier =
    semantics {
        customActions = actions.map { (label, action) ->
            CustomAccessibilityAction(label) { action(); true }
        }
    }
