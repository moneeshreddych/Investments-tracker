package com.android.finance.ui.components

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

@Composable
fun WheelPicker(
    modifier: Modifier = Modifier,
    items: List<String>,
    initialIndex: Int = 0,
    itemHeight: Dp = 48.dp,
    visibleItemsCount: Int = 3,
    onIndexChanged: (Int) -> Unit
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val itemHeightPx = with(LocalDensity.current) { itemHeight.toPx() }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { onIndexChanged(it) }
    }

    Box(
        modifier = modifier
            .height(itemHeight * visibleItemsCount)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        // Selection indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
        )

        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(vertical = itemHeight * (visibleItemsCount / 2)),
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(items) { index, item ->
                val offset = remember {
                    derivedStateOf {
                        val firstVisibleIndex = listState.firstVisibleItemIndex
                        val firstVisibleOffset = listState.firstVisibleItemScrollOffset
                        val currentItemOffset = (index - firstVisibleIndex) * itemHeightPx - firstVisibleOffset
                        currentItemOffset / itemHeightPx
                    }
                }

                Box(
                    modifier = Modifier
                        .height(itemHeight)
                        .fillMaxWidth()
                        .graphicsLayer {
                            val alphaValue = 1f - (abs(offset.value) * 0.4f).coerceIn(0f, 0.8f)
                            this.alpha = alphaValue
                            val scale = 1f - (abs(offset.value) * 0.1f).coerceIn(0f, 0.2f)
                            scaleX = scale
                            scaleY = scale
                            rotationX = offset.value * -30f
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = if (abs(offset.value) < 0.5f) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (abs(offset.value) < 0.5f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun WheelDatePicker(
    modifier: Modifier = Modifier,
    day: Int,
    month: Int,
    year: Int,
    onDateChanged: (Int, Int, Int) -> Unit
) {
    val days = remember { (1..31).map { it.toString().padStart(2, '0') } }
    val months = remember { (1..12).map { it.toString().padStart(2, '0') } }
    val years = remember { (2015..2035).map { it.toString() } }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WheelPicker(
            modifier = Modifier.weight(1f),
            items = days,
            initialIndex = (day - 1).coerceIn(0, 30),
            onIndexChanged = { onDateChanged(it + 1, month, year) }
        )
        WheelPicker(
            modifier = Modifier.weight(1f),
            items = months,
            initialIndex = (month - 1).coerceIn(0, 11),
            onIndexChanged = { onDateChanged(day, it + 1, year) }
        )
        WheelPicker(
            modifier = Modifier.weight(1.2f),
            items = years,
            initialIndex = (year - 2015).coerceIn(0, 20),
            onIndexChanged = { onDateChanged(day, month, it + 2015) }
        )
    }
}
