package com.homecon.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.homecon.app.R
import java.util.Locale

enum class SyncBadgeStatus {
    LOCAL_ONLY,
    PENDING_SYNC,
    SYNCED,
    CONFLICT,
}

private data class SyncBadgeVisuals(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val containerColor: Color,
    val contentColor: Color,
)

@Composable
fun SyncStatusBadge(
    status: SyncBadgeStatus,
    modifier: Modifier = Modifier,
) {
    val visuals = when (status) {
        SyncBadgeStatus.LOCAL_ONLY -> SyncBadgeVisuals(
            labelRes = R.string.sync_local_only,
            icon = Icons.Outlined.CloudOff,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SyncBadgeStatus.PENDING_SYNC -> SyncBadgeVisuals(
            labelRes = R.string.sync_pending,
            icon = Icons.Outlined.CloudQueue,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        SyncBadgeStatus.SYNCED -> SyncBadgeVisuals(
            labelRes = R.string.sync_synced,
            icon = Icons.Outlined.CloudDone,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        SyncBadgeStatus.CONFLICT -> SyncBadgeVisuals(
            labelRes = R.string.sync_conflict,
            icon = Icons.Outlined.WarningAmber,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        )
    }

    val label = stringResource(visuals.labelRes)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = visuals.containerColor,
        contentColor = visuals.contentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = visuals.icon,
                contentDescription = label,
                modifier = Modifier.size(16.dp),
            )
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
) {
    val cardModifier = modifier
        .fillMaxWidth()
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)

    if (onClick != null) {
        ElevatedCard(onClick = onClick, modifier = cardModifier) {
            SummaryCardContent(title = title, value = value, subtitle = subtitle, icon = icon)
        }
    } else {
        ElevatedCard(modifier = cardModifier) {
            SummaryCardContent(title = title, value = value, subtitle = subtitle, icon = icon)
        }
    }
}

@Composable
private fun SummaryCardContent(
    title: String,
    value: String,
    subtitle: String?,
    icon: ImageVector?,
) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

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
            masterPane(Modifier.weight(0.42f).fillMaxHeight())
            VerticalDivider()
            val detailModifier = Modifier.weight(0.58f).fillMaxHeight()
            if (hasSelection) detailPane(detailModifier) else emptyDetailPane(detailModifier)
        }
    } else {
        if (hasSelection) detailPane(modifier.fillMaxSize()) else masterPane(modifier.fillMaxSize())
    }
}

@Composable
fun ErrorBannerCard(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.common_close))
            }
        }
    }
}

fun formatEuro(amount: Double): String =
    String.format(Locale.getDefault(), "%.2f €", amount)
