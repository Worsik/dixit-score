package com.vibe.dixitscore.ui

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun <T> ReorderableLazyColumn(
    items: List<T>,
    onMove: (from: Int, to: Int) -> Unit,
    key: (item: T) -> Any,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    itemContent: @Composable LazyItemScope.(index: Int, item: T, isDragging: Boolean) -> Unit,
) {
    var draggingItemIndex by remember { mutableStateOf<Int?>(null) }
    var draggingItemOffset by remember { mutableStateOf(0f) }

    LazyColumn(
        state = listState,
        modifier = modifier.pointerInput(Unit) {
            coroutineScope {
                detectDragGesturesAfterLongPress(
                    onDragStart = { offset ->
                        listState.layoutInfo.visibleItemsInfo
                            .firstOrNull { offset.y.toInt() in it.offset..it.offset + it.size }
                            ?.also { 
                                draggingItemIndex = it.index
                            }
                    },
                    onDragEnd = { draggingItemIndex = null; draggingItemOffset = 0f },
                    onDragCancel = { draggingItemIndex = null; draggingItemOffset = 0f },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val currentIndex = draggingItemIndex ?: return@detectDragGesturesAfterLongPress
                        draggingItemOffset += dragAmount.y

                        val draggingItemInfo = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == currentIndex }
                        
                        val startOffset = draggingItemInfo?.offset?.toFloat() ?: 0f
                        val endOffset = startOffset + draggingItemOffset
                        val otherItem = listState.layoutInfo.visibleItemsInfo.find {
                            it.index != currentIndex && endOffset in it.offset.toFloat()..(it.offset + it.size).toFloat()
                        }

                        if (otherItem != null) {
                            val from = currentIndex
                            val to = otherItem.index
                            val displacement = (draggingItemInfo?.offset ?: 0) - otherItem.offset
                            draggingItemOffset += displacement
                            onMove(from, to)
                            draggingItemIndex = to
                        }
                        
                        launch {
                            listState.scrollBy(dragAmount.y)
                        }
                    }
                )
            }
        }
    ) {
        itemsIndexed(items, key = { _, item -> key(item) }) { index, item ->
            val isDragging = index == draggingItemIndex
            Column(
                modifier = Modifier
                    .graphicsLayer {
                        translationY = if (isDragging) draggingItemOffset else 0f
                        shadowElevation = if (isDragging) 8f else 0f
                    }
                    .zIndex(if (isDragging) 1f else 0f)
            ) {
                itemContent(index, item, isDragging)
            }
        }
    }
}
