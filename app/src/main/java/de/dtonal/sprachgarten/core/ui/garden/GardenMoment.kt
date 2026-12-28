package de.dtonal.sprachgarten.core.ui.garden

import de.dtonal.sprachgarten.core.data.app.GardenVisit
import java.time.LocalDateTime
import java.time.Month

/** Time of day of the garden, after the clock of the device. */
enum class TimeOfDay {
    MORNING,
    DAY,
    EVENING,
    NIGHT,
    ;

    companion object {
        fun at(hour: Int): TimeOfDay =
            when (hour) {
                in 5..9 -> MORNING
                in 10..16 -> DAY
                in 17..20 -> EVENING
                else -> NIGHT
            }
    }
}

/**
 * Season of the garden, after the calendar of the device: fruit trees blossom in spring and bear
 * fruit in summer and autumn, the leaves turn in autumn. Nothing wilts in winter.
 */
enum class Season {
    SPRING,
    SUMMER,
    AUTUMN,
    WINTER,
    ;

    companion object {
        fun of(month: Month): Season =
            when (month) {
                Month.MARCH, Month.APRIL, Month.MAY -> SPRING
                Month.JUNE, Month.JULY, Month.AUGUST -> SUMMER
                Month.SEPTEMBER, Month.OCTOBER, Month.NOVEMBER -> AUTUMN
                Month.DECEMBER, Month.JANUARY, Month.FEBRUARY -> WINTER
            }
    }
}

/** A rare visitor of the garden. It is chance, not a reward: it does not depend on the training. */
enum class GardenGuest { HEDGEHOG, CAT }

/** About one day in [GUEST_DAYS] a guest shows up; the cat only once the wall is there. */
const val GUEST_DAYS = 6

/** The guest of the day [epochDay] in the garden of [seed], or null on most days and in an empty garden. */
fun guestOfDay(
    seed: Long,
    epochDay: Long,
    mastered: Int,
): GardenGuest? {
    if (mastered == 0) return null
    val day = epochDay.toInt()
    if ((unit(seed, GUEST_SALT, day, 0) * GUEST_DAYS).toInt() != 0) return null
    val catAllowed = mastered >= Milestone.WALL.words
    return if (catAllowed && unit(seed, GUEST_SALT, day, 1) < 0.5f) GardenGuest.CAT else GardenGuest.HEDGEHOG
}

private const val GUEST_SALT = 97

/**
 * What has grown since the last visit: the new plants of each stage and the milestones reached.
 * A stage that shrank, because words moved on to a bigger plant, adds nothing.
 */
data class GardenNews(
    val plants: GardenCounts,
    val milestones: List<Milestone>,
) {
    val isEmpty: Boolean get() = plants.isEmpty && milestones.isEmpty()
}

/**
 * The news since [last] for the garden of [current]. On the first visit the whole garden is new.
 * A plant is new when its index was not there before, so a plant that grew from smaller ones at a
 * change of stage counts as new, too.
 */
fun gardenNews(
    last: GardenVisit?,
    current: GardenVisit,
): GardenNews {
    val before = last?.let { gardenCounts(it.mastered, it.inTraining) } ?: GardenCounts()
    val now = gardenCounts(current.mastered, current.inTraining)

    fun grown(tier: PlantTier) = (now[tier] - before[tier]).coerceAtLeast(0)
    return GardenNews(
        plants =
            GardenCounts(
                bigTrees = grown(PlantTier.BIG_TREE),
                fruitTrees = grown(PlantTier.FRUIT_TREE),
                bushes = grown(PlantTier.BUSH),
                flowers = grown(PlantTier.FLOWER),
                buds = grown(PlantTier.BUD),
            ),
        milestones = Milestone.entries.filter { current.mastered >= it.words && (last?.mastered ?: 0) < it.words },
    )
}

/**
 * Everything the garden view shows at one moment.
 *
 * @property newPlants the plants that grow out on opening, those not there at the last visit
 * @property trainedToday butterflies and bees fly only then; nothing reacts to a series of days
 */
data class GardenView(
    val mastered: Int,
    val inTraining: Int,
    val counts: GardenCounts,
    val plants: List<GardenPlant>,
    val milestones: Set<Milestone>,
    val nextGoal: Milestone?,
    val news: GardenNews,
    val newPlants: Set<PlantKey>,
    val timeOfDay: TimeOfDay,
    val season: Season,
    val trainedToday: Boolean,
    val guest: GardenGuest?,
    val seed: Long,
)

/** Builds the garden of [seed] for [current] at [now], compared with the [last] visit. */
fun gardenView(
    seed: Long,
    current: GardenVisit,
    last: GardenVisit?,
    now: LocalDateTime,
    trainedToday: Boolean,
): GardenView {
    val counts = gardenCounts(current.mastered, current.inTraining)
    val news = gardenNews(last, current)
    val plants = gardenPlants(seed, counts)
    return GardenView(
        mastered = current.mastered,
        inTraining = current.inTraining,
        counts = counts,
        plants = plants,
        milestones = Milestone.reached(current.mastered),
        nextGoal = Milestone.next(current.mastered),
        news = news,
        newPlants =
            plants.filter { it.index >= counts[it.tier] - news.plants[it.tier] }.mapTo(
                mutableSetOf(),
            ) { it.key },
        timeOfDay = TimeOfDay.at(now.hour),
        season = Season.of(now.month),
        trainedToday = trainedToday,
        guest = guestOfDay(seed, now.toLocalDate().toEpochDay(), current.mastered),
        seed = seed,
    )
}
