package com.homecon.core.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AdaptiveMasterDetailPane(
    isExpandedScreen: Boolean,
    hasSelection: Boolean,
    masterPane: @Composable (Modifier) -> Unit,
    detailPane: @Composable (Modifier) -> Unit,
    emptyDetailPane: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isExpandedScreen) {
        Row(modifier = modifier.fillMaxSize()) {
            masterPane(
                Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
            )
            VerticalDivider()
            val detailModifier = Modifier
                .weight(0.58f)
                .fillMaxHeight()
            if (hasSelection) {
                detailPane(detailModifier)
            } else {
                emptyDetailPane(detailModifier)
            }
        }
    } else {
        if (hasSelection) {
            detailPane(modifier.fillMaxSize())
        } else {
            masterPane(modifier.fillMaxSize())
        }
    }
}
