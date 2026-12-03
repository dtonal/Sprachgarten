// Ported from py-fsrs v6.3.4 (https://github.com/open-spaced-repetition/py-fsrs),
// Copyright (c) 2022 Open Spaced Repetition, MIT License. See THIRD_PARTY_NOTICES.md.
package de.dtonal.sprachgarten.core.srs

/** Grade of a single answer as FSRS sees it. [value] is the grade used in the FSRS formulas. */
enum class Rating(
    val value: Int,
) {
    AGAIN(1),
    HARD(2),
    GOOD(3),
    EASY(4),
}
