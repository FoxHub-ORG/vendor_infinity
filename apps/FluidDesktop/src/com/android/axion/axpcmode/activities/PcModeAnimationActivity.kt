package com.android.axion.axpcmode.activities

import androidx.compose.ui.graphics.graphicsLayer
import android.graphics.PathMeasure
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
import com.android.axion.axpcmode.ui.theme.AxPcModeTheme
import kotlinx.coroutines.delay

class PcModeAnimationActivity : ComponentActivity() {

    companion object {
        private const val TAG = "PcModeAnimationActivity"
        const val EXTRA_EXIT_PC_MODE = "exit_pc_mode"
    }

    private var shouldExitPcMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        shouldExitPcMode = intent?.getBooleanExtra(EXTRA_EXIT_PC_MODE, false) == true
        enableEdgeToEdge()

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {}
            },
        )

        WindowCompat.setDecorFitsSystemWindows(window, false)

        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        setContent { AxPcModeTheme { PcModeExitAnimation(onExitComplete = { onAnimationComplete() }) } }
    }

    private fun onAnimationComplete() {
        if (shouldExitPcMode) {
            Settings.Secure.putInt(contentResolver, "ax_pc_mode", 0)
        }
        if (shouldExitPcMode) {
            startActivity(android.content.Intent(android.content.Intent.ACTION_MAIN)
                .addCategory(android.content.Intent.CATEGORY_HOME)
                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        finishAffinity()
    }

    @Composable
    private fun PcModeExitAnimation(onExitComplete: () -> Unit) {

        val overlayAlpha = remember { Animatable(0f) }
        val traceProgress = remember { Animatable(1f) }

        LaunchedEffect(Unit) {
            overlayAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500, easing = LinearEasing),
            )

            delay(200)

            traceProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
            )
            onExitComplete()
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier =
                    Modifier.fillMaxSize().background(Color.Black.copy(alpha = overlayAlpha.value))
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (overlayAlpha.value > 0f) {
                    FluidWordmark(
                        progress = traceProgress.value,
                        modifier = Modifier.size(200.dp),
                        alpha = overlayAlpha.value,
                    )
                }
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

}
