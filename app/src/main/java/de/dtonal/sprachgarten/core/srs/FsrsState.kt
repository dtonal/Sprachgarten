// Ported from py-fsrs v6.3.4 (https://github.com/open-spaced-repetition/py-fsrs),
// Copyright (c) 2022 Open Spaced Repetition, MIT License. See THIRD_PARTY_NOTICES.md.
package de.dtonal.sprachgarten.core.srs

/** Scheduling phase of a card. Without learning steps a card goes straight to [REVIEW]. */
enum class FsrsState {
    LEARNING,
    REVIEW,
    RELEARNING,
}
