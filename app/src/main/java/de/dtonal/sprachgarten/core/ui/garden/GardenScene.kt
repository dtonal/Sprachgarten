package de.dtonal.sprachgarten.core.ui.garden

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.clearAndSetSemantics
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

// The cottage garden of the garden view (SG-109, doc-9 section 7), drawn in code like the other
// pictures of the app. It is decorative: screen readers skip it, the counts stand next to it as text.
// The garden has its own colours for sky, lawn and plants; in the dark theme it is dimmed a little.

/**
 * The garden of [view]. The plants new since the last visit grow out each time [visit] changes.
 * With [motion] off the garden stands finished and still: no growing, no flying.
 * [visit] 0 means loaded ahead and not opened yet.
 */
@Composable
fun GardenScene(
    view: GardenView,
    visit: Int,
    motion: Boolean,
    modifier: Modifier = Modifier,
) {
    // Before the first opening (visit 0) the new plants wait unseen, then they grow out.
    val growth = remember(visit) { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(visit, motion) {
        when {
            !motion -> growth.snapTo(1f)
            visit > 0 -> growth.animateTo(1f, tween(durationMillis = GROWTH_MILLIS, easing = LinearEasing))
        }
    }
    val items = remember(view) { sceneItems(view) }
    val newOrder =
        remember(view) {
            view.plants.filter { it.key in view.newPlants }.withIndex().associate {
                it.value.key to
                    it.index
            }
        }
    val dim = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Box(modifier = modifier.clearAndSetSemantics {}) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scene = SceneFrame(size)
            drawBackground(scene, view)
            val progress = growth.value
            items.forEach { item ->
                when (item) {
                    is SceneItem.Plant -> {
                        val order = newOrder[item.plant.key]
                        val grown = if (order == null) 1f else stagedGrowth(progress, order, newOrder.size)
                        if (grown > 0f) drawPlant(scene, item.plant, view.season, grown)
                    }

                    is SceneItem.Place -> {
                        drawMilestone(scene, item.milestone)
                    }

                    is SceneItem.Visitor -> {
                        drawGuest(scene, item.guest)
                    }
                }
            }
            drawLight(view.timeOfDay, dim)
        }
        if (view.timeOfDay == TimeOfDay.NIGHT || view.trainedToday) {
            Creatures(view, motion)
        }
    }
}

private const val GROWTH_MILLIS = 1800

/** New plants grow one after the other within the first part of the animation, each eased out. */
private fun stagedGrowth(
    progress: Float,
    order: Int,
    count: Int,
): Float {
    val start = if (count <= 1) 0f else 0.6f * order / (count - 1)
    val local = ((progress - start) / 0.4f).coerceIn(0f, 1f)
    val inverse = 1f - local
    return 1f - inverse * inverse * inverse
}

/** Size and layout of the drawn garden. */
private class SceneFrame(
    val size: Size,
) {
    val width = size.width
    val horizon = size.height * 0.22f

    /** One hundredth of the width at the front edge, or less on a wide garden. */
    val unit = min(size.width, size.height * 0.8f) / 100f

    fun x(x: Float) = x * width

    fun groundY(depth: Float) = horizon + depth * (size.height - horizon) * 0.97f + unit

    /** Plants at the back look smaller. */
    fun perspective(depth: Float) = 0.5f + 0.5f * depth
}

private sealed interface SceneItem {
    val depth: Float

    data class Plant(
        val plant: GardenPlant,
    ) : SceneItem {
        override val depth get() = plant.depth
    }

    data class Place(
        val milestone: Milestone,
        override val depth: Float,
    ) : SceneItem

    data class Visitor(
        val guest: GardenGuest,
        override val depth: Float,
    ) : SceneItem
}

/** Plants, places and the guest, back to front. The wall is part of the background. */
private fun sceneItems(view: GardenView): List<SceneItem> =
    buildList {
        view.plants.forEach { add(SceneItem.Plant(it)) }
        view.milestones.forEach { milestone ->
            MILESTONE_AREAS[milestone]?.let { add(SceneItem.Place(milestone, it.depth + it.halfDepth * 0.3f)) }
        }
        if (view.guest == GardenGuest.HEDGEHOG) add(SceneItem.Visitor(GardenGuest.HEDGEHOG, HEDGEHOG_DEPTH))
    }.sortedBy { it.depth }

private const val HEDGEHOG_X = 0.34f
private const val HEDGEHOG_DEPTH = 0.95f

// --- Background: sky, hills, lawn, wall ---------------------------------------------------------

private class Sky(
    val top: Color,
    val bottom: Color,
    val light: Color,
    val lightX: Float,
    val lightY: Float,
    val lightRadius: Float,
)

private fun skyOf(time: TimeOfDay) =
    when (time) {
        TimeOfDay.MORNING -> Sky(Color(0xFFF5DCC0), Color(0xFFFBEBD8), Color(0xFFF6B25A), 0.14f, 0.72f, 5f)
        TimeOfDay.DAY -> Sky(Color(0xFFA9D4EE), Color(0xFFE3F1F8), Color(0xFFF7D24A), 0.80f, 0.30f, 5.5f)
        TimeOfDay.EVENING -> Sky(Color(0xFFE99A78), Color(0xFFF6D3B0), Color(0xFFE8663A), 0.86f, 0.74f, 6.5f)
        TimeOfDay.NIGHT -> Sky(Color(0xFF1A2540), Color(0xFF34466A), Color(0xFFF1EBD0), 0.80f, 0.32f, 4f)
    }

private fun DrawScope.drawBackground(
    scene: SceneFrame,
    view: GardenView,
) {
    val u = scene.unit
    val sky = skyOf(view.timeOfDay)
    drawRect(
        Brush.verticalGradient(listOf(sky.top, sky.bottom), endY = scene.horizon),
        size =
            Size(
                size.width,
                scene.horizon + u,
            ),
    )
    if (view.timeOfDay == TimeOfDay.NIGHT) {
        repeat(STARS) { i ->
            val center =
                Offset(
                    unit(view.seed, 11, i, 0) * size.width,
                    unit(view.seed, 11, i, 1) * scene.horizon * 0.85f,
                )
            drawCircle(Color(0xFFFFF8DC), radius = u * (0.25f + 0.3f * unit(view.seed, 11, i, 2)), center = center)
        }
    }
    val lightCenter = Offset(sky.lightX * size.width, sky.lightY * scene.horizon)
    if (view.timeOfDay != TimeOfDay.NIGHT) {
        drawCircle(Color.White.copy(alpha = 0.22f), radius = sky.lightRadius * u * 1.7f, center = lightCenter)
    }
    drawCircle(sky.light, radius = sky.lightRadius * u, center = lightCenter)
    if (view.timeOfDay == TimeOfDay.NIGHT) {
        // A crescent: the sky covers part of the moon.
        drawCircle(sky.top, radius = sky.lightRadius * u, center = lightCenter + Offset(u * 1.8f, -u * 0.9f))
    }

    // Hills behind the garden.
    drawOval(
        HILL_FAR,
        topLeft = Offset(-size.width * 0.2f, scene.horizon - u * 9f),
        size =
            Size(
                size.width * 0.8f,
                u * 22f,
            ),
    )
    drawOval(
        HILL_NEAR,
        topLeft = Offset(size.width * 0.35f, scene.horizon - u * 7f),
        size =
            Size(
                size.width * 0.9f,
                u * 20f,
            ),
    )

    val lawn = lawnOf(view.season)
    drawRect(lawn, topLeft = Offset(0f, scene.horizon), size = Size(size.width, size.height - scene.horizon))
    repeat(LAWN_SPOTS) { i ->
        val depth = unit(view.seed, 12, i, 1)
        val width = u * (3f + 6f * unit(view.seed, 12, i, 2)) * scene.perspective(depth)
        drawOval(
            LAWN_SPOT,
            topLeft = Offset(unit(view.seed, 12, i, 0) * size.width, scene.groundY(depth)),
            size = Size(width, width * 0.32f),
        )
    }
    if (view.season == Season.WINTER) {
        repeat(FROST_DOTS) { i ->
            val depth = unit(view.seed, 13, i, 1)
            drawCircle(
                Color.White.copy(alpha = 0.55f),
                radius = u * 0.35f * scene.perspective(depth),
                center = Offset(unit(view.seed, 13, i, 0) * size.width, scene.groundY(depth)),
            )
        }
    }
    if (Milestone.WALL in view.milestones) drawWall(scene, view)
}

private fun lawnOf(season: Season) =
    when (season) {
        Season.SPRING -> Color(0xFF9CC867)
        Season.SUMMER -> Color(0xFF93BE62)
        Season.AUTUMN -> Color(0xFFA2B861)
        Season.WINTER -> Color(0xFF9DB27A)
    }

private const val STARS = 34
private const val LAWN_SPOTS = 28
private const val FROST_DOTS = 60
private val HILL_FAR = Color(0xFF86B260)
private val HILL_NEAR = Color(0xFF6E9E4B)
private val LAWN_SPOT = Color(0xFF82AD54)
private val STONE = Color(0xFFB8B0A2)
private val STONE_TOP = Color(0xFFA39B8D)
private val STONE_JOINT = Color(0xFF8E8678)
private val IVY = Color(0xFF4E7A3A)
private val IVY_LIGHT = Color(0xFF6A9A4A)

/** The stone wall with ivy along the back of the garden (1000 words). */
private fun DrawScope.drawWall(
    scene: SceneFrame,
    view: GardenView,
) {
    val u = scene.unit
    val top = scene.horizon - u * 4.5f
    val bottom = scene.horizon + u * 1.5f
    drawRect(STONE, topLeft = Offset(0f, top), size = Size(size.width, bottom - top))
    drawRect(STONE_TOP, topLeft = Offset(0f, top - u * 1.2f), size = Size(size.width, u * 1.6f))
    val rowHeight = (bottom - top) / 3f
    repeat(3) { row ->
        val y = top + rowHeight * (row + 1)
        if (row < 2) drawLine(STONE_JOINT, Offset(0f, y), Offset(size.width, y), strokeWidth = u * 0.25f)
        var x = if (row % 2 == 0) 0f else u * 3f
        while (x < size.width) {
            drawLine(STONE_JOINT, Offset(x, y - rowHeight), Offset(x, y), strokeWidth = u * 0.25f)
            x += u * 6f
        }
    }
    repeat(IVY_CLUSTERS) { i ->
        val cx = unit(view.seed, 14, i, 0) * size.width
        val leaves = 4 + (unit(view.seed, 14, i, 1) * 5).toInt()
        repeat(leaves) { leaf ->
            val dx = (unit(view.seed, 15, i, leaf) - 0.5f) * u * 5f
            val dy = unit(view.seed, 16, i, leaf) * (bottom - top + u)
            drawCircle(
                if (leaf % 3 ==
                    0
                ) {
                    IVY_LIGHT
                } else {
                    IVY
                },
                radius = u * 0.9f,
                center = Offset(cx + dx, top - u * 0.6f + dy),
            )
        }
    }
    if (view.guest == GardenGuest.CAT) drawCat(Offset(size.width * 0.27f, top - u * 1.2f), u)
}

private const val IVY_CLUSTERS = 9

// --- Light over the garden ----------------------------------------------------------------------

private fun DrawScope.drawLight(
    time: TimeOfDay,
    dim: Boolean,
) {
    // Over the whole picture, so trees reaching into the sky lie in the same light.
    val overlay =
        when (time) {
            TimeOfDay.MORNING -> Color(0x14FFC896)
            TimeOfDay.DAY -> Color.Transparent
            TimeOfDay.EVENING -> Color(0x1FF0783C)
            TimeOfDay.NIGHT -> Color(0x73121C3A)
        }
    drawRect(overlay)
    if (dim) drawRect(Color(0x1F000000))
}

// --- Plants -------------------------------------------------------------------------------------

private val TRUNK = Color(0xFF6B4E36)
private val BIRCH_BARK = Color(0xFFF2EFE6)
private val BIRCH_MARK = Color(0xFF3A3A36)
private val STEM = Color(0xFF4E8A3E)
private val BUD_GREEN = Color(0xFF6A9E48)

/** Draws [plant] standing on its ground point, [grown] from 0 (not yet) to 1 (full size). */
private fun DrawScope.drawPlant(
    scene: SceneFrame,
    plant: GardenPlant,
    season: Season,
    grown: Float,
) {
    // Flowers and buds are drawn a little larger than true to the trees, so they read as flowers.
    val small = if (plant.tier == PlantTier.FLOWER || plant.tier == PlantTier.BUD) 1.4f else 1f
    val scale = scene.unit * scene.perspective(plant.depth) * plant.scale * small * grown
    val mirror = if (plant.mirrored) -1f else 1f
    withTransform({
        translate(scene.x(plant.x), scene.groundY(plant.depth))
        scale(scale * mirror, scale, pivot = Offset.Zero)
    }) {
        // From here on one unit is one hundredth of the front width; y goes up into the negative.
        drawShadow(plant.tier)
        when (plant.tier) {
            PlantTier.BIG_TREE -> drawBigTree(BigTreeSpecies.entries[plant.variant], season)
            PlantTier.FRUIT_TREE -> drawFruitTree(FruitTreeSpecies.entries[plant.variant], season)
            PlantTier.BUSH -> drawBush(BushSpecies.entries[plant.variant], season)
            PlantTier.FLOWER -> drawFlower(plant.variant)
            PlantTier.BUD -> drawBud(plant.variant)
        }
    }
}

private fun DrawScope.drawShadow(tier: PlantTier) {
    val width =
        when (tier) {
            PlantTier.BIG_TREE -> 22f
            PlantTier.FRUIT_TREE -> 16f
            PlantTier.BUSH -> 12f
            PlantTier.FLOWER, PlantTier.BUD -> 0f
        }
    if (width >
        0f
    ) {
        drawOval(Color(0x22000000), topLeft = Offset(-width / 2, -width * 0.08f), size = Size(width, width * 0.16f))
    }
}

private fun DrawScope.trunk(
    top: Float,
    width: Float,
    color: Color = TRUNK,
) {
    drawRect(color, topLeft = Offset(-width / 2, top), size = Size(width, -top))
}

private class TreeColors(
    val leaf: Color,
    val autumn: Color,
)

private fun bigTreeColors(species: BigTreeSpecies) =
    when (species) {
        BigTreeSpecies.OAK -> TreeColors(Color(0xFF3F7A3A), Color(0xFFA9772F))
        BigTreeSpecies.CHESTNUT -> TreeColors(Color(0xFF3C7238), Color(0xFFB8692E))
        BigTreeSpecies.COPPER_BEECH -> TreeColors(Color(0xFF7A3A44), Color(0xFF8A4A2E))
        BigTreeSpecies.LINDEN -> TreeColors(Color(0xFF4F8E3E), Color(0xFFD1A23A))
        BigTreeSpecies.BIRCH -> TreeColors(Color(0xFF7FB35A), Color(0xFFE0B83A))
        BigTreeSpecies.WEEPING_WILLOW -> TreeColors(Color(0xFF8DB55A), Color(0xFFC9B44A))
        BigTreeSpecies.FIR -> TreeColors(Color(0xFF2E5E3A), Color(0xFF2E5E3A))
    }

private fun leafOf(
    colors: TreeColors,
    evergreen: Boolean,
    season: Season,
) = if (season == Season.AUTUMN && !evergreen) colors.autumn else colors.leaf

private fun shade(color: Color) = Color(color.red * 0.82f, color.green * 0.82f, color.blue * 0.82f, color.alpha)

private fun DrawScope.drawBigTree(
    species: BigTreeSpecies,
    season: Season,
) {
    val leaf = leafOf(bigTreeColors(species), species.evergreen, season)
    val dark = shade(leaf)
    when (species.shape) {
        BigTreeShape.BROAD -> {
            trunk(top = -15f, width = 3.2f)
            drawCircle(dark, 10f, Offset(0f, -23f))
            drawCircle(dark, 8f, Offset(-9f, -20f))
            drawCircle(dark, 8f, Offset(9f, -20f))
            drawCircle(leaf, 9.5f, Offset(0f, -28f))
            drawCircle(leaf, 7.5f, Offset(-7f, -31f))
            drawCircle(leaf, 7f, Offset(7f, -32f))
            drawCircle(leaf, 6.5f, Offset(-10f, -24f))
            drawCircle(leaf, 6.5f, Offset(10f, -25f))
            if (species == BigTreeSpecies.CHESTNUT && season == Season.SPRING) {
                // White candles of blossom.
                CANDLES.forEach {
                    drawOval(
                        Color(0xFFFFF6EC),
                        topLeft = it - Offset(0.7f, 1.6f),
                        size = Size(1.4f, 3.2f),
                    )
                }
            }
        }

        BigTreeShape.OVAL -> {
            trunk(top = -14f, width = 2.8f)
            drawOval(dark, topLeft = Offset(-9.5f, -42f), size = Size(19f, 31f))
            drawOval(leaf, topLeft = Offset(-8.5f, -44f), size = Size(16.5f, 29f))
        }

        BigTreeShape.BIRCH -> {
            trunk(top = -36f, width = 1.8f, color = BIRCH_BARK)
            for (y in listOf(-5f, -11f, -17f, -24f, -30f)) {
                drawLine(BIRCH_MARK, Offset(-0.9f, y), Offset(0.3f, y - 0.4f), strokeWidth = 0.6f)
            }
            BIRCH_CROWN.forEach { (center, radius) -> drawCircle(leaf.copy(alpha = 0.92f), radius, center) }
        }

        BigTreeShape.CONIFER -> {
            trunk(top = -6f, width = 2.4f)
            spruceLayer(leaf, dark, base = -5f, halfWidth = 11f, height = 16f)
            spruceLayer(leaf, dark, base = -15f, halfWidth = 8.5f, height = 14f)
            spruceLayer(leaf, dark, base = -25f, halfWidth = 6f, height = 14f)
        }

        BigTreeShape.WEEPING -> {
            trunk(top = -18f, width = 3f)
            drawCircle(leaf, 11.5f, Offset(0f, -27f))
            var x = -12f
            while (x <= 12f) {
                val top = -27f - sqrt((132f - x * x).coerceAtLeast(0f)) * 0.5f
                drawLine(
                    dark,
                    Offset(x, top),
                    Offset(x * 1.12f, -6f + abs(x) * 0.3f),
                    strokeWidth = 1.7f,
                    cap = StrokeCap.Round,
                )
                x += 2.4f
            }
        }
    }
}

private val CANDLES =
    listOf(Offset(-6f, -31f), Offset(4f, -34f), Offset(-10f, -24f), Offset(9f, -26f), Offset(0f, -25f))

private val BIRCH_CROWN =
    listOf(
        Offset(-5f, -31f) to 5f,
        Offset(4f, -34f) to 5f,
        Offset(0f, -39f) to 4.5f,
        Offset(-3.5f, -24f) to 4.5f,
        Offset(5f, -26f) to 4.5f,
        Offset(-7.5f, -36f) to 3.5f,
    )

private fun DrawScope.spruceLayer(
    leaf: Color,
    dark: Color,
    base: Float,
    halfWidth: Float,
    height: Float,
) {
    val path =
        Path().apply {
            moveTo(-halfWidth, base)
            lineTo(0f, base - height)
            lineTo(halfWidth, base)
            close()
        }
    drawPath(path, leaf)
    drawLine(dark, Offset(-halfWidth, base), Offset(halfWidth, base), strokeWidth = 1f)
}

private class FruitColors(
    val leaf: Color,
    val autumn: Color,
    val fruit: Color,
    val blossom: Color,
)

private fun fruitColors(species: FruitTreeSpecies) =
    when (species) {
        FruitTreeSpecies.APPLE -> {
            FruitColors(
                Color(0xFF5C9A44),
                Color(0xFFC18A3A),
                Color(0xFFD9402E),
                Color(0xFFF8D7E3),
            )
        }

        FruitTreeSpecies.QUINCE -> {
            FruitColors(
                Color(0xFF7AA24E),
                Color(0xFFD8B040),
                Color(0xFFE8C33A),
                Color(0xFFF8D7E3),
            )
        }

        FruitTreeSpecies.PEAR -> {
            FruitColors(Color(0xFF6A9E48), Color(0xFFD1A23A), Color(0xFFC8D44A), Color.White)
        }

        FruitTreeSpecies.MIRABELLE -> {
            FruitColors(Color(0xFF6E9A4A), Color(0xFFE0B83A), Color(0xFFF0C040), Color.White)
        }

        FruitTreeSpecies.CHERRY -> {
            FruitColors(Color(0xFF4E8E3E), Color(0xFFD2553A), Color(0xFFB3122E), Color.White)
        }

        FruitTreeSpecies.PLUM -> {
            FruitColors(Color(0xFF557F3C), Color(0xFFB8692E), Color(0xFF5B2A6E), Color.White)
        }
    }

private fun DrawScope.drawFruitTree(
    species: FruitTreeSpecies,
    season: Season,
) {
    val colors = fruitColors(species)
    val leaf = if (season == Season.AUTUMN) colors.autumn else colors.leaf
    val dark = shade(leaf)
    val dots: List<Offset>
    when (species.shape) {
        FruitTreeShape.ROUND -> {
            trunk(top = -11f, width = 2.4f)
            drawCircle(dark, 6.5f, Offset(-5f, -16f))
            drawCircle(dark, 6.5f, Offset(5f, -16f))
            drawCircle(leaf, 9.5f, Offset(0f, -20f))
            dots = ROUND_DOTS
        }

        FruitTreeShape.OVAL -> {
            trunk(top = -10f, width = 2.2f)
            drawOval(dark, topLeft = Offset(-7.5f, -31f), size = Size(15f, 22f))
            drawOval(leaf, topLeft = Offset(-6.8f, -32.5f), size = Size(13.2f, 21f))
            dots = OVAL_DOTS
        }

        FruitTreeShape.WIDE -> {
            trunk(top = -9f, width = 2.4f)
            drawLine(TRUNK, Offset(0f, -8f), Offset(-5f, -15f), strokeWidth = 1.4f)
            drawLine(TRUNK, Offset(0f, -8f), Offset(5f, -15f), strokeWidth = 1.4f)
            drawOval(dark, topLeft = Offset(-12.5f, -23f), size = Size(25f, 12f))
            drawCircle(leaf, 6.5f, Offset(-6f, -21f))
            drawCircle(leaf, 6.5f, Offset(6f, -21f))
            drawCircle(leaf, 6f, Offset(0f, -24f))
            dots = WIDE_DOTS
        }
    }
    when (season) {
        Season.SPRING -> {
            dots.forEach { drawCircle(colors.blossom, 1.25f, it) }
        }

        Season.SUMMER, Season.AUTUMN -> {
            dots
                .filterIndexed {
                    i,
                    _,
                    ->
                    i % 2 == 0
                }.forEach { drawCircle(colors.fruit, 1.1f, it) }
        }

        Season.WINTER -> {
            Unit
        }
    }
}

private val ROUND_DOTS =
    listOf(
        Offset(-5f, -22f),
        Offset(3f, -25f),
        Offset(6f, -19f),
        Offset(-2f, -16f),
        Offset(0f, -21f),
        Offset(-7f, -17f),
        Offset(4f, -14f),
        Offset(-3f, -27f),
        Offset(7f, -23f),
        Offset(-6f, -13f),
    )
private val OVAL_DOTS =
    listOf(
        Offset(-3f, -28f),
        Offset(3f, -26f),
        Offset(-4f, -21f),
        Offset(2f, -19f),
        Offset(0f, -23f),
        Offset(-2f, -15f),
        Offset(4f, -15f),
        Offset(1f, -30f),
        Offset(-5f, -18f),
        Offset(4f, -22f),
    )
private val WIDE_DOTS =
    listOf(
        Offset(-9f, -20f),
        Offset(-4f, -24f),
        Offset(2f, -26f),
        Offset(7f, -23f),
        Offset(10f, -19f),
        Offset(-6f, -17f),
        Offset(0f, -20f),
        Offset(5f, -17f),
        Offset(-1f, -28f),
        Offset(-10f, -15f),
    )

private class BushColors(
    val leaf: Color,
    val autumn: Color,
    val bloom: Color,
)

private fun bushColors(species: BushSpecies) =
    when (species) {
        BushSpecies.ROSE -> BushColors(Color(0xFF4F8A3F), Color(0xFFB07A3A), Color(0xFFE0567A))
        BushSpecies.HYDRANGEA -> BushColors(Color(0xFF4A8243), Color(0xFFB8692E), Color(0xFF7B8CE0))
        BushSpecies.PEONY -> BushColors(Color(0xFF55904A), Color(0xFFC9A04A), Color(0xFFF2A6C2))
        BushSpecies.CURRANT -> BushColors(Color(0xFF4C8B47), Color(0xFFD1A23A), Color(0xFFC8243A))
        BushSpecies.BOX -> BushColors(Color(0xFF2F6B35), Color(0xFF2F6B35), Color.Transparent)
        BushSpecies.LILAC -> BushColors(Color(0xFF5A8A44), Color(0xFFB8902E), Color(0xFFB48AD8))
        BushSpecies.LAVENDER -> BushColors(Color(0xFF8C9C74), Color(0xFF8C9C74), Color(0xFF8A63C6))
    }

private fun DrawScope.drawBush(
    species: BushSpecies,
    season: Season,
) {
    val colors = bushColors(species)
    val leaf = if (season == Season.AUTUMN && !species.evergreen) colors.autumn else colors.leaf
    val dark = shade(leaf)
    val blooming = season == Season.SPRING || season == Season.SUMMER
    when (species.shape) {
        BushShape.ROUND -> {
            drawCircle(dark, 4.2f, Offset(-4f, -4f))
            drawCircle(dark, 4.2f, Offset(4f, -4f))
            drawCircle(leaf, 4.8f, Offset(0f, -6.5f))
            drawCircle(leaf, 3.4f, Offset(-4.5f, -5.5f))
            drawCircle(leaf, 3.4f, Offset(4.5f, -5.5f))
            if (blooming) {
                when (species) {
                    BushSpecies.HYDRANGEA -> {
                        BLOOM_BIG.forEach { drawCircle(colors.bloom, 2f, it) }
                    }

                    BushSpecies.PEONY -> {
                        BLOOM_BIG.take(3).forEach { drawCircle(colors.bloom, 2.3f, it) }
                    }

                    BushSpecies.CURRANT -> {
                        BLOOM_SMALL.forEach {
                            drawCircle(colors.bloom, 0.6f, it)
                            drawCircle(colors.bloom, 0.6f, it + Offset(0.6f, 1f))
                        }
                    }

                    else -> {
                        BLOOM_SMALL.forEach { drawCircle(colors.bloom, 0.95f, it) }
                    }
                }
            }
        }

        BushShape.BALL -> {
            drawCircle(dark, 5.6f, Offset(0f, -5.4f))
            drawCircle(leaf, 5f, Offset(-0.4f, -5.9f))
            drawCircle(Color.White.copy(alpha = 0.15f), 1.8f, Offset(-2f, -7.6f))
        }

        BushShape.TALL -> {
            drawOval(dark, topLeft = Offset(-6f, -14f), size = Size(12f, 14f))
            drawOval(leaf, topLeft = Offset(-5.4f, -14.6f), size = Size(10.8f, 12.6f))
            if (blooming) {
                LILAC_PANICLES.forEach { top ->
                    drawCircle(colors.bloom, 1.2f, top)
                    drawCircle(colors.bloom, 1f, top + Offset(0f, 1.6f))
                    drawCircle(colors.bloom, 0.8f, top + Offset(0f, 2.9f))
                }
            }
        }

        BushShape.LOW -> {
            drawOval(dark, topLeft = Offset(-7f, -4.5f), size = Size(14f, 5f))
            var x = -6f
            while (x <= 6f) {
                drawLine(leaf, Offset(x, -2.5f), Offset(x * 1.15f, -8f), strokeWidth = 0.6f)
                if (blooming) {
                    drawLine(
                        colors.bloom,
                        Offset(x * 1.1f, -7f),
                        Offset(x * 1.17f, -10f),
                        strokeWidth = 1.1f,
                        cap = StrokeCap.Round,
                    )
                }
                x += 1.5f
            }
        }
    }
}

private val BLOOM_SMALL =
    listOf(
        Offset(-5f, -6f),
        Offset(-1.5f, -9.5f),
        Offset(2.5f, -7f),
        Offset(5.5f, -4.5f),
        Offset(-3f, -3f),
        Offset(1f, -4.5f),
        Offset(4f, -9f),
    )
private val BLOOM_BIG = listOf(Offset(-3f, -8f), Offset(3f, -7.5f), Offset(0f, -4f), Offset(-5f, -4f))
private val LILAC_PANICLES = listOf(Offset(-3f, -13f), Offset(1.5f, -14f), Offset(4f, -10f), Offset(-4.5f, -8f))

private val FLOWER_PETALS =
    listOf(
        Color(0xFFE86A8E),
        Color(0xFFF5D04A),
        Color(0xFF7B8CE0),
        Color(0xFFFFFFFF),
        Color(0xFFE8743B),
        Color(0xFFB48AD8),
    )
private val FLOWER_HEART = Color(0xFFF6C342)
private val FLOWER_HEART_ON_YELLOW = Color(0xFF8A5A2B)

/** An open flower, the picture for one word that sits. */
private fun DrawScope.drawFlower(color: Int) {
    drawLine(STEM, Offset(0f, 0f), Offset(0f, -5f), strokeWidth = 0.5f)
    drawOval(STEM, topLeft = Offset(0f, -2.6f), size = Size(1.8f, 0.8f))
    val center = Offset(0f, -5.6f)
    val petal = FLOWER_PETALS[color % FLOWER_PETALS.size]
    repeat(5) { i ->
        val angle = 2 * PI * i / 5 - PI / 2
        drawCircle(petal, 1f, center + Offset((cos(angle) * 1.1).toFloat(), (sin(angle) * 1.1).toFloat()))
    }
    drawCircle(if (color % FLOWER_PETALS.size == 1) FLOWER_HEART_ON_YELLOW else FLOWER_HEART, 0.7f, center)
}

/** A closed bud, the picture for one word in training. */
private fun DrawScope.drawBud(color: Int) {
    drawLine(STEM, Offset(0f, 0f), Offset(0f, -3.6f), strokeWidth = 0.5f)
    drawOval(BUD_GREEN, topLeft = Offset(-0.85f, -6.2f), size = Size(1.7f, 2.9f))
    drawOval(FLOWER_PETALS[color % FLOWER_PETALS.size], topLeft = Offset(-0.55f, -6.4f), size = Size(1.1f, 1.5f))
    drawOval(STEM, topLeft = Offset(-1.3f, -4f), size = Size(1.2f, 0.7f))
    drawOval(STEM, topLeft = Offset(0.1f, -4f), size = Size(1.2f, 0.7f))
}

// --- Milestones ---------------------------------------------------------------------------------

private val WATER = Color(0xFF6FA8C8)
private val WATER_LIGHT = Color(0xFFA8D0E2)
private val ROCK = Color(0xFF9A958C)
private val PAINTED_WOOD = Color(0xFFF2EFE6)
private val WOOD = Color(0xFF8A6A4A)
private val ROSE_RED = Color(0xFFE0567A)
private val ROSE_LEAF = Color(0xFF4F8A3F)
private val GLASS = Color(0xCCDDEFF0)
private val FROG = Color(0xFF5E9A3A)

private fun DrawScope.drawMilestone(
    scene: SceneFrame,
    milestone: Milestone,
) {
    val area = MILESTONE_AREAS[milestone] ?: return
    val base = Offset(scene.x(area.x), scene.groundY(area.depth + area.halfDepth * 0.3f))
    val scale = scene.unit * scene.perspective(area.depth)
    withTransform({
        translate(base.x, base.y)
        scale(scale, scale, pivot = Offset.Zero)
    }) {
        when (milestone) {
            Milestone.POND -> drawPond()
            Milestone.ROSE_ARCH -> drawRoseArch()
            Milestone.FOUNTAIN -> drawFountain()
            Milestone.GREENHOUSE -> drawGreenhouse()
            Milestone.WALL -> Unit
        }
    }
}

private fun DrawScope.drawPond() {
    drawOval(ROCK, topLeft = Offset(-19f, -7f), size = Size(38f, 13f))
    drawOval(WATER, topLeft = Offset(-17.5f, -6f), size = Size(35f, 11f))
    drawOval(WATER_LIGHT, topLeft = Offset(-10f, -4f), size = Size(9f, 2f))
    drawCircle(ROSE_LEAF, 2.2f, Offset(6f, -1f))
    drawCircle(ROSE_LEAF, 1.7f, Offset(10.5f, 1.5f))
    drawCircle(Color(0xFFF8D7E3), 0.8f, Offset(6.5f, -1.5f))
    // The frog on a lily pad.
    drawCircle(ROSE_LEAF, 2.6f, Offset(-6f, 1.5f))
    drawOval(FROG, topLeft = Offset(-8f, -1.8f), size = Size(4f, 3f))
    drawCircle(FROG, 0.9f, Offset(-7.3f, -2f))
    drawCircle(FROG, 0.9f, Offset(-4.7f, -2f))
    drawCircle(Color.White, 0.5f, Offset(-7.3f, -2.2f))
    drawCircle(Color.White, 0.5f, Offset(-4.7f, -2.2f))
    drawCircle(Color(0xFF1F2A1F), 0.25f, Offset(-7.3f, -2.2f))
    drawCircle(Color(0xFF1F2A1F), 0.25f, Offset(-4.7f, -2.2f))
}

private fun DrawScope.drawRoseArch() {
    // The bench under the arch.
    drawRect(WOOD, topLeft = Offset(-5.5f, -4.6f), size = Size(11f, 1.2f))
    drawRect(WOOD, topLeft = Offset(-5.5f, -8f), size = Size(11f, 1f))
    drawLine(WOOD, Offset(-4.8f, -3.4f), Offset(-4.8f, 0f), strokeWidth = 0.8f)
    drawLine(WOOD, Offset(4.8f, -3.4f), Offset(4.8f, 0f), strokeWidth = 0.8f)
    // Posts and arch.
    drawLine(PAINTED_WOOD, Offset(-8f, 0f), Offset(-8f, -18f), strokeWidth = 1.2f)
    drawLine(PAINTED_WOOD, Offset(8f, 0f), Offset(8f, -18f), strokeWidth = 1.2f)
    drawArc(PAINTED_WOOD, 180f, 180f, false, topLeft = Offset(-8f, -26f), size = Size(16f, 16f), style = Stroke(1.2f))
    ARCH_ROSES.forEachIndexed { i, point ->
        drawCircle(ROSE_LEAF, 1.3f, point + Offset(0.8f, 0.6f))
        if (i % 2 == 0) drawCircle(ROSE_RED, 0.9f, point)
    }
}

private val ARCH_ROSES =
    buildList {
        for (y in listOf(-3f, -7f, -11f, -15f)) {
            add(Offset(-8f, y))
            add(Offset(8f, y))
        }
        repeat(7) { i ->
            val angle = PI + PI * i / 6
            add(Offset((cos(angle) * 8).toFloat(), (-18 + sin(angle) * 8).toFloat()))
        }
    }

private fun DrawScope.drawFountain() {
    drawRect(ROCK, topLeft = Offset(-8f, -5f), size = Size(16f, 5f))
    drawOval(Color(0xFFB0AA9E), topLeft = Offset(-8.5f, -6.6f), size = Size(17f, 3.2f))
    drawOval(WATER, topLeft = Offset(-7f, -6.1f), size = Size(14f, 2.2f))
    drawRect(ROCK, topLeft = Offset(-1.1f, -13f), size = Size(2.2f, 7.5f))
    drawOval(Color(0xFFB0AA9E), topLeft = Offset(-4f, -14.2f), size = Size(8f, 2f))
    val jet = Stroke(width = 0.5f, cap = StrokeCap.Round)
    drawArc(WATER_LIGHT, 200f, 140f, false, topLeft = Offset(-5f, -17.5f), size = Size(5f, 8f), style = jet)
    drawArc(WATER_LIGHT, 200f, 140f, false, topLeft = Offset(0f, -17.5f), size = Size(5f, 8f), style = jet)
    drawLine(WATER_LIGHT, Offset(0f, -14f), Offset(0f, -17.5f), strokeWidth = 0.6f)
}

private fun DrawScope.drawGreenhouse() {
    val roof =
        Path().apply {
            moveTo(-13f, -12f)
            lineTo(0f, -19f)
            lineTo(13f, -12f)
            close()
        }
    drawRect(GLASS, topLeft = Offset(-12f, -12f), size = Size(24f, 12f))
    drawPath(roof, GLASS)
    // Plants behind the glass.
    for (x in listOf(-8f, -3f, 6f, 9.5f)) drawCircle(Color(0xFF5E9A4A), 2f, Offset(x, -2.5f))
    drawRect(Color(0x553A5A4A), topLeft = Offset(-2f, -8f), size = Size(4f, 8f))
    val frame = Stroke(width = 0.5f)
    drawRect(Color.White, topLeft = Offset(-12f, -12f), size = Size(24f, 12f), style = frame)
    drawPath(roof, Color.White, style = frame)
    for (x in listOf(-6f, 6f)) drawLine(Color.White, Offset(x, 0f), Offset(x, -12f), strokeWidth = 0.5f)
    drawLine(Color.White, Offset(0f, -12f), Offset(0f, -19f), strokeWidth = 0.5f)
}

// --- Guests -------------------------------------------------------------------------------------

private fun DrawScope.drawGuest(
    scene: SceneFrame,
    guest: GardenGuest,
) {
    if (guest != GardenGuest.HEDGEHOG) return
    val scale = scene.unit * scene.perspective(HEDGEHOG_DEPTH)
    withTransform({
        translate(scene.x(HEDGEHOG_X), scene.groundY(HEDGEHOG_DEPTH))
        scale(scale, scale, pivot = Offset.Zero)
    }) {
        val spikes = Color(0xFF6B5440)
        repeat(9) { i ->
            val angle = PI + PI * i / 8
            val tip = Offset((cos(angle) * 4.6).toFloat(), (-0.2 + sin(angle) * 3.8).toFloat())
            drawLine(spikes, Offset(0f, -1.4f), tip, strokeWidth = 0.7f, cap = StrokeCap.Round)
        }
        drawArc(spikes, 180f, 180f, true, topLeft = Offset(-4f, -3.6f), size = Size(8f, 6.8f))
        drawOval(Color(0xFFC9A57E), topLeft = Offset(3f, -2.2f), size = Size(3.2f, 2.2f))
        drawCircle(Color(0xFF1F1A16), 0.4f, Offset(6.1f, -1.1f))
        drawCircle(Color(0xFF1F1A16), 0.3f, Offset(4.4f, -1.6f))
    }
}

/** The cat sits on the wall, seen from behind. */
private fun DrawScope.drawCat(
    seat: Offset,
    unit: Float,
) {
    val fur = Color(0xFF3E3A38)
    withTransform({
        translate(seat.x, seat.y)
        scale(unit * 0.6f, unit * 0.6f, pivot = Offset.Zero)
    }) {
        drawOval(fur, topLeft = Offset(-3f, -6f), size = Size(6f, 6.5f))
        drawCircle(fur, 2.2f, Offset(0f, -7.5f))
        val ears =
            Path().apply {
                moveTo(-2f, -8.6f)
                lineTo(-1.6f, -11f)
                lineTo(-0.4f, -9.4f)
                moveTo(2f, -8.6f)
                lineTo(1.6f, -11f)
                lineTo(0.4f, -9.4f)
            }
        drawPath(ears, fur)
        drawArc(
            fur,
            0f,
            150f,
            false,
            topLeft = Offset(2f, -2f),
            size = Size(4f, 6f),
            style = Stroke(0.9f, cap = StrokeCap.Round),
        )
    }
}

// --- Creatures that move ------------------------------------------------------------------------

/**
 * Butterflies and bees on a day with training, fireflies at night. They live in a layer of their
 * own, so the plants are not drawn again for each frame. Without [motion] they stay where they are.
 */
@Composable
private fun Creatures(
    view: GardenView,
    motion: Boolean,
) {
    val time: State<Float>? =
        if (motion) {
            rememberInfiniteTransition(label = "garden").animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec =
                    infiniteRepeatable(
                        tween(CREATURE_CYCLE_MILLIS, easing = LinearEasing),
                        RepeatMode.Restart,
                    ),
                label = "creatures",
            )
        } else {
            null
        }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val scene = SceneFrame(size)
        val t = time?.value ?: STILL_TIME
        if (view.timeOfDay == TimeOfDay.NIGHT) {
            drawFireflies(scene, view.seed, t, motion)
        } else if (view.trainedToday) {
            repeat(BUTTERFLIES) { i -> drawButterfly(scene, view.seed, i, t, motion) }
            repeat(BEES) { i -> drawBee(scene, view.seed, i, t) }
        }
    }
}

private const val CREATURE_CYCLE_MILLIS = 24_000
private const val STILL_TIME = 0.3f
private const val BUTTERFLIES = 3
private const val BUTTERFLY_SIZE = 1.6f
private const val BEES = 3
private const val FIREFLIES = 14

/** A point on a slow loop around a resting place, once round per cycle (times [laps]). */
private fun DrawScope.flight(
    scene: SceneFrame,
    seed: Long,
    salt: Int,
    i: Int,
    t: Float,
    laps: Int,
): Offset {
    val x = 0.15f + 0.7f * unit(seed, salt, i, 0)
    val depth = 0.45f + 0.45f * unit(seed, salt, i, 1)
    val phase = 2 * PI * unit(seed, salt, i, 2)
    val angle = 2 * PI * laps * t + phase
    return Offset(
        scene.x(x) + (sin(angle) * size.width * 0.08f).toFloat(),
        scene.groundY(depth) - scene.unit * 9f + (sin(angle * 2) * scene.unit * 3f).toFloat(),
    )
}

private val BUTTERFLY_WINGS = listOf(Color(0xFFF5D04A), Color(0xFFF2A6C2), Color(0xFFFFFFFF))

private fun DrawScope.drawButterfly(
    scene: SceneFrame,
    seed: Long,
    i: Int,
    t: Float,
    motion: Boolean,
) {
    val center = flight(scene, seed, 21, i, t, laps = 2 + i)
    val u = scene.unit
    val flap = if (motion) 0.35f + 0.65f * abs(sin(t * 2 * PI * 140 + i).toFloat()) else 1f
    val wing = BUTTERFLY_WINGS[i % BUTTERFLY_WINGS.size]
    withTransform({
        translate(center.x, center.y)
        scale(u * BUTTERFLY_SIZE * flap, u * BUTTERFLY_SIZE, pivot = Offset.Zero)
    }) {
        drawOval(wing, topLeft = Offset(-2.2f, -1.8f), size = Size(2.2f, 2f))
        drawOval(wing, topLeft = Offset(0f, -1.8f), size = Size(2.2f, 2f))
        drawOval(wing, topLeft = Offset(-1.7f, 0f), size = Size(1.7f, 1.4f))
        drawOval(wing, topLeft = Offset(0f, 0f), size = Size(1.7f, 1.4f))
    }
    drawLine(Color(0xFF3A2E24), center + Offset(0f, -u * 1.9f), center + Offset(0f, u * 1.9f), strokeWidth = u * 0.4f)
}

private fun DrawScope.drawBee(
    scene: SceneFrame,
    seed: Long,
    i: Int,
    t: Float,
) {
    val center = flight(scene, seed, 22, i, t, laps = 4 + i)
    val u = scene.unit
    drawOval(
        Color.White.copy(alpha = 0.8f),
        topLeft = center + Offset(-u * 0.6f, -u * 1.5f),
        size =
            Size(
                u * 1.2f,
                u * 1.1f,
            ),
    )
    drawOval(Color(0xFFF2C230), topLeft = center + Offset(-u * 1f, -u * 0.6f), size = Size(u * 2f, u * 1.2f))
    drawLine(Color(0xFF2A2320), center + Offset(0f, -u * 0.6f), center + Offset(0f, u * 0.6f), strokeWidth = u * 0.35f)
}

private fun DrawScope.drawFireflies(
    scene: SceneFrame,
    seed: Long,
    t: Float,
    motion: Boolean,
) {
    repeat(FIREFLIES) { i ->
        val x = unit(seed, 23, i, 0)
        val depth = 0.25f + 0.7f * unit(seed, 23, i, 1)
        val phase = 2 * PI * unit(seed, 23, i, 2)
        val drift = if (motion) sin(2 * PI * 3 * t + phase).toFloat() else 0f
        val glow = if (motion) 0.35f + 0.65f * abs(sin(2 * PI * 9 * t + phase).toFloat()) else 0.8f
        val center =
            Offset(
                scene.x(x) + drift * scene.unit * 3f,
                scene.groundY(depth) - scene.unit * (4f + 6f * unit(seed, 23, i, 3)),
            )
        drawCircle(Color(0xFFF6F0A0).copy(alpha = 0.25f * glow), radius = scene.unit * 1.6f, center = center)
        drawCircle(Color(0xFFFFF7C0).copy(alpha = glow), radius = scene.unit * 0.45f, center = center)
    }
}
