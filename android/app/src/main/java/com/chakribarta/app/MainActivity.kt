package com.chakribarta.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.chakribarta.app.ui.FeedScreen
import com.chakribarta.app.ui.FeedViewModel
import com.chakribarta.app.ui.theme.ChakriBartaTheme

class MainActivity : ComponentActivity() {

    private val feedViewModel: FeedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChakriBartaTheme {
                FeedScreen(viewModel = feedViewModel)
            }
        }
    }
}
