/*
 * Copyright (C) 2025-2026 AxionOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.axion.axpcmode.activities

import androidx.compose.ui.graphics.graphicsLayer
import android.graphics.PathMeasure
import android.os.Bundle
import android.os.UserHandle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path as ComposePath
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.android.axion.axpcmode.services.NotificationManagerHelper
import com.android.axion.axpcmode.services.TaskbarService
import com.android.axion.axpcmode.ui.PcModeLauncherScreen
import com.android.axion.axpcmode.ui.PcModeLauncherViewModel
import com.android.axion.axpcmode.ui.theme.AxPcModeTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.delay

@AndroidEntryPoint(ComponentActivity::class)
class PcModeLauncherActivity : Hilt_PcModeLauncherActivity() {

    @Inject lateinit var viewModel: PcModeLauncherViewModel



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    viewModel.closeWallpaperSettingsIfOpen()
                }
            },
        )

        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemBars()

        val pcModeEnabled = Settings.Secure.getIntForUser(
            contentResolver, "ax_pc_mode", 0, UserHandle.USER_CURRENT) == 1
        if (!pcModeEnabled) {
            finish()
            return
        }



        TaskbarService.start(this)

        setContent {
            AxPcModeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    PcModeIntroAnimation(viewModel)
                }
            }
        }
    }

    @Composable
    private fun PcModeIntroAnimation(viewModel: PcModeLauncherViewModel) {

        val progress = remember { Animatable(0f) }
        var showContent by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            delay(100)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 580, easing = FastOutSlowInEasing),
            )
            delay(80)
            showContent = true
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black))

            if (!showContent) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    FluidWordmark(progress = progress.value, modifier = Modifier.size(200.dp))
                }
            }

            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn(animationSpec = tween(600)),
                modifier = Modifier.fillMaxSize(),
            ) {
                PcModeLauncherScreen(viewModel)
            }
        }
    }

    @Composable
    private fun FluidWordmark(progress: Float, modifier: Modifier, alpha: Float = 1f) {
        Box(modifier, contentAlignment = Alignment.Center) {
            androidx.compose.material3.Text(
                "FluidOS",
                color = Color.White.copy(alpha = (alpha * progress).coerceIn(0f, 1f)),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                modifier = Modifier.graphicsLayer {
                    scaleX = .9f + progress * .1f
                    scaleY = scaleX
                    translationY = (1f - progress) * 16.dp.toPx()
                },
            )
        }
    }

    override fun onResume() {
        super.onResume()
        window.decorView.post { hideSystemBars() }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    private fun hideSystemBars() {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onDestroy() {
        super.onDestroy()

        if (isFinishing) {
            stopService(android.content.Intent(this, TaskbarService::class.java))
            Settings.Secure.putInt(contentResolver, "ax_pc_mode", 0)
        }
    }
}
