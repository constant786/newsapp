package com.chakribarta.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chakribarta.app.R
import com.chakribarta.app.ui.theme.AccentLavender
import com.chakribarta.app.ui.theme.CanvasCharcoal
import com.chakribarta.app.ui.theme.CardDark
import com.chakribarta.app.ui.theme.CardElevated
import com.chakribarta.app.ui.theme.LavenderBorder
import com.chakribarta.app.ui.theme.LavenderSurface
import com.chakribarta.app.ui.theme.SoftBorder
import com.chakribarta.app.ui.theme.TextMuted
import com.chakribarta.app.ui.theme.TextOffWhite

@Composable
internal fun ChakriBartaDrawerSheet(
    selectedFilter: FeedFilter,
    alertsEnabled: Boolean,
    alertsUpdating: Boolean,
    onToggleAlerts: (Boolean) -> Unit,
    onSelectCategory: (FeedFilter) -> Unit,
    onClose: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier
            .fillMaxWidth(0.84f)
            .widthIn(max = 320.dp),
        drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
        drawerContainerColor = CanvasCharcoal,
        drawerContentColor = TextOffWhite,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            DrawerHeader(onClose = onClose)

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = SoftBorder.copy(alpha = 0.55f))
            Spacer(modifier = Modifier.height(16.dp))

            JobAlertsDrawerCard(
                alertsEnabled = alertsEnabled,
                isUpdating = alertsUpdating,
                onToggleAlerts = onToggleAlerts
            )

            Spacer(modifier = Modifier.height(14.dp))

            BrowseByCategoryCard(
                selectedFilter = selectedFilter,
                onSelectCategory = onSelectCategory
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DrawerHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_app_launcher),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = TextOffWhite
            )
        }

        IconButton(onClick = onClose) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = stringResource(R.string.drawer_close),
                tint = TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun JobAlertsDrawerCard(
    alertsEnabled: Boolean,
    isUpdating: Boolean,
    onToggleAlerts: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardDark,
        border = BorderStroke(
            width = 1.dp,
            color = if (alertsEnabled) LavenderBorder else SoftBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (alertsEnabled) LavenderSurface else CardElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (alertsEnabled) {
                        Icons.Outlined.NotificationsActive
                    } else {
                        Icons.Outlined.NotificationsNone
                    },
                    contentDescription = null,
                    tint = if (alertsEnabled) AccentLavender else TextMuted,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.drawer_job_alerts_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextOffWhite
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.drawer_job_alerts_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Switch(
                checked = alertsEnabled,
                enabled = !isUpdating,
                onCheckedChange = onToggleAlerts,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CanvasCharcoal,
                    checkedTrackColor = AccentLavender,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = CardElevated,
                    uncheckedBorderColor = SoftBorder
                )
            )
        }
    }
}

@Composable
private fun BrowseByCategoryCard(
    selectedFilter: FeedFilter,
    onSelectCategory: (FeedFilter) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardDark,
        border = BorderStroke(1.dp, SoftBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Text(
                text = stringResource(R.string.drawer_browse_category_title),
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            FeedFilter.entries.forEach { filter ->
                val isSelected = filter == selectedFilter
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) LavenderSurface else CardDark,
                    border = if (isSelected) BorderStroke(1.dp, LavenderBorder) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectCategory(filter) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = iconForFilter(filter),
                            contentDescription = null,
                            tint = if (isSelected) AccentLavender else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(filter.labelRes),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSelected) TextOffWhite else TextMuted
                        )
                    }
                }
            }
        }
    }
}

private fun iconForFilter(filter: FeedFilter): ImageVector = when (filter) {
    FeedFilter.ALL -> Icons.Outlined.DynamicFeed
    FeedFilter.RECRUITMENT -> Icons.Outlined.WorkOutline
    FeedFilter.ADMIT_CARDS -> Icons.Outlined.Badge
    FeedFilter.EXAMS -> Icons.Outlined.EditNote
    FeedFilter.RESULTS -> Icons.Outlined.EmojiEvents
}
