package de.dtonal.sprachgarten.core.ui.garden

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.ui.theme.GardenColors
import de.dtonal.sprachgarten.ui.theme.GardenTheme
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Own illustrations of the garden (doc-9), drawn in code so they follow the light and dark palette.
// All of them are decorative: screen readers skip them, the content is always given as text.

/** A sprout with two leaves, the picture for words in training. */
@Composable
fun Sprout(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    val colors = GardenTheme.colors
    Canvas(modifier = modifier.size(size)) { drawSprout(colors, unit = this.size.height / PLANT_GRID) }
}

/** A blossom on its stem, the picture for words that sit. */
@Composable
fun Blossom(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    val colors = GardenTheme.colors
    Canvas(modifier = modifier.size(size)) { drawBlossom(colors, unit = this.size.height / PLANT_GRID) }
}

/**
 * The garden bed of the start screen: a mound of soil with one plant per slot of [plants] (see
 * [bedPlants]). Without plants the bed shows the bare soil.
 */
@Composable
fun GardenBed(
    plants: BedPlants,
    modifier: Modifier = Modifier,
) {
    val colors = GardenTheme.colors
    Canvas(
        modifier =
            modifier
                .fillMaxWidth()
                .height(72.dp),
    ) {
        val soilTop = size.height - SOIL_HEIGHT.toPx()
        val mound =
            Path().apply {
                moveTo(0f, size.height)
                lineTo(0f, soilTop + 6.dp.toPx())
                quadraticTo(size.width / 2, soilTop - 6.dp.toPx(), size.width, soilTop + 6.dp.toPx())
                lineTo(size.width, size.height)
                close()
            }
        drawPath(mound, colors.soil)

        val count = plants.sprouts + plants.blossoms
        if (count == 0) return@Canvas
        val step = size.width / count
        // As high as the space above the soil allows, but no wider than a slot.
        val unit = minOf(soilTop - 2.dp.toPx(), step * 1.3f) / PLANT_GRID
        repeat(count) { index ->
            val centerX = step * (index + 0.5f)
            // Sit the plant on the curve of the mound.
            val t = centerX / size.width
            val groundY = soilTop + 6.dp.toPx() - 12.dp.toPx() * t * (1 - t) + 2.dp.toPx()
            translate(left = centerX - unit * PLANT_GRID / 2, top = groundY - unit * PLANT_GRID) {
                // Blossoms first, so the words that sit stand together on the left.
                if (index < plants.blossoms) drawBlossom(colors, unit) else drawSprout(colors, unit)
            }
        }
    }
}

private const val PLANT_GRID = 24f
private val SOIL_HEIGHT = 18.dp

/** A sprout in a box of [PLANT_GRID] × [PLANT_GRID] units, standing on the bottom edge. */
private fun DrawScope.drawSprout(
    colors: GardenColors,
    unit: Float,
) {
    drawStem(colors.leaf, unit, top = 11f)
    drawPath(
        leaf(unit, 12f, 15f, 8f, 15.5f, 4f, 13f, 3.5f, 8f, 8f, 7.5f, 11.5f, 10.5f),
        colors.youngLeaf,
    )
    drawPath(
        leaf(unit, 12f, 12f, 12.5f, 7f, 16f, 3.5f, 21f, 4f, 20.5f, 9f, 17f, 12.5f),
        colors.leaf,
    )
}

/** A blossom with five petals in a box of [PLANT_GRID] × [PLANT_GRID] units. */
private fun DrawScope.drawBlossom(
    colors: GardenColors,
    unit: Float,
) {
    drawStem(colors.leaf, unit, top = 9f)
    drawPath(
        leaf(unit, 12f, 19f, 9f, 19f, 6.5f, 17f, 6f, 14f, 9f, 14f, 11.5f, 16f),
        colors.youngLeaf,
    )
    val center = Offset(12f * unit, 8f * unit)
    repeat(PETALS) { petal ->
        val angle = 2 * PI * petal / PETALS - PI / 2
        val offset = Offset((cos(angle) * 3.6 * unit).toFloat(), (sin(angle) * 3.6 * unit).toFloat())
        drawCircle(colors.blossom, radius = 3.2f * unit, center = center + offset)
    }
    drawCircle(colors.blossomHeart, radius = 2.4f * unit, center = center)
}

private const val PETALS = 5

private fun DrawScope.drawStem(
    color: Color,
    unit: Float,
    top: Float,
) {
    drawLine(
        color = color,
        start = Offset(12f * unit, 23f * unit),
        end = Offset(12f * unit, top * unit),
        strokeWidth = 1.8f * unit,
        cap = StrokeCap.Round,
    )
}

/**
 * A leaf from the base point over two cubic curves and back. The coordinates are grid units:
 * base, then control points and tip of the outer curve, then the control points back to the base.
 */
@Suppress("LongParameterList")
private fun leaf(
    unit: Float,
    baseX: Float,
    baseY: Float,
    c1x: Float,
    c1y: Float,
    c2x: Float,
    c2y: Float,
    tipX: Float,
    tipY: Float,
    c3x: Float,
    c3y: Float,
    c4x: Float,
    c4y: Float,
): Path =
    Path().apply {
        moveTo(baseX * unit, baseY * unit)
        cubicTo(c1x * unit, c1y * unit, c2x * unit, c2y * unit, tipX * unit, tipY * unit)
        cubicTo(c3x * unit, c3y * unit, c4x * unit, c4y * unit, baseX * unit, baseY * unit)
        close()
    }

@Preview(showBackground = true)
@Composable
private fun GardenBedPreview() {
    SprachgartenTheme {
        GardenBed(plants = bedPlants(inTraining = 42, mastered = 17))
    }
}
