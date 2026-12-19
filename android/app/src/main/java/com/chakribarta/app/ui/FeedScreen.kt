package com.chakribarta.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.chakribarta.app.R
import com.chakribarta.app.data.NoticeMapper
import com.chakribarta.app.data.NoticeType
import com.chakribarta.app.notifications.JobAlertsManager
import com.chakribarta.app.notifications.NotificationConfig
import com.chakribarta.app.ui.theme.AccentLavender
import com.chakribarta.app.ui.theme.CanvasCharcoal
import com.chakribarta.app.ui.theme.CardDark
import com.chakribarta.app.ui.theme.SoftBorder
import com.chakribarta.app.ui.theme.TextMuted
import com.chakribarta.app.ui.theme.TextOffWhite
import kotlinx.coroutines.launch

internal enum class FeedFilter(
    @StringRes val labelRes: Int,
    val noticeType: NoticeType?
) {
    ALL(R.string.filter_all, null),
    RECRUITMENT(R.string.filter_recruitment, NoticeType.RECRUITMENT),
    ADMIT_CARDS(R.string.filter_admit_cards, NoticeType.ADMIT_CARD),
    EXAMS(R.string.filter_exams, NoticeType.EXAM),
    RESULTS(R.string.filter_results, NoticeType.RESULT)
}

private data class JobAlertsUiController(
    val alertsEnabled: Boolean,
    val isUpdating: Boolean,
    val onToggle: (Boolean) -> Unit
)

@Composable
private fun rememberJobAlertsController(): JobAlertsUiController {
    val context = LocalContext.current
    val hasNotificationPermission = {
        !NotificationConfig.requiresRuntimePermission(Build.VERSION.SDK_INT) ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    var alertsEnabled by remember {
        mutableStateOf(JobAlertsManager.isEnabled(context) && hasNotificationPermission())
    }
    var isUpdating by remember { mutableStateOf(false) }

    val applySubscription: (Boolean) -> Unit = { targetEnabled ->
        isUpdating = true
        JobAlertsManager.setEnabled(context, targetEnabled) { ok ->
            if (ok) {
                alertsEnabled = targetEnabled
            } else {
                Toast.makeText(
                    context,
                    context.getString(R.string.alerts_update_failed),
                    Toast.LENGTH_SHORT
                ).show()
            }
            isUpdating = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            applySubscription(true)
        } else {
            alertsEnabled = false
            Toast.makeText(
                context,
                context.getString(R.string.alerts_permission_denied),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    return JobAlertsUiController(
        alertsEnabled = alertsEnabled,
        isUpdating = isUpdating,
        onToggle = { wantEnabled ->
            if (!wantEnabled) {
                applySubscription(false)
            } else if (hasNotificationPermission()) {
                applySubscription(true)
            } else {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(viewModel: FeedViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var selectedFilter by rememberSaveable { mutableStateOf(FeedFilter.ALL) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val alertsController = rememberJobAlertsController()

    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    val filteredNotices = if (selectedFilter.noticeType == null) {
        state.notices
    } else {
        state.notices.filter { it.type == selectedFilter.noticeType }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        drawerContent = {
            ChakriBartaDrawerSheet(
                selectedFilter = selectedFilter,
                alertsEnabled = alertsController.alertsEnabled,
                alertsUpdating = alertsController.isUpdating,
                onToggleAlerts = alertsController.onToggle,
                onSelectCategory = { filter ->
                    selectedFilter = filter
                    coroutineScope.launch { drawerState.close() }
                },
                onClose = {
                    coroutineScope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            containerColor = CanvasCharcoal,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CanvasCharcoal)
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = {
                                    coroutineScope.launch { drawerState.open() }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Menu,
                                    contentDescription = stringResource(R.string.drawer_open),
                                    tint = TextOffWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextOffWhite
                                )
                                Text(
                                    text = stringResource(R.string.app_tagline),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JobAlertsSwitch(
                                alertsEnabled = alertsController.alertsEnabled,
                                isUpdating = alertsController.isUpdating,
                                onToggle = alertsController.onToggle
                            )
                            IconButton(onClick = { viewModel.refresh() }) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = stringResource(R.string.refresh_button),
                                    tint = TextMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Compact filter chips mapped to existing NoticeType values
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(FeedFilter.entries) { filter ->
                            val isSelected = filter == selectedFilter
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) AccentLavender else CardDark,
                                border = BorderStroke(1.dp, if (isSelected) AccentLavender else SoftBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { selectedFilter = filter }
                            ) {
                                Text(
                                    text = stringResource(filter.labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) CanvasCharcoal else TextMuted,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = SoftBorder.copy(alpha = 0.55f))
                }
            },
            bottomBar = {
                Surface(
                    color = CanvasCharcoal,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        HorizontalDivider(color = SoftBorder.copy(alpha = 0.45f))
                        Text(
                            text = stringResource(R.string.independent_disclaimer),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        ) { innerPadding ->
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(CanvasCharcoal)
            ) {
                when {
                    state.isLoading -> {
                        LoadingState()
                    }

                    state.errorMessage != null && state.notices.isEmpty() -> {
                        ErrorState(onRetry = { viewModel.refresh() })
                    }

                    filteredNotices.isEmpty() -> {
                        EmptyState(
                            isFiltered = selectedFilter != FeedFilter.ALL,
                            onRefresh = { viewModel.refresh() }
                        )
                    }

                    else -> {
                        key(selectedFilter) {
                            val pagerState = rememberPagerState(pageCount = { filteredNotices.size })
                            val newestId = filteredNotices.firstOrNull()?.id
                            LaunchedEffect(newestId) {
                                if (newestId != null && pagerState.currentPage != 0) {
                                    pagerState.animateScrollToPage(0)
                                }
                            }

                            VerticalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                val notice = filteredNotices[page]
                                NoticeCard(
                                    notice = notice,
                                    position = page,
                                    totalCount = filteredNotices.size,
                                    onOpenOfficialUrl = { url ->
                                        if (NoticeMapper.isValidHttpUrl(url)) {
                                            runCatching {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                                context.startActivity(intent)
                                            }.onFailure {
                                                Toast.makeText(
                                                    context,
                                                    context.getString(R.string.invalid_url_toast),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        } else {
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.invalid_url_toast),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JobAlertsSwitch(
    alertsEnabled: Boolean,
    isUpdating: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(end = 2.dp)
    ) {
        Text(
            text = stringResource(R.string.alerts_label),
            style = MaterialTheme.typography.labelMedium,
            color = if (alertsEnabled) AccentLavender else TextMuted
        )
        Spacer(modifier = Modifier.width(4.dp))
        Switch(
            checked = alertsEnabled,
            enabled = !isUpdating,
            onCheckedChange = onToggle,
            modifier = Modifier.scale(0.8f),
            colors = SwitchDefaults.colors(
                checkedThumbColor = CanvasCharcoal,
                checkedTrackColor = AccentLavender,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = CardDark,
                uncheckedBorderColor = SoftBorder
            )
        )
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = AccentLavender)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.loading_message),
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun EmptyState(
    isFiltered: Boolean,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(if (isFiltered) R.string.empty_filter_title else R.string.empty_title),
            style = MaterialTheme.typography.titleLarge,
            color = TextOffWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(if (isFiltered) R.string.empty_filter_subtitle else R.string.empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onRefresh,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentLavender,
                contentColor = CanvasCharcoal
            )
        ) {
            Text(text = stringResource(R.string.refresh_button))
        }
    }
}

@Composable
private fun ErrorState(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.error_title),
            style = MaterialTheme.typography.titleLarge,
            color = TextOffWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.error_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentLavender,
                contentColor = CanvasCharcoal
            )
        ) {
            Text(text = stringResource(R.string.retry_button))
        }
    }
}
