package de.dtonal.sprachgarten.core.ui.training

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.core.model.AnswerResult
import de.dtonal.sprachgarten.core.ui.garden.Blossom
import de.dtonal.sprachgarten.core.ui.garden.Sprout
import de.dtonal.sprachgarten.ui.theme.GardenTheme
import kotlin.math.PI
import kotlin.math.sin

/** A restored answer is already visible. Never replay it on rotation. */
@Composable
private fun rememberProgress(duration: Int): State<Float> {
    val played = rememberSaveable { mutableStateOf(false) }
    val motion = remember { Animatable(if (played.value) 1f else 0f) }
    LaunchedEffect(motion) {
        if (!played.value) {
            played.value = true
            motion.animateTo(1f, tween(duration, easing = LinearEasing))
        }
    }
    return motion.asState()
}

@Composable
internal fun GardenFeedback(
    feedback: Feedback,
    enabled: Boolean,
    title: @Composable () -> Unit,
) {
    val result = feedback.grade.result.takeIf { enabled }
    val decoration =
        when (result) {
            AnswerResult.NEAR_MISS -> {
                val motion = rememberProgress(650)
                val color = GardenTheme.colors.blossomHeart
                Modifier.drawBehind {
                    drawRoundRect(color.copy(alpha = 0.32f * sin(PI * motion.value).toFloat().coerceAtLeast(0f)))
                }
            }

            AnswerResult.WRONG -> {
                val motion = rememberProgress(340)
                Modifier.graphicsLayer {
                    translationX = 5.dp.toPx() * sin(4 * PI * motion.value).toFloat() * (1f - motion.value)
                }
            }

            else -> {
                Modifier
            }
        }
    Row(modifier = decoration, verticalAlignment = Alignment.CenterVertically) {
        if (result == AnswerResult.CORRECT) {
            val motion = rememberProgress(if (feedback.bloom) 760 else 420)
            Box {
                Sprout(
                    modifier =
                        Modifier.graphicsLayer {
                            val growth = (motion.value * 1.8f).coerceAtMost(1f)
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            scaleX = growth
                            scaleY = growth
                            alpha = if (feedback.bloom) 1f - motion.value else 1f
                        },
                    size = 36.dp,
                )
                if (feedback.bloom) {
                    Blossom(
                        modifier =
                            Modifier.graphicsLayer {
                                val opening = ((motion.value - 0.3f) / 0.7f).coerceIn(0f, 1f)
                                transformOrigin = TransformOrigin(0.5f, 1f)
                                scaleX = opening
                                scaleY = opening
                            },
                        size = 36.dp,
                    )
                }
            }
        }
        title()
    }
}

@Composable
internal fun FallingPetals() {
    val motion = rememberProgress(1750)
    val colors = GardenTheme.colors
    Canvas(Modifier.fillMaxSize()) {
        repeat(24) { i ->
            val t = (motion.value * 1.4f - (i % 5) * 0.1f).coerceIn(0f, 1f)
            if (t <= 0f || t >= 1f) return@repeat
            val x = size.width * ((i * 17 % 24) + 0.5f) / 24 + 14.dp.toPx() * sin(i + t * 9f)
            val y = size.height * t * t
            val center = Offset(x, y)
            val color = if (i % 3 == 0) colors.blossomHeart else colors.blossom
            rotate(i * 47f + t * 260f, center) {
                drawOval(
                    color.copy(alpha = 0.65f * (1f - t * t)),
                    topLeft = center - Offset(4.dp.toPx(), 7.dp.toPx()),
                    size = Size(8.dp.toPx(), 14.dp.toPx()),
                )
            }
        }
    }
}
