// Ported from py-fsrs v6.3.4 (https://github.com/open-spaced-repetition/py-fsrs),
// Copyright (c) 2022 Open Spaced Repetition, MIT License. See THIRD_PARTY_NOTICES.md.
package de.dtonal.sprachgarten.core.srs

/**
 * The 21 model weights w0..w20 of FSRS-6.
 *
 * The weights are data, not code: optimized weights can replace [DEFAULT] without touching
 * [FsrsScheduler]. Each weight must lie within the bounds the reference implementation enforces.
 */
data class FsrsParameters(
    val weights: List<Double>,
) {
    init {
        require(weights.size == COUNT) { "Expected $COUNT parameters, got ${weights.size}." }
        val errors =
            weights.indices.mapNotNull { i ->
                val w = weights[i]
                if (w in LOWER_BOUNDS[i]..UPPER_BOUNDS[i]) {
                    null
                } else {
                    "parameters[$i] = $w is out of bounds: (${LOWER_BOUNDS[i]}, ${UPPER_BOUNDS[i]})"
                }
            }
        require(errors.isEmpty()) { "One or more parameters are out of bounds:\n" + errors.joinToString("\n") }
    }

    operator fun get(index: Int): Double = weights[index]

    companion object {
        const val COUNT = 21

        /** Lower bound for any stability value, in days. */
        const val STABILITY_MIN = 0.001

        private const val INITIAL_STABILITY_MAX = 100.0

        private val LOWER_BOUNDS =
            listOf(
                STABILITY_MIN,
                STABILITY_MIN,
                STABILITY_MIN,
                STABILITY_MIN,
                1.0,
                0.001,
                0.001,
                0.001,
                0.0,
                0.0,
                0.001,
                0.001,
                0.001,
                0.001,
                0.0,
                0.0,
                1.0,
                0.0,
                0.0,
                0.0,
                0.1,
            )

        private val UPPER_BOUNDS =
            listOf(
                INITIAL_STABILITY_MAX,
                INITIAL_STABILITY_MAX,
                INITIAL_STABILITY_MAX,
                INITIAL_STABILITY_MAX,
                10.0,
                4.0,
                4.0,
                0.75,
                4.5,
                0.8,
                3.5,
                5.0,
                0.25,
                0.9,
                4.0,
                1.0,
                6.0,
                2.0,
                2.0,
                0.8,
                0.8,
            )

        /** Published FSRS-6 default weights, as in py-fsrs v6.3.4. Declared after the bounds it is checked against. */
        val DEFAULT =
            FsrsParameters(
                listOf(
                    0.212,
                    1.2931,
                    2.3065,
                    8.2956,
                    6.4133,
                    0.8334,
                    3.0194,
                    0.001,
                    1.8722,
                    0.1666,
                    0.796,
                    1.4835,
                    0.0614,
                    0.2629,
                    1.6483,
                    0.6014,
                    1.8729,
                    0.5425,
                    0.0912,
                    0.0658,
                    0.1542,
                ),
            )
    }
}
