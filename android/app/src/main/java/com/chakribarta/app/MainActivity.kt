package com.chakribarta.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.chakribarta.app.notifications.JobAlertsManager
import com.chakribarta.app.notifications.NotificationConfig
import com.chakribarta.app.ui.FeedScreen
import com.chakribarta.app.ui.FeedViewModel
import com.chakribarta.app.ui.theme.ChakriBartaTheme

class MainActivity : ComponentActivity() {

    private val feedViewModel: FeedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        JobAlertsManager.ensureChannel(this)
        JobAlertsManager.logDebugTokenIfDebug()
        setContent {
            ChakriBartaTheme {
                FeedScreen(viewModel = feedViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val openedFromNotification =
            intent.getBooleanExtra(NotificationConfig.EXTRA_FROM_NOTIFICATION, false) ||
                intent.extras?.containsKey(NotificationConfig.DATA_KEY_NOTICE_ID) == true
        if (openedFromNotification) {
            feedViewModel.refresh()
        }
    }
}
