package com.krishna.doit.ui.tasklist

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class ReorderableState(
    private val listState: LazyListState,
    private val scope: CoroutineScope,
    private val onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    private val onDragEnd: () -> Unit,
    private val itemCount: Int,
) {
    var draggingItemIndex by mutableStateOf<Int?>(null)
        private set
    var dragOffset by mutableFloatStateOf(0f)
        private set

    fun onDragStart(index: Int) {
        draggingItemIndex = index
        dragOffset = 0f
    }

    fun onDrag(delta: Float) {
        val currentIndex = draggingItemIndex ?: return
        dragOffset += delta

        val draggingItem = listState.layoutInfo.visibleItemsInfo
            .firstOrNull { it.index == currentIndex } ?: return

        val startOffset = draggingItem.offset + dragOffset
        val endOffset = startOffset + draggingItem.size

        val targetItem = listState.layoutInfo.visibleItemsInfo
            .filterNot { it.index == currentIndex }
            .firstOrNull { item ->
                val itemCenter = item.offset + item.size / 2f
                startOffset < itemCenter && itemCenter < endOffset
            }

        if (targetItem != null && targetItem.index < itemCount) {
            onMove(currentIndex, targetItem.index)
            dragOffset += draggingItem.offset - targetItem.offset
            draggingItemIndex = targetItem.index
        }
    }

    fun onDragEnd() {
        draggingItemIndex = null
        dragOffset = 0f
        onDragEnd.invoke()
    }

    fun modifier(index: Int): Modifier {
        val isDragging = draggingItemIndex == index
        return if (isDragging) {
            Modifier
                .zIndex(1f)
                .offset { IntOffset(0, dragOffset.roundToInt()) }
        } else {
            Modifier
        }
    }

    fun dragModifier(index: Int): Modifier {
        return Modifier.pointerInput(index) {
            detectDragGesturesAfterLongPress(
                onDragStart = { onDragStart(index) },
                onDrag = { change, offset ->
                    change.consume()
                    onDrag(offset.y)
                },
                onDragEnd = { onDragEnd() },
                onDragCancel = { onDragEnd() },
            )
        }
    }
}

@Composable
fun rememberReorderableState(
    listState: LazyListState,
    itemCount: Int,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    onDragEnd: () -> Unit,
): ReorderableState {
    val scope = rememberCoroutineScope()
    return remember(listState, itemCount) {
        ReorderableState(listState, scope, onMove, onDragEnd, itemCount)
    }
}
