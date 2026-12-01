package com.homecon.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.homecon.core.ui.state.SyncBadgeStatus

private data class SyncBadgeVisuals(
    val label: String,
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
            label = "Solo local",
            icon = Icons.Outlined.CloudOff,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SyncBadgeStatus.PENDING_SYNC -> SyncBadgeVisuals(
            label = "Pendiente",
            icon = Icons.Outlined.CloudQueue,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        SyncBadgeStatus.SYNCED -> SyncBadgeVisuals(
            label = "Sincronizado",
            icon = Icons.Outlined.CloudDone,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        SyncBadgeStatus.CONFLICT -> SyncBadgeVisuals(
            label = "Conflicto",
            icon = Icons.Outlined.WarningAmber,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        )
    }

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
                contentDescription = visuals.label,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = visuals.label,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
